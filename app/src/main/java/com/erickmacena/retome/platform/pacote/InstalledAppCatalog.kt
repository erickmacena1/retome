package com.erickmacena.retome.platform.pacote

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import java.util.Locale

internal const val TAMANHO_ICONE_PX = 96

data class AppInstalado(
    val pacote: String,
    val rotulo: String,
    val icone: ImageBitmap?,
)

interface InstalledAppCatalog {
    fun listarAppsLancaveis(): List<AppInstalado>

    fun rotuloDoPacote(pacote: String): String?
}

class AndroidInstalledAppCatalog(
    context: Context,
) : InstalledAppCatalog {
    private val contexto = context.applicationContext
    private val pacoteManager = contexto.packageManager

    override fun listarAppsLancaveis(): List<AppInstalado> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolvidos = pacoteManager.queryIntentActivities(intent, 0)
        return resolvidos
            .mapNotNull { info ->
                val pacote = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pacote == contexto.packageName) return@mapNotNull null
                val rotulo =
                    info
                        .loadLabel(pacoteManager)
                        .toString()
                        .trim()
                        .ifEmpty { pacote }
                AppInstalado(pacote = pacote, rotulo = rotulo, icone = iconeDe(info))
            }.distinctBy { it.pacote }
            .sortedBy { it.rotulo.lowercase(Locale.forLanguageTag("pt-BR")) }
    }

    override fun rotuloDoPacote(pacote: String): String? =
        try {
            val info = pacoteManager.getApplicationInfo(pacote, 0)
            pacoteManager
                .getApplicationLabel(info)
                .toString()
                .trim()
                .ifEmpty { null }
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }

    private fun iconeDe(info: android.content.pm.ResolveInfo): ImageBitmap? =
        try {
            info.loadIcon(pacoteManager).toBitmap(TAMANHO_ICONE_PX, TAMANHO_ICONE_PX).asImageBitmap()
        } catch (_: Resources.NotFoundException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
}
