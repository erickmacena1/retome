package com.erickmacena.retome.data.sessao

import com.erickmacena.retome.domain.pastime.LinkedFile
import com.erickmacena.retome.domain.pastime.Pastime
import com.erickmacena.retome.domain.pastime.PastimeId
import com.erickmacena.retome.domain.permissoes.EstadoPermissoes
import com.erickmacena.retome.domain.permissoes.StatusPermissao
import com.erickmacena.retome.domain.sessao.Relogio
import com.erickmacena.retome.domain.sessao.SessaoEmAndamento
import com.erickmacena.retome.fakes.FakeAppAvailabilityChecker
import com.erickmacena.retome.fakes.FakeAppFileAcceptanceChecker
import com.erickmacena.retome.fakes.FakeFileAvailabilityChecker
import com.erickmacena.retome.fakes.FakeGerenciadorPermissoes
import com.erickmacena.retome.fakes.FakePreferenciasRepository
import com.erickmacena.retome.platform.launch.AberturaAlvo
import com.erickmacena.retome.platform.launch.AcaoAbertura
import com.erickmacena.retome.platform.launch.MotivoFalhaAbertura
import com.erickmacena.retome.platform.launch.ResolvedorIntentsAbertura
import com.erickmacena.retome.platform.launch.TargetAppLauncher
import com.erickmacena.retome.platform.pacote.AvaliadorDisponibilidade
import com.erickmacena.retome.platform.pacote.DisponibilidadeApp
import com.erickmacena.retome.platform.pacote.ProblemaDisponibilidade
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class StartSessionForPastimeTest {
    private val inicio = Instant.parse("2026-12-22T15:00:00.000Z")

    private class FakeServico(
        private val eventos: MutableList<String>,
        var falha: Boolean = false,
    ) : ControladorServicoSessao {
        val snapshots = mutableListOf<SessaoEmAndamento>()
        var cancelamentos = 0

        override fun iniciar(snapshot: SessaoEmAndamento) {
            if (falha) throw IllegalStateException("falha sintetica")
            snapshots += snapshot
            eventos += "servico"
        }

        override fun cancelar() {
            cancelamentos++
            eventos += "cancelar"
        }
    }

    private class FakeResolvedor(
        private val eventos: MutableList<String>,
        var temNormal: Boolean = true,
        var falha: MotivoFalhaAbertura? = null,
    ) : ResolvedorIntentsAbertura {
        val alvos = mutableListOf<AberturaAlvo>()

        override fun temIntentNormal(pacote: String): Boolean {
            eventos += "verificar_normal"
            return temNormal
        }

        override fun executar(alvo: AberturaAlvo): MotivoFalhaAbertura? {
            eventos += "abrir"
            if (falha == null) alvos += alvo
            return falha
        }
    }

    private inner class Ambiente(
        val prefs: FakePreferenciasRepository = FakePreferenciasRepository(),
        val permissoes: FakeGerenciadorPermissoes =
            FakeGerenciadorPermissoes(
                EstadoPermissoes(
                    acessoUso = StatusPermissao.CONCEDIDA,
                    notificacoes = StatusPermissao.CONCEDIDA,
                ),
            ),
        val estado: EstadoSessaoAtivaEmMemoria = EstadoSessaoAtivaEmMemoria(),
        val eventos: MutableList<String> = mutableListOf(),
        var falhaServico: Boolean = false,
        var temNormal: Boolean = true,
        var falhaAbertura: MotivoFalhaAbertura? = null,
        var appDisponibilidade: DisponibilidadeApp = DisponibilidadeApp.DISPONIVEL,
        var arquivoAcessivel: Boolean = true,
        var aceite: Boolean = true,
    ) {
        val servico = FakeServico(eventos, falhaServico)
        val resolvedor = FakeResolvedor(eventos, temNormal, falhaAbertura)
        val casoDeUso =
            StartSessionForPastime(
                gerenciadorPermissoes = permissoes,
                avaliador =
                    AvaliadorDisponibilidade(
                        FakeAppAvailabilityChecker(mapOf("com.exemplo.app" to appDisponibilidade)),
                        FakeFileAvailabilityChecker { arquivoAcessivel },
                        FakeAppFileAcceptanceChecker { _, _ ->
                            if (aceite) {
                                com.erickmacena.retome.platform.files.ResultadoAceiteTipo.ACEITO
                            } else {
                                com.erickmacena.retome.platform.files.ResultadoAceiteTipo.NAO_ACEITO
                            }
                        },
                    ),
                preferenciasRepository = prefs,
                estadoSessao = estado,
                servicoSessao = servico,
                launcher = TargetAppLauncher(resolvedor),
                relogio = Relogio { inicio },
            )
    }

    private fun pastime(
        id: String = "00000000-0000-4000-8000-000000000001",
        pacote: String = "com.exemplo.app",
        rotulo: String = "Nome do app",
        nome: String? = "Meu livro",
        arquivo: LinkedFile? = null,
    ) = pastimeSintetico(id = id, pacote = pacote, rotulo = rotulo, nome = nome, arquivo = arquivo)

    @Test
    fun `sem acesso ao uso nao inicia sessao nem abre app`() =
        runTest {
            val ambiente =
                Ambiente(
                    permissoes =
                        FakeGerenciadorPermissoes(
                            EstadoPermissoes(acessoUso = StatusPermissao.PENDENTE),
                        ),
                )

            val resultado = ambiente.casoDeUso.executar(pastime())

            assertEquals(ResultadoInicioSessao.SemAcessoUso, resultado)
            assertTrue(ambiente.eventos.isEmpty())
            assertNull(ambiente.estado.atual())
        }

    @Test
    fun `notificacoes negadas nao impedem o inicio da sessao`() =
        runTest {
            val ambiente =
                Ambiente(
                    permissoes =
                        FakeGerenciadorPermissoes(
                            EstadoPermissoes(
                                acessoUso = StatusPermissao.CONCEDIDA,
                                notificacoes = StatusPermissao.NEGADA,
                            ),
                        ),
                )

            val resultado = ambiente.casoDeUso.executar(pastime())

            assertEquals(ResultadoInicioSessao.Iniciada, resultado)
            assertTrue(ambiente.servico.snapshots.isNotEmpty())
            assertTrue(ambiente.estado.atual() != null)
        }

    @Test
    fun `passatempo indisponivel nao inicia sessao`() =
        runTest {
            val casos =
                listOf(
                    { Ambiente(appDisponibilidade = DisponibilidadeApp.DESATIVADO) } to
                        ProblemaDisponibilidade.APP_INDISPONIVEL,
                    {
                        Ambiente(
                            arquivoAcessivel = false,
                        )
                    } to ProblemaDisponibilidade.ARQUIVO_INDISPONIVEL,
                    { Ambiente(aceite = false) } to ProblemaDisponibilidade.TIPO_NAO_ACEITO,
                )
            for ((criar, motivo) in casos) {
                val ambiente = criar()
                val arquivo = if (motivo == ProblemaDisponibilidade.APP_INDISPONIVEL) null else arquivoSintetico()
                val resultado = ambiente.casoDeUso.executar(pastime(arquivo = arquivo))

                assertEquals(ResultadoInicioSessao.Indisponivel(motivo), resultado)
                assertTrue(ambiente.eventos.isEmpty())
                assertNull(ambiente.estado.atual())
            }
        }

    @Test
    fun `registra inicio e inicia servico antes de abrir o app`() =
        runTest {
            val ambiente = Ambiente()
            ambiente.prefs.definirIntervalo(5)

            val resultado = ambiente.casoDeUso.executar(pastime(nome = "  Meu livro  "))

            assertEquals(ResultadoInicioSessao.Iniciada, resultado)
            assertEquals(listOf("servico", "verificar_normal", "abrir"), ambiente.eventos)
            val snapshot = ambiente.servico.snapshots.single()
            assertEquals(inicio, snapshot.inicio)
            assertEquals("com.exemplo.app", snapshot.targetPackage)
            assertEquals("Nome do app", snapshot.appLabel)
            assertEquals("Meu livro", snapshot.customName)
            assertEquals(5, snapshot.intervaloMinutos)
            assertEquals(snapshot, ambiente.estado.atual())
            assertEquals(
                AcaoAbertura.LANCAR_APP,
                ambiente.resolvedor.alvos
                    .single()
                    .acao,
            )
        }

    @Test
    fun `com arquivo abre ACTION_VIEW com uri mime pacote e leitura`() =
        runTest {
            val ambiente = Ambiente()
            val arquivo = arquivoSintetico()

            val resultado = ambiente.casoDeUso.executar(pastime(arquivo = arquivo))

            assertEquals(ResultadoInicioSessao.Iniciada, resultado)
            val alvo = ambiente.resolvedor.alvos.single()
            assertEquals(AcaoAbertura.VISUALIZAR, alvo.acao)
            assertEquals("com.exemplo.app", alvo.pacote)
            assertEquals(arquivo.uri, alvo.uri)
            assertEquals(arquivo.mimeType, alvo.mimeType)
            assertTrue(alvo.concederLeitura)
            val snapshot = ambiente.servico.snapshots.single()
            assertEquals("com.exemplo.app", snapshot.targetPackage)
            assertEquals("Meu livro", snapshot.customName)
        }

    @Test
    fun `falha ao abrir cancela servico e libera estado sem registro`() =
        runTest {
            val ambiente = Ambiente(temNormal = false)

            val resultado = ambiente.casoDeUso.executar(pastime())

            assertEquals(
                ResultadoInicioSessao.FalhaAbertura(MotivoFalhaAbertura.APP_INDISPONIVEL),
                resultado,
            )
            assertEquals(1, ambiente.servico.cancelamentos)
            assertTrue(ambiente.eventos.contains("cancelar"))
            assertNull(ambiente.estado.atual())
            assertTrue(ambiente.resolvedor.alvos.isEmpty())

            val depois = Ambiente()
            assertEquals(ResultadoInicioSessao.Iniciada, depois.casoDeUso.executar(pastime()))
            assertTrue(depois.estado.atual() != null)
        }

    @Test
    fun `excecao do resolvedor cancela sessao e permite nova tentativa`() =
        runTest {
            val ambiente = Ambiente(falhaAbertura = MotivoFalhaAbertura.SEM_PERMISSAO)
            val resultado = ambiente.casoDeUso.executar(pastime(arquivo = arquivoSintetico()))

            assertEquals(
                ResultadoInicioSessao.FalhaAbertura(MotivoFalhaAbertura.SEM_PERMISSAO),
                resultado,
            )
            assertEquals(1, ambiente.servico.cancelamentos)
            assertNull(ambiente.estado.atual())
        }

    @Test
    fun `falha ao iniciar servico libera estado e nao abre app`() =
        runTest {
            val ambiente = Ambiente(falhaServico = true)

            val resultado = ambiente.casoDeUso.executar(pastime())

            assertEquals(
                ResultadoInicioSessao.FalhaAbertura(MotivoFalhaAbertura.FALHA_SERVICO),
                resultado,
            )
            assertNull(ambiente.estado.atual())
            assertTrue(ambiente.resolvedor.alvos.isEmpty())
        }

    @Test
    fun `apenas uma sessao ativa por vez`() =
        runTest {
            val ambiente = Ambiente()
            val primeiro = pastime(id = "1", nome = "Meu livro")
            val segundo = pastime(id = "2", nome = "Meus exercicios")

            assertEquals(ResultadoInicioSessao.Iniciada, ambiente.casoDeUso.executar(primeiro))
            val segunda = ambiente.casoDeUso.executar(segundo)

            assertEquals(ResultadoInicioSessao.SessaoJaAtiva, segunda)
            assertEquals(1, ambiente.servico.snapshots.size)
            assertEquals(1, ambiente.resolvedor.alvos.size)
            assertEquals("Meu livro", ambiente.estado.atual()?.customName)
        }

    @Test
    fun `dois passatempos do mesmo app capturam o mesmo pacote monitorado`() =
        runTest {
            val primeiro = Ambiente()
            assertEquals(
                ResultadoInicioSessao.Iniciada,
                primeiro.casoDeUso.executar(pastime(id = "1", nome = "Meu livro")),
            )
            assertEquals(
                "com.exemplo.app",
                primeiro.servico.snapshots
                    .single()
                    .targetPackage,
            )
            primeiro.estado.liberar(inicio)

            assertEquals(
                ResultadoInicioSessao.Iniciada,
                primeiro.casoDeUso.executar(pastime(id = "2", nome = "Meus exercicios")),
            )
            val snapshots = primeiro.servico.snapshots
            assertEquals(2, snapshots.size)
            assertEquals(snapshots[0].targetPackage, snapshots[1].targetPackage)
            assertEquals("Meu livro", snapshots[0].customName)
            assertEquals("Meus exercicios", snapshots[1].customName)
        }

    private fun arquivoSintetico() =
        LinkedFile(
            uri = "content://provedor-sintetico/documentos/meu-livro",
            fileName = "Meu livro.epub",
            mimeType = "application/epub+zip",
        )

    private fun pastimeSintetico(
        id: String,
        pacote: String,
        rotulo: String,
        nome: String?,
        arquivo: LinkedFile?,
    ): Pastime =
        Pastime(
            id = PastimeId(id),
            targetPackage = pacote,
            appLabel = rotulo,
            customName = nome,
            linkedFile = arquivo,
        )
}
