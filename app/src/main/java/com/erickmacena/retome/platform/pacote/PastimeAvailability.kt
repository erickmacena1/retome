package com.erickmacena.retome.platform.pacote

import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.platform.files.AppFileAcceptanceChecker
import com.erickmacena.retome.platform.files.FileAvailabilityChecker
import com.erickmacena.retome.platform.files.ResultadoAceiteTipo

enum class ProblemaDisponibilidade {
    APP_INDISPONIVEL,
    ARQUIVO_INDISPONIVEL,
    TIPO_NAO_ACEITO,
}

data class PastimeAvailability(
    val disponibilidadeApp: DisponibilidadeApp = DisponibilidadeApp.DISPONIVEL,
    val arquivoAcessivel: Boolean = true,
    val tipoAceito: Boolean = true,
) {
    val problema: ProblemaDisponibilidade?
        get() =
            when {
                disponibilidadeApp != DisponibilidadeApp.DISPONIVEL -> ProblemaDisponibilidade.APP_INDISPONIVEL
                !arquivoAcessivel -> ProblemaDisponibilidade.ARQUIVO_INDISPONIVEL
                !tipoAceito -> ProblemaDisponibilidade.TIPO_NAO_ACEITO
                else -> null
            }

    val disponivel: Boolean
        get() = problema == null
}

class AvaliadorDisponibilidade(
    private val appChecker: AppAvailabilityChecker,
    private val arquivoChecker: FileAvailabilityChecker,
    private val aceiteChecker: AppFileAcceptanceChecker,
) {
    fun avaliar(pastime: Pastime): PastimeAvailability {
        val app = appChecker.verificar(pastime.targetPackage)
        val arquivo = pastime.linkedFile
        val arquivoOk =
            app != DisponibilidadeApp.DISPONIVEL ||
                arquivo == null ||
                arquivoChecker.arquivoAcessivel(arquivo.uri)
        val tipoOk =
            arquivo == null ||
                !arquivoOk ||
                aceiteChecker.verificar(pastime.targetPackage, arquivo.mimeType) != ResultadoAceiteTipo.NAO_ACEITO
        return PastimeAvailability(
            disponibilidadeApp = app,
            arquivoAcessivel = arquivoOk,
            tipoAceito = tipoOk,
        )
    }
}
