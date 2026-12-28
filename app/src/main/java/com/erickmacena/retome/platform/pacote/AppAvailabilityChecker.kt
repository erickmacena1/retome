package com.erickmacena.retome.platform.pacote

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

enum class DisponibilidadeApp {
    DISPONIVEL,
    NAO_INSTALADO,
    DESATIVADO,
    SEM_INTENT,
}

interface AppAvailabilityChecker {
    fun verificar(pacote: String): DisponibilidadeApp
}

class AndroidAppAvailabilityChecker(
    context: Context,
) : AppAvailabilityChecker {
    private val pacoteManager = context.applicationContext.packageManager

    override fun verificar(pacote: String): DisponibilidadeApp {
        val info =
            try {
                pacoteManager.getApplicationInfo(pacote, PackageManager.MATCH_DISABLED_COMPONENTS)
            } catch (_: PackageManager.NameNotFoundException) {
                null
            }
        val intentNormal =
            if (info == null || !info.enabled) {
                null
            } else {
                pacoteManager.getLaunchIntentForPackage(pacote)
            }
        val temAtividade =
            intentNormal != null &&
                pacoteManager.queryIntentActivities(intentNormal, 0).any {
                    it.activityInfo?.packageName == pacote && it.activityInfo.enabled
                }
        return when {
            info == null -> DisponibilidadeApp.NAO_INSTALADO
            !info.enabled -> DisponibilidadeApp.DESATIVADO
            intentNormal == null || !temAtividade -> DisponibilidadeApp.SEM_INTENT
            else -> DisponibilidadeApp.DISPONIVEL
        }
    }
}

sealed interface PastimeIcon {
    data class IconeDoApp(
        val icone: ImageBitmap,
    ) : PastimeIcon

    data object Fallback : PastimeIcon
}

interface PastimeIconProvider {
    fun iconeDe(pacote: String): PastimeIcon
}

class AndroidPastimeIconProvider(
    context: Context,
) : PastimeIconProvider {
    private val pacoteManager = context.applicationContext.packageManager

    override fun iconeDe(pacote: String): PastimeIcon =
        try {
            val drawable = pacoteManager.getApplicationIcon(pacote)
            val bitmap = drawable.toBitmap(TAMANHO_ICONE_PX, TAMANHO_ICONE_PX).asImageBitmap()
            PastimeIcon.IconeDoApp(bitmap)
        } catch (_: PackageManager.NameNotFoundException) {
            PastimeIcon.Fallback
        } catch (_: IllegalArgumentException) {
            PastimeIcon.Fallback
        } catch (_: UnsupportedOperationException) {
            PastimeIcon.Fallback
        }
}
