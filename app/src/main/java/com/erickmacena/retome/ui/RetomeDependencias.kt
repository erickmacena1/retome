package com.erickmacena.retome.ui

import android.content.Context
import com.erickmacena.retome.BuildConfig
import com.erickmacena.retome.data.pastime.DataStorePastimeRepository
import com.erickmacena.retome.data.pastime.GerenciadorPastimes
import com.erickmacena.retome.data.pastime.PastimeMigration
import com.erickmacena.retome.data.pastime.PastimeRepository
import com.erickmacena.retome.data.preferencias.PreferenciasRepository
import com.erickmacena.retome.data.preferencias.dataStorePreferencias
import com.erickmacena.retome.platform.files.AndroidAppFileAcceptanceChecker
import com.erickmacena.retome.platform.files.AndroidFileAvailabilityChecker
import com.erickmacena.retome.platform.files.AndroidFileMetadataReader
import com.erickmacena.retome.platform.files.AndroidUriPermissionStore
import com.erickmacena.retome.platform.files.AppFileAcceptanceChecker
import com.erickmacena.retome.platform.files.FileAvailabilityChecker
import com.erickmacena.retome.platform.files.FileMetadataReader
import com.erickmacena.retome.platform.files.FileMimeResolver
import com.erickmacena.retome.platform.files.LinkedFilePermissionManager
import com.erickmacena.retome.platform.pacote.AndroidAppAvailabilityChecker
import com.erickmacena.retome.platform.pacote.AndroidInstalledAppCatalog
import com.erickmacena.retome.platform.pacote.AndroidPastimeIconProvider
import com.erickmacena.retome.platform.pacote.AppAvailabilityChecker
import com.erickmacena.retome.platform.pacote.AvaliadorDisponibilidade
import com.erickmacena.retome.platform.pacote.InstalledAppCatalog
import com.erickmacena.retome.platform.pacote.PastimeIconProvider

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
    val aoAbrir: suspend (PreferenciasRepository) -> Unit = {},
) {
    companion object {
        fun android(
            contexto: Context,
            preferenciasRepository: PreferenciasRepository,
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
                aoAbrir = {
                    migration.executar()
                    gerenciador.reconciliar()
                },
            )
        }
    }
}
