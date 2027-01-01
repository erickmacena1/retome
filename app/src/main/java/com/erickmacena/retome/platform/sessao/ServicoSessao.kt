package com.erickmacena.retome.platform.sessao

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.PowerManager
import androidx.core.content.ContextCompat
import com.erickmacena.retome.data.preferencias.DataStorePreferenciasRepository
import com.erickmacena.retome.data.preferencias.dataStorePreferencias
import com.erickmacena.retome.data.sessao.EstadoSessaoAtivaProcesso
import com.erickmacena.retome.data.sessao.PendenciaSessaoStore
import com.erickmacena.retome.data.sessao.ResultadoEscritaSessao
import com.erickmacena.retome.data.sessao.SessaoRepository
import com.erickmacena.retome.data.sessao.criarPendenciaSessaoStoreAndroid
import com.erickmacena.retome.data.sessao.criarSessaoRepositoryAndroid
import com.erickmacena.retome.domain.sessao.EncerramentoSessao
import com.erickmacena.retome.domain.sessao.EventoSessao
import com.erickmacena.retome.domain.sessao.MaquinaSessao
import com.erickmacena.retome.domain.sessao.RegrasSessao
import com.erickmacena.retome.domain.sessao.SessaoEmAndamento
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.Instant

class ServicoSessao : Service() {
    private val escopo = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var notificador: NotificadorSessaoAndroid
    private lateinit var sessaoRepository: SessaoRepository
    private lateinit var pendenciaStore: PendenciaSessaoStore
    private lateinit var monitor: MonitorSessaoAndroid
    private lateinit var powerManager: PowerManager
    private var receptorTela: BroadcastReceiver? = null
    private var jobMonitoramento: Job? = null
    private var snapshotAtivo: SessaoEmAndamento? = null
    private var finalizando = false

    @Volatile
    private var telaDesligada = false

    override fun onCreate() {
        super.onCreate()
        val app = applicationContext
        val preferencias = DataStorePreferenciasRepository(app.dataStorePreferencias)
        notificador = NotificadorSessaoAndroid(app)
        sessaoRepository = criarSessaoRepositoryAndroid(app, preferencias)
        pendenciaStore = criarPendenciaSessaoStoreAndroid(app)
        monitor = MonitorSessaoAndroid(app)
        powerManager = app.getSystemService(PowerManager::class.java)
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        if (snapshotAtivo == null) {
            iniciarComIntent(intent, startId)
        }
        return START_NOT_STICKY
    }

