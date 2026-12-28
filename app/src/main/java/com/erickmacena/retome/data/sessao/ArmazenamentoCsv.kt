package com.erickmacena.retome.data.sessao

import com.erickmacena.retome.domain.sessao.CsvSessoes
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream

sealed interface LeituraArmazenamentoCsv {
    data class Conteudo(
        val texto: String,
    ) : LeituraArmazenamentoCsv

    data object Ausente : LeituraArmazenamentoCsv

    data object Erro : LeituraArmazenamentoCsv
}

enum class ResultadoGravacaoConteudo {
    SUCESSO,
    JA_EXISTE,
    ERRO,
}

interface ArmazenamentoCsv {
    fun existe(): Boolean

    fun ler(): LeituraArmazenamentoCsv

    fun gravarCabecalho(): Boolean

    fun anexarLinha(linha: String): Boolean

    fun gravarConteudo(
        texto: String,
        substituir: Boolean,
    ): ResultadoGravacaoConteudo

    fun copiarPara(saida: OutputStream): Boolean
}

class ArmazenamentoInternoCsv(
    private val arquivo: File,
) : ArmazenamentoCsv {
    override fun existe(): Boolean = arquivo.isFile

    override fun ler(): LeituraArmazenamentoCsv {
        if (!existe()) return LeituraArmazenamentoCsv.Ausente
        return try {
            LeituraArmazenamentoCsv.Conteudo(arquivo.readText(Charsets.UTF_8))
        } catch (_: IOException) {
            LeituraArmazenamentoCsv.Erro
        } catch (_: SecurityException) {
            LeituraArmazenamentoCsv.Erro
        }
    }

    override fun gravarCabecalho(): Boolean {
        if (existe()) return true
        return try {
            prepararPasta()
            FileOutputStream(arquivo, false).use { saida ->
                saida.write(CsvSessoes.formatarCabecalho().toByteArray(Charsets.UTF_8))
            }
            true
        } catch (_: IOException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    override fun anexarLinha(linha: String): Boolean =
        try {
            prepararPasta()
            val conteudo =
                if (existe()) {
                    (linha + "\n").toByteArray(Charsets.UTF_8)
                } else {
                    (CsvSessoes.formatarCabecalho() + linha + "\n").toByteArray(Charsets.UTF_8)
                }
            FileOutputStream(arquivo, existe()).use { saida -> saida.write(conteudo) }
            true
        } catch (_: IOException) {
            false
        } catch (_: SecurityException) {
            false
        }

    override fun gravarConteudo(
        texto: String,
        substituir: Boolean,
    ): ResultadoGravacaoConteudo {
        if (!substituir && existe()) return ResultadoGravacaoConteudo.JA_EXISTE
        return try {
            prepararPasta()
            FileOutputStream(arquivo, false).use { saida ->
                saida.write(texto.toByteArray(Charsets.UTF_8))
            }
            ResultadoGravacaoConteudo.SUCESSO
        } catch (_: IOException) {
            ResultadoGravacaoConteudo.ERRO
        } catch (_: SecurityException) {
            ResultadoGravacaoConteudo.ERRO
        }
    }

    override fun copiarPara(saida: OutputStream): Boolean {
        if (!existe()) return false
        return try {
            arquivo.inputStream().use { entrada -> entrada.copyTo(saida) }
            true
        } catch (_: IOException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    private fun prepararPasta() {
        arquivo.parentFile?.let { pai -> if (!pai.exists()) pai.mkdirs() }
    }
}
