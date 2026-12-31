# Prompts de execução — Retome

Índice dos prompts gerados na Fase 8 do Ciclo 01. Cada etapa roda em sessão nova, em contexto limpo, com o prompt correspondente; as regras comuns ficam em `AGENTS.md` e nas instruções compartilhadas de `.agents/instrucoes/`, e as skills fixas em `.agents/skills/`. As skills externas de `skills-externas/` (carregadas por `.pi/settings.json`) são apoio opcional e não substituem o toolkit.

| Arquivo | Uso | Marco |
|---|---|---|
| `etapa-01.md` | Fundação visual, tema, ícone e navegação (já executada na v1; base de código do ciclo) | Não |
| `etapa-02.md` | Fundação, primeiro acesso e Configurações | Não |
| `etapa-03.md` | Núcleo de passatempos, migração e integrações Android | Não |
| `etapa-04.md` | Telas de Início, Passatempos, formulário e escolher app | Não |
| `etapa-05.md` | CSV, pasta configurável, Histórico e exportação | Não |
| `etapa-06.md` | Sessão ativa, notificações e execução com/sem arquivo | **Marco 01** |
| `etapa-06a-ajuste.md` | Ajustes do Marco 01 (issue #11): flicker, vibração, aparência, Histórico em Dia, nome 60, toque longo e centralização da Início | **Marco 01** (revalidação) |
| `etapa-07.md` | Checkpoint, recuperação e pendências | Não |
| `etapa-08.md` | Acabamento visual, acessibilidade, regressão e validação final | **Marco 02** (última do ciclo) |
| `revisao.md` | Revisão independente após marco aprovado ou sob solicitação | — |

## Como executar

- O plano vigente é o do Ciclo 01 em `docs/06-plano-de-etapas.md`: as Etapas 02–08 substituem as Etapas 02–06 da v1 (histórico preservado no documento; os prompts antigos foram substituídos). A Etapa 01 já foi executada e corresponde à fundação visual atual; as novas sessões começam na Etapa 02.
- Para cada etapa, abra uma sessão nova no repositório e use a skill `executar-etapa` com o prompt `docs/prompts/etapa-NN.md` (ou cole o prompt no agente, conforme o ambiente). Nunca execute duas etapas na mesma sessão.
- No Ciclo 01 com fluxo de PR ativo, cada etapa roda em branch `etapa-NN` criada a partir de `ciclo-01` e abre PR contra `ciclo-01`; não integre a branch do ciclo em `main` durante o ciclo. Sem fluxo de PR ativo, siga o fallback local das instruções compartilhadas.
- Após cada marco aprovado, abra uma sessão independente e invoque a skill `revisao` usando `docs/prompts/revisao.md`, indicando a etapa/marco a revisar.
- Em marco reprovado, os ajustes rodam em sessão nova na mesma branch da etapa com um prompt de ajuste derivado do prompt da etapa (`docs/prompts/etapa-NNa-ajuste.md`), sem alterar o plano; registre o motivo no prompt e no índice.
- O ajuste atual do Marco 01 é `etapa-06a-ajuste.md` (issue #11), derivado de `etapa-06.md`; roda em sessão nova na branch `etapa-06` e, após o build, o roteiro `docs/testes/marco-01.md` volta para validação humana antes de qualquer integração.
- Se o plano de etapas mudar, atualize os prompts afetados, este índice e `docs/06-plano-de-etapas.md`.