    private fun iniciarComIntent(
        intent: Intent?,
        startId: Int,
    ) {
        val snapshot = extrairSnapshot(intent)
        if (snapshot == null || !reservarEstado(snapshot)) {
            stopSelf(startId)
            return
        }
        snapshotAtivo = snapshot
        try {
            notificador.criarCanais()
            startForeground(
                IdsNotificacaoSessao.PERSISTENTE,
                notificador.construirPersistente(0),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
            notificador.notificarInicial()
            registrarReceptorTela()
            val desdeMonitoramento =
                intent?.getLongExtra(EXTRA_MONITORAMENTO_DESDE_MS, 0L)?.takeIf { it > 0L }
                    ?: snapshot.inicio.toEpochMilli()
            iniciarMonitoramento(snapshot, Instant.ofEpochMilli(desdeMonitoramento))
        } catch (_: RuntimeException) {
            EstadoSessaoAtivaProcesso.liberar(snapshot.inicio)
            notificador.limparSessao()
            stopSelf(startId)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        jobMonitoramento?.cancel()
        escopo.cancel()
        receptorTela?.let { receptor ->
            runCatching { unregisterReceiver(receptor) }
        }
        receptorTela = null
        snapshotAtivo?.let { snapshot ->
            EstadoSessaoAtivaProcesso.liberar(snapshot.inicio)
        }
        notificador.limparSessao()
        super.onDestroy()
    }

    private fun reservarEstado(snapshot: SessaoEmAndamento): Boolean {
        val atual = EstadoSessaoAtivaProcesso.atual()
        return when {
            atual == null -> EstadoSessaoAtivaProcesso.reservar(snapshot)
            atual.inicio.toEpochMilli() == snapshot.inicio.toEpochMilli() -> true
            else -> false
        }
    }

    private fun registrarReceptorTela() {
        if (receptorTela != null) return
        val receptor =
            object : BroadcastReceiver() {
                override fun onReceive(
                    context: Context?,
                    intent: Intent?,
                ) {
                    if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                        telaDesligada = true
                    }
                }
            }
        ContextCompat.registerReceiver(
            this,
            receptor,
            IntentFilter(Intent.ACTION_SCREEN_OFF),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        receptorTela = receptor
    }

    private fun iniciarMonitoramento(
        snapshot: SessaoEmAndamento,
        desdeMonitoramento: Instant,
    ) {
        jobMonitoramento =
            escopo.launch {
                val maquina = MaquinaSessao(snapshot, inicioAlcance = Instant.now())
                monitor.iniciar(desdeMonitoramento, snapshot.targetPackage)
                while (isActive) {
                    val agora = Instant.now()
                    val acesso = monitor.acessoUsoConcedido()
                    val leitura =
                        if (acesso) {
                            monitor.ler(agora)
                        } else {
                            LeituraMonitoramento(pacoteEmPrimeiroPlano = null, alvoApareceu = false)
                        }
                    val desligada = telaDesligada || !powerManager.isInteractive
                    val resultado =
                        maquina.tick(
                            agora = agora,
                            acessoUsoConcedido = acesso,
                            pacoteEmPrimeiroPlano = leitura.pacoteEmPrimeiroPlano,
                            telaDesligada = desligada,
                            alvoDetectado = leitura.alvoApareceu,
                        )
                    processarEventos(resultado.eventos)
                    val encerramento = resultado.encerramento
                    if (encerramento != null) {
                        finalizar(snapshot, encerramento)
                        return@launch
                    }
                    delay(INTERVALO_MONITORAMENTO_MS)
                }
            }
    }

    private fun processarEventos(eventos: List<EventoSessao>) {
        eventos.forEach { evento ->
            when (evento) {
                is EventoSessao.MinutoAtualizado -> notificador.notificarAtualizacao(evento.minutos)
                is EventoSessao.BlocoConcluido ->
                    notificador.notificarBloco(evento.intervaloMinutos, evento.numeroBloco)
            }
        }
    }

    private suspend fun finalizar(
        snapshot: SessaoEmAndamento,
        encerramento: EncerramentoSessao,
    ) {
        if (finalizando) return
        finalizando = true
        notificador.removerPersistente()
        try {
            if (RegrasSessao.registravel(encerramento.duracaoSegundos)) {
                registrarSessao(snapshot, encerramento)
            }
        } finally {
            EstadoSessaoAtivaProcesso.liberar(snapshot.inicio)
            withContext(Dispatchers.Main.immediate) {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
    }

    private suspend fun registrarSessao(
        snapshot: SessaoEmAndamento,
        encerramento: EncerramentoSessao,
    ) {
        val sessao = RegrasSessao.paraSessao(snapshot, encerramento.fim)
        val resultado =
            try {
                sessaoRepository.registrarSessao(sessao)
            } catch (_: RuntimeException) {
                ResultadoEscritaSessao.ERRO
            } catch (_: IOException) {
                ResultadoEscritaSessao.ERRO
            }
        when (resultado) {
            ResultadoEscritaSessao.SUCESSO ->
                notificador.notificarFinal(RegrasSessao.minutosInteiros(encerramento.duracaoSegundos))
            ResultadoEscritaSessao.ERRO -> pendenciaStore.salvar(sessao)
        }
    }

    companion object {
        private const val INTERVALO_MONITORAMENTO_MS = 500L
        private const val EXTRA_INICIO_MS = "inicio_ms"
        private const val EXTRA_PACOTE = "pacote"
        private const val EXTRA_APP_LABEL = "app_label"
        private const val EXTRA_CUSTOM_NAME = "custom_name"
        private const val EXTRA_INTERVALO = "intervalo"
        private const val EXTRA_MONITORAMENTO_DESDE_MS = "monitoramento_desde_ms"

        fun intent(
            contexto: Context,
            snapshot: SessaoEmAndamento,
        ): Intent =
            Intent(contexto.applicationContext, ServicoSessao::class.java).apply {
                putExtra(EXTRA_INICIO_MS, snapshot.inicio.toEpochMilli())
                putExtra(EXTRA_PACOTE, snapshot.targetPackage)
                putExtra(EXTRA_APP_LABEL, snapshot.appLabel)
                putExtra(EXTRA_CUSTOM_NAME, snapshot.customName)
                putExtra(EXTRA_INTERVALO, snapshot.intervaloMinutos)
                putExtra(EXTRA_MONITORAMENTO_DESDE_MS, System.currentTimeMillis())
            }

        fun extrairSnapshot(intent: Intent?): SessaoEmAndamento? {
            if (intent == null) return null
            val inicioMs = intent.getLongExtra(EXTRA_INICIO_MS, -1L)
            val pacote = intent.getStringExtra(EXTRA_PACOTE)
            val appLabel = intent.getStringExtra(EXTRA_APP_LABEL)
            val intervalo = intent.getIntExtra(EXTRA_INTERVALO, 0)
            val inicioEPacoteValidos = inicioMs > 0L && !pacote.isNullOrBlank()
            val rotuloEIntervaloValidos = !appLabel.isNullOrBlank() && intervalo > 0
            return if (!inicioEPacoteValidos || !rotuloEIntervaloValidos) {
                null
            } else {
                SessaoEmAndamento(
                    inicio = Instant.ofEpochMilli(inicioMs),
                    targetPackage = pacote!!,
                    appLabel = appLabel!!,
                    customName = intent.getStringExtra(EXTRA_CUSTOM_NAME)?.takeIf { it.isNotBlank() },
                    intervaloMinutos = intervalo,
                )
            }
        }
    }
}
