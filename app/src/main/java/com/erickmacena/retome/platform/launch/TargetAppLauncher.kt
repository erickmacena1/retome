package com.erickmacena.retome.platform.launch

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.erickmacena.retome.domain.pastime.Pastime
import java.io.FileNotFoundException

enum class AcaoAbertura {
    LANCAR_APP,
    VISUALIZAR,
}

data class AberturaAlvo(
    val acao: AcaoAbertura,
    val pacote: String,
    val uri: String? = null,
    val mimeType: String? = null,
    val concederLeitura: Boolean = false,
)

enum class MotivoFalhaAbertura {
    APP_INDISPONIVEL,
    ACTIVITY_NAO_ENCONTRADA,
    SEM_PERMISSAO,
    ARQUIVO_NAO_ENCONTRADO,
    FALHA_PROVEDOR,
    FALHA_SERVICO,
}

sealed interface ResultadoAbertura {
    data object Aberto : ResultadoAbertura

    data class Falha(
        val motivo: MotivoFalhaAbertura,
    ) : ResultadoAbertura
}

interface ResolvedorIntentsAbertura {
    fun temIntentNormal(pacote: String): Boolean

    fun executar(alvo: AberturaAlvo): MotivoFalhaAbertura?
}

class TargetAppLauncher(
    private val resolvedor: ResolvedorIntentsAbertura,
) {
    fun abrir(pastime: Pastime): ResultadoAbertura {
        val alvo = montarAlvo(pastime)
        if (alvo.acao == AcaoAbertura.LANCAR_APP && !resolvedor.temIntentNormal(alvo.pacote)) {
            return ResultadoAbertura.Falha(MotivoFalhaAbertura.APP_INDISPONIVEL)
        }
        val falha = resolvedor.executar(alvo)
        return if (falha == null) ResultadoAbertura.Aberto else ResultadoAbertura.Falha(falha)
    }
}

fun montarAlvo(pastime: Pastime): AberturaAlvo {
    val arquivo = pastime.linkedFile
    return if (arquivo == null) {
        AberturaAlvo(
            acao = AcaoAbertura.LANCAR_APP,
            pacote = pastime.targetPackage,
        )
    } else {
        AberturaAlvo(
            acao = AcaoAbertura.VISUALIZAR,
            pacote = pastime.targetPackage,
            uri = arquivo.uri,
            mimeType = arquivo.mimeType?.trim()?.takeIf { it.isNotEmpty() } ?: MIME_GENERICO,
            concederLeitura = true,
        )
    }
}

private const val MIME_GENERICO = "*/*"

class AndroidResolvedorIntentsAbertura(
    private val contexto: Context,
) : ResolvedorIntentsAbertura {
    private val pacoteManager = contexto.applicationContext.packageManager

    override fun temIntentNormal(pacote: String): Boolean = pacoteManager.getLaunchIntentForPackage(pacote) != null

    override fun executar(alvo: AberturaAlvo): MotivoFalhaAbertura? {
        val intent =
            when (val montado = montarIntent(alvo)) {
                is ResultadoIntent.Intent -> montado.intent
                is ResultadoIntent.Falha -> return montado.motivo
            }
        if (contexto !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            contexto.startActivity(intent)
            null
        } catch (_: ActivityNotFoundException) {
            MotivoFalhaAbertura.ACTIVITY_NAO_ENCONTRADA
        } catch (_: SecurityException) {
            MotivoFalhaAbertura.SEM_PERMISSAO
        } catch (_: FileNotFoundException) {
            MotivoFalhaAbertura.ARQUIVO_NAO_ENCONTRADO
        } catch (_: IllegalArgumentException) {
            MotivoFalhaAbertura.FALHA_PROVEDOR
        } catch (_: IllegalStateException) {
            MotivoFalhaAbertura.FALHA_PROVEDOR
        }
    }

    private fun montarIntent(alvo: AberturaAlvo): ResultadoIntent =
        when (alvo.acao) {
            AcaoAbertura.LANCAR_APP -> {
                val intent = pacoteManager.getLaunchIntentForPackage(alvo.pacote)
                if (intent == null) {
                    ResultadoIntent.Falha(MotivoFalhaAbertura.APP_INDISPONIVEL)
                } else {
                    ResultadoIntent.Intent(intent)
                }
            }

            AcaoAbertura.VISUALIZAR -> {
                val intent =
                    Intent(Intent.ACTION_VIEW)
                        .setDataAndType(Uri.parse(alvo.uri), alvo.mimeType ?: MIME_GENERICO)
                        .setPackage(alvo.pacote)
                        .apply {
                            if (alvo.concederLeitura) addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                ResultadoIntent.Intent(intent)
            }
        }

    private sealed interface ResultadoIntent {
        data class Intent(
            val intent: android.content.Intent,
        ) : ResultadoIntent

        data class Falha(
            val motivo: MotivoFalhaAbertura,
        ) : ResultadoIntent
    }
}
