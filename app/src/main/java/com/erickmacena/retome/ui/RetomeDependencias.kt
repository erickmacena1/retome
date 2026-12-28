package com.erickmacena.retome.ui

import android.content.Context
import com.erickmacena.retome.BuildConfig
import com.erickmacena.retome.data.pastime.DataStorePastimeRepository
import com.erickmacena.retome.data.pastime.GerenciadorPastimes
import com.erickmacena.retome.data.pastime.PastimeMigration
import com.erickmacena.retome.data.pastime.PastimeRepository
import com.erickmacena.retome.data.permissoes.AndroidGerenciadorPermissoes
import com.erickmacena.retome.data.permissoes.GerenciadorPermissoes
import com.erickmacena.retome.data.preferencias.PreferenciasRepository
import com.erickmacena.retome.data.preferencias.dataStorePreferencias
import com.erickmacena.retome.data.sessao.AndroidRotuloPastaCsv
import com.erickmacena.retome.data.sessao.EstadoSessaoAtivaProcesso
import com.erickmacena.retome.data.sessao.SessaoRepository
import com.erickmacena.retome.data.sessao.StartSessionForPastime
import com.erickmacena.retome.data.sessao.criarSessaoRepositoryAndroid
import com.erickmacena.retome.domain.sessao.RelogioSistema
import com.erickmacena.retome.platform.exportacao.ExportadorCsv
import com.erickmacena.retome.platform.exportacao.ExportadorCsvAndroid
import com.erickmacena.retome.platform.files.AndroidAppFileAcceptanceChecker
import com.erickmacena.retome.platform.files.AndroidFileAvailabilityChecker
import com.erickmacena.retome.platform.files.AndroidFileMetadataReader
import com.erickmacena.retome.platform.files.AndroidUriPermissionStore
import com.erickmacena.retome.platform.files.AppFileAcceptanceChecker
import com.erickmacena.retome.platform.files.FileAvailabilityChecker
import com.erickmacena.retome.platform.files.FileMetadataReader
import com.erickmacena.retome.platform.files.FileMimeResolver
import com.erickmacena.retome.platform.files.LinkedFilePermissionManager
import com.erickmacena.retome.platform.launch.AndroidResolvedorIntentsAbertura
import com.erickmacena.retome.platform.launch.TargetAppLauncher
import com.erickmacena.retome.platform.pacote.AndroidAppAvailabilityChecker
import com.erickmacena.retome.platform.pacote.AndroidInstalledAppCatalog
import com.erickmacena.retome.platform.pacote.AndroidPastimeIconProvider
import com.erickmacena.retome.platform.pacote.AppAvailabilityChecker
import com.erickmacena.retome.platform.pacote.AvaliadorDisponibilidade
import com.erickmacena.retome.platform.pacote.InstalledAppCatalog
import com.erickmacena.retome.platform.pacote.PastimeIconProvider
import com.erickmacena.retome.platform.sessao.ControladorServicoSessaoAndroid

class RetomeDependencias(
    val pastimeRepository: PastimeRepository,
    val iconProvider: PastimeIconProvider,
    val catalogo: InstalledAppCatalog,
    val avaliador: AvaliadorDisponibilidade,
    val gerenciadorPastimes: GerenciadorPastimes,
    val appAvailabilityChecker: AppAvailabilityChecker,
    val fileAvailabilityChecker: FileAvailabilityChecker,
    val metadataReader: FileMetadataReader,
    val mimeResolver: FileMimeResolver,
    val acceptanceChecker: AppFileAcceptanceChecker,
    val sessaoRepository: SessaoRepository,
    val exportadorCsv: ExportadorCsv,
    val rotuloPastaCsv: (String?) -> String?,
    val startSessionForPastime: StartSessionForPastime,
    val aoAbrir: suspend (PreferenciasRepository) -> Unit = {},
) {
    companion object {
        fun android(
            contexto: Context,
            preferenciasRepository: PreferenciasRepository,
            gerenciadorPermissoes: GerenciadorPermissoes = AndroidGerenciadorPermissoes(contexto),
        ): RetomeDependencias {
            val app = contexto.applicationContext
            val pastimeRepository = DataStorePastimeRepository(app.dataStorePreferencias)
            val store = AndroidUriPermissionStore(app)
            val permissoesArquivo = LinkedFilePermissionManager(store)
            val appAvailability = AndroidAppAvailabilityChecker(app)
            val fileAvailability = AndroidFileAvailabilityChecker(app, permissoesArquivo)
            val acceptance = AndroidAppFileAcceptanceChecker(app)
            val catalogo = AndroidInstalledAppCatalog(app)
            val iconProvider = AndroidPastimeIconProvider(app)
            val avaliador = AvaliadorDisponibilidade(appAvailability, fileAvailability, acceptance)
            val gerenciador = GerenciadorPastimes(pastimeRepository, permissoesArquivo, preferenciasRepository)
            val sessaoRepository = criarSessaoRepositoryAndroid(app, preferenciasRepository)
            val startSessionForPastime =
                StartSessionForPastime(
                    gerenciadorPermissoes = gerenciadorPermissoes,
                    avaliador = avaliador,
                    preferenciasRepository = preferenciasRepository,
                    estadoSessao = EstadoSessaoAtivaProcesso,
                    servicoSessao = ControladorServicoSessaoAndroid(app),
                    launcher = TargetAppLauncher(AndroidResolvedorIntentsAbertura(app)),
                    relogio = RelogioSistema,
                )
            val rotuloPasta = AndroidRotuloPastaCsv(app)
            val migration =
                PastimeMigration(
                    preferenciasRepository = preferenciasRepository,
                    pastimeRepository = pastimeRepository,
                    targetPackage = BuildConfig.TARGET_PACKAGE,
                    rotuloAlvo = { catalogo.rotuloDoPacote(it) },
                )
            return RetomeDependencias(
                pastimeRepository = pastimeRepository,
                iconProvider = iconProvider,
                catalogo = catalogo,
                avaliador = avaliador,
                gerenciadorPastimes = gerenciador,
                appAvailabilityChecker = appAvailability,
                fileAvailabilityChecker = fileAvailability,
                metadataReader = AndroidFileMetadataReader(app),
                mimeResolver = FileMimeResolver(),
                acceptanceChecker = acceptance,
                sessaoRepository = sessaoRepository,
                exportadorCsv = ExportadorCsvAndroid(app, sessaoRepository),
                rotuloPastaCsv = rotuloPasta::rotulo,
                startSessionForPastime = startSessionForPastime,
                aoAbrir = {
                    migration.executar()
                    gerenciador.reconciliar()
                },
            )
        }
    }
}
