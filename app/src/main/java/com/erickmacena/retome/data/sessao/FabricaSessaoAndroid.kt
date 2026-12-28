package com.erickmacena.retome.data.sessao

import android.content.Context
import android.net.Uri
import com.erickmacena.retome.data.preferencias.PreferenciasRepository
import com.erickmacena.retome.domain.sessao.CsvSessoes
import java.io.File

fun criarSessaoRepositoryAndroid(
    contexto: Context,
    preferenciasRepository: PreferenciasRepository,
): SessaoRepository {
    val app = contexto.applicationContext
    val armazenamentoInterno = ArmazenamentoInternoCsv(File(app.filesDir, CsvSessoes.NOME_ARQUIVO))
    return CsvSessaoRepository(
        armazenamentoInterno = armazenamentoInterno,
        abrirPasta = { uri -> ArmazenamentoSafCsv(app, Uri.parse(uri)) },
        preferenciasRepository = preferenciasRepository,
        permissoesPasta = AndroidPermissaoPastaCsv(app),
    )
}

fun criarPendenciaSessaoStoreAndroid(contexto: Context): PendenciaSessaoStore =
    ArquivoPendenciaSessaoStore(File(contexto.applicationContext.filesDir, DIRETORIO_SESSION_STORE))

const val DIRETORIO_SESSION_STORE = "session-store"
