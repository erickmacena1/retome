# Prompts de execução — Retome

Índice dos prompts gerados na Fase 8. Cada etapa roda em sessão nova, em contexto limpo, com o prompt correspondente; as regras comuns ficam em `AGENTS.md` e nas instruções compartilhadas de `.agents/instrucoes/`, e as skills fixas em `.agents/skills/`. As skills externas de `skills-externas/` (carregadas por `.pi/settings.json`) são apoio opcional e não substituem o toolkit.

| Arquivo | Uso | Marco |
|---|---|---|
| `etapa-01.md` | Fundação visual, tema, ícone e navegação | Não |
| `etapa-02.md` | Boas-vindas, permissões, Início e Configurações | Não |
| `etapa-03.md` | CSV e pasta configurável via SAF | Não |
| `etapa-04.md` | Sessão ativa, notificações e registro em CSV | **Marco 01** |
| `etapa-05.md` | Checkpoint, recuperação e pendências | Não |
| `etapa-06.md` | Histórico, exportação e acabamento | **Marco 02** (última do ciclo) |
| `revisao.md` | Revisão independente após marco aprovado ou sob solicitação | — |

## Como executar

- Para cada etapa, abra uma sessão nova no repositório e use a skill `executar-etapa` com o prompt `docs/prompts/etapa-NN.md` (ou cole o prompt no agente, conforme o ambiente). Nunca execute duas etapas na mesma sessão.
- Após cada marco aprovado, abra uma sessão independente e invoque a skill `revisao` usando `docs/prompts/revisao.md`, indicando a etapa/marco a revisar.
- Em marco reprovado, os ajustes rodam em sessão nova na mesma branch da etapa com um prompt de ajuste derivado do prompt da etapa (`docs/prompts/etapa-NNa-ajuste.md`), sem alterar o plano; registre o motivo no prompt e no índice.
- Se o plano de etapas mudar, atualize os prompts afetados, este índice e `docs/06-plano-de-etapas.md`.
