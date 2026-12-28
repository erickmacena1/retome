package com.erickmacena.retome.data.sessao

import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.provider.DocumentsContract
import com.erickmacena.retome.domain.sessao.CsvSessoes
import java.io.IOException
import java.io.OutputStream
import java.io.OutputStreamWriter

private const val MIME_CSV = "text/csv"

class ArmazenamentoSafCsv(
    private val documento: DocumentoCsvSaf,
) : ArmazenamentoCsv {
    constructor(context: Context, treeUri: Uri) : this(DocumentoCsvSaf(context, treeUri))

    override fun existe(): Boolean = documento.localizar() is Localizacao.Encontrado

    override fun ler(): LeituraArmazenamentoCsv =
        when (val localizacao = documento.localizar()) {
            Localizacao.Ausente -> LeituraArmazenamentoCsv.Ausente
            Localizacao.Erro -> LeituraArmazenamentoCsv.Erro
            is Localizacao.Encontrado ->
                documento.ler(localizacao.uri)?.let { LeituraArmazenamentoCsv.Conteudo(it) }
                    ?: LeituraArmazenamentoCsv.Erro
        }

    override fun gravarCabecalho(): Boolean =
        existe() ||
            tentarGravacao {
                documento.criar()?.let { uri ->
                    documento.escrever(uri, CsvSessoes.formatarCabecalho(), "wt")
                    true
                } ?: false
            }

    override fun anexarLinha(linha: String): Boolean =
        tentarGravacao {
            when (val localizacao = documento.localizar()) {
                Localizacao.Erro -> false
                Localizacao.Ausente ->
                    documento.criar()?.let { uri ->
                        documento.escrever(uri, CsvSessoes.formatarCabecalho() + linha + "\n", "wt")
                        true
                    } ?: false

                is Localizacao.Encontrado -> anexarNoDocumento(localizacao.uri, linha)
            }
        }

    override fun gravarConteudo(
        texto: String,
        substituir: Boolean,
    ): ResultadoGravacaoConteudo =
        try {
            when (val localizacao = documento.localizar()) {
                Localizacao.Erro -> ResultadoGravacaoConteudo.ERRO
                is Localizacao.Encontrado ->
                    if (!substituir) {
                        ResultadoGravacaoConteudo.JA_EXISTE
                    } else {
                        documento.escrever(localizacao.uri, texto, "wt")
                        ResultadoGravacaoConteudo.SUCESSO
                    }

                Localizacao.Ausente ->
                    documento.criar()?.let { uri ->
                        documento.escrever(uri, texto, "wt")
                        ResultadoGravacaoConteudo.SUCESSO
                    } ?: ResultadoGravacaoConteudo.ERRO
            }
        } catch (_: IOException) {
            ResultadoGravacaoConteudo.ERRO
        } catch (_: SecurityException) {
            ResultadoGravacaoConteudo.ERRO
        } catch (_: IllegalArgumentException) {
            ResultadoGravacaoConteudo.ERRO
        }

    override fun copiarPara(saida: OutputStream): Boolean {
        val localizacao = documento.localizar()
        if (localizacao !is Localizacao.Encontrado) return false
        return documento.copiar(localizacao.uri, saida)
    }

    private fun tentarGravacao(bloco: () -> Boolean): Boolean =
        try {
            bloco()
        } catch (_: IOException) {
            false
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        } catch (_: UnsupportedOperationException) {
            false
        }

    private fun anexarNoDocumento(
        uri: Uri,
        linha: String,
    ): Boolean = tentarAnexo(uri, linha) || anexarReescrevendo(uri, linha)

    private fun tentarAnexo(
        uri: Uri,
        linha: String,
    ): Boolean =
        try {
            documento.escrever(uri, linha + "\n", "wa")
            true
        } catch (_: IOException) {
            false
        } catch (_: UnsupportedOperationException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }

    private fun anexarReescrevendo(
        uri: Uri,
        linha: String,
    ): Boolean {
        val textoAtual = documento.ler(uri) ?: return false
        val sufixo = if (textoAtual.endsWith("\n") || textoAtual.isEmpty()) "" else "\n"
        return try {
            documento.escrever(uri, textoAtual + sufixo + linha + "\n", "wt")
            true
        } catch (_: IOException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}

class DocumentoCsvSaf(
    context: Context,
    private val treeUri: Uri,
) {
    private val resolvedor = context.applicationContext.contentResolver

    fun localizar(): Localizacao {
        val pai = documentoPasta() ?: return Localizacao.Erro
        return try {
            val idPai = DocumentsContract.getDocumentId(pai)
            val filhos = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, idPai)
            val localizacao =
                resolvedor
                    .query(
                        filhos,
                        arrayOf(
                            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                        ),
                        null,
                        null,
                        null,
                    )?.use { cursor -> buscarNoCursor(cursor) }
            localizacao ?: Localizacao.Erro
        } catch (_: SecurityException) {
            Localizacao.Erro
        } catch (_: IllegalArgumentException) {
            Localizacao.Erro
        }
    }

    fun criar(): Uri? {
        val pai = documentoPasta() ?: return null
        return DocumentsContract.createDocument(resolvedor, pai, MIME_CSV, CsvSessoes.NOME_ARQUIVO)
    }

    fun ler(documento: Uri): String? =
        try {
            resolvedor.openInputStream(documento)?.use { entrada ->
                String(entrada.readBytes(), Charsets.UTF_8)
            }
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }

    fun copiar(
        documento: Uri,
        saida: OutputStream,
    ): Boolean =
        try {
            resolvedor.openInputStream(documento)?.use { entrada ->
                entrada.copyTo(saida)
                true
            } ?: false
        } catch (_: IOException) {
            false
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }

    fun escrever(
        documento: Uri,
        texto: String,
        modo: String,
    ) {
        val saida =
            resolvedor.openOutputStream(documento, modo)
                ?: throw IOException("Fluxo de escrita indisponivel")
        OutputStreamWriter(saida, Charsets.UTF_8).use { escritor ->
            escritor.write(texto)
            escritor.flush()
        }
    }

    private fun buscarNoCursor(cursor: Cursor): Localizacao {
        val colunaId = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
        val colunaNome = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
        var encontrado: Uri? = null
        while (cursor.moveToNext() && encontrado == null) {
            val nome = if (colunaNome >= 0) cursor.getString(colunaNome) else null
            if (nome == CsvSessoes.NOME_ARQUIVO) {
                val idDocumento = cursor.getString(colunaId)
                encontrado = DocumentsContract.buildDocumentUriUsingTree(treeUri, idDocumento)
            }
        }
        return encontrado?.let { Localizacao.Encontrado(it) } ?: Localizacao.Ausente
    }

    private fun documentoPasta(): Uri? =
        try {
            val idArvore = DocumentsContract.getTreeDocumentId(treeUri)
            DocumentsContract.buildDocumentUriUsingTree(treeUri, idArvore)
        } catch (_: IllegalArgumentException) {
            null
        }
}

sealed interface Localizacao {
    data class Encontrado(
        val uri: Uri,
    ) : Localizacao

    data object Ausente : Localizacao

    data object Erro : Localizacao
}

class AndroidPermissaoPastaCsv(
    context: Context,
) : PermissaoPastaCsv {
    private val resolvedor = context.applicationContext.contentResolver

    override fun capturar(uri: String): Boolean {
        val destino = Uri.parse(uri)
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        return try {
            resolvedor.takePersistableUriPermission(destino, flags)
            resolvedor.persistedUriPermissions.any {
                it.uri == destino && it.isReadPermission && it.isWritePermission
            }
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
    }
}

class AndroidRotuloPastaCsv(
    context: Context,
) {
    private val aplicacao = context.applicationContext

    fun rotulo(uriTexto: String?): String? {
        if (uriTexto.isNullOrBlank()) return null
        return try {
            val tree = Uri.parse(uriTexto)
            val documento =
                DocumentsContract.buildDocumentUriUsingTree(
                    tree,
                    DocumentsContract.getTreeDocumentId(tree),
                )
            val nome =
                aplicacao.contentResolver
                    .query(
                        documento,
                        arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                        null,
                        null,
                        null,
                    )?.use { cursor ->
                        if (cursor.moveToFirst()) cursor.getString(0) else null
                    }
            nome?.takeIf { it.isNotBlank() } ?: nomeAlternativo(tree)
        } catch (_: SecurityException) {
            nomeAlternativo(Uri.parse(uriTexto))
        } catch (_: IllegalArgumentException) {
            nomeAlternativo(Uri.parse(uriTexto))
        }
    }

    private fun nomeAlternativo(tree: Uri): String {
        val decodificado = Uri.decode(tree.lastPathSegment.orEmpty())
        val pasta = decodificado.substringAfterLast(':').substringAfterLast('/')
        return pasta.takeIf { it.isNotBlank() } ?: "Pasta escolhida"
    }
}
