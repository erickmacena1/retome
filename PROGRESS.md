# PROGRESS

- **Projeto:** Retome
- **Porte:** Médio
- **Ciclo/fase/etapa atuais:** Ciclo 01 — Etapa 06 executada; Marco 01 aguardando validação humana
- **Próximo passo:** validar o Marco 01 em aparelho Samsung real com ReadEra e arquivos sintéticos (`docs/testes/marco-01.md`, commit `132a394`); após “aprovado”, integrar o PR e iniciar a Etapa 07 em sessão nova
- **Validações:** ver tabela abaixo

## Pendências abertas

- Validar o Marco 01 (Etapa 06) no aparelho real; o PR da branch `etapa-06` aguarda aprovação humana antes de integrar.
- Executar as Etapas 07–08 do Ciclo 01 após a validação do Marco 01 (Etapas 01–06 executadas).
- `docs/testes/regressao.md` será criado no primeiro fechamento; a partir dele, mantê-lo como referência de regressão.

## Decisões vigentes

- Projeto pessoal Android 16, offline, Kotlin + Compose (API 36), pacote `com.erickmacena.retome` — `docs/01-especificacao.md` v1.3, `docs/04-tecnologias.md` v1.3.
- Contrato visual v1.2 com lista de passatempos, gerenciamento, arquivo vinculado e campo “Nome” — `docs/02-interfaces.md`.
- CSV `aplicativo,atividade,inicio,fim,duracao_segundos` inalterado e nome personalizado opcional (até 40 caracteres) — `docs/01-especificacao.md` v1.3.
- Passatempos em chave JSON versionada no DataStore, migração idempotente por sinais de uso/configuração antiga; arquivo vinculado via SAF com permissão persistente e reconciliação de URIs; ADR 006 — `docs/03-arquitetura.md` v1.3.
- CSV `sessoes.csv` append-only serializado com leitura tolerante (< 60 s e linhas inválidas ignoradas), pasta interna padrão ou árvore SAF com conflito “Cancelar”/“Substituir”, Histórico restrito aos períodos correntes (Dia/Semana/Mês) e exportação via cache + `FileProvider` — `docs/01-especificacao.md` v1.3, `docs/03-arquitetura.md` v1.3.
- Dependências do ciclo: `navigation-compose 2.9.8`, `datastore-preferences 1.2.1`, `kotlinx-serialization-json 1.9.0`, `kotlinx-coroutines-test 1.9.0`; ferramentas F-01 a F-08 mantidas sem ferramenta nova — `docs/04-tecnologias.md` v1.3.
- Gates oficiais `./scripts/gate-rapido.sh` e `./scripts/gate-completo.sh`, pre-commit, CI com checks `gate-rapido`/`gate-completo`; skills externas fixadas em `skills-externas/` — `docs/05-qualidade-e-testes.md` v1.3, `docs/04-tecnologias.md` v1.3.
- Plano do ciclo: Etapas 02–08 e Marcos 01 (Etapa 06) e 02 (Etapa 08), substituindo as Etapas 02–06 da v1 não executadas — `docs/06-plano-de-etapas.md` v1.1, `docs/testes/marco-01.md`, `docs/testes/marco-02.md`.
- Fluxo GitHub: `main` e `ciclo-01` publicadas e protegidas pelos rulesets `main-protegida` e `ciclos-protegidos`; `main` sem commits de merge; PRs das etapas vão para `ciclo-01` — `README.md`, `.github/`.
- Privacidade: apenas metadados de sessão e configuração local dos passatempos; nunca conteúdo de arquivos/livros; dados 100% sintéticos — `AGENTS.md`, `docs/01-especificacao.md` v1.3.
- Sessão ativa via `StartSessionForPastime`, serviço em primeiro plano `specialUse` (`FOREGROUND_SERVICE`/`FOREGROUND_SERVICE_SPECIAL_USE`), snapshot de pacote/rótulo/nome/intervalo no início e apenas uma sessão por vez; notificações em três canais (persistente silenciosa e imediata sem botões, eventos com som padrão e inicial com som/vibração leve) — `docs/02-interfaces.md` v1.2, `docs/03-arquitetura.md` v1.3, `docs/01-especificacao.md` v1.3.
- Monitoramento por `UsageStatsManager`/`UsageEvents` e `AppOpsManager` + `ACTION_SCREEN_OFF`: encerra ao sair/trocar de app ou desligar a tela, revogação do Acesso ao uso usa o último instante válido, sessões < 60 s são descartadas e ≥ 60 s gravam no CSV sem URI/arquivo/`PastimeId`; falha de escrita guarda pendência mínima em `filesDir/session-store` para a Etapa 07 — `docs/03-arquitetura.md` v1.3, `docs/05-qualidade-e-testes.md` v1.3.
- Etapa 06 sem novas dependências; `ReadEra` é apenas app de teste da v1, não padrão do produto; validar manualmente EPUB/MOBI/PDF — `docs/01-especificacao.md` v1.3.

## Tabela de validações

| Fase | Entrega | Quem validou | Data |
|---|---|---|---|
| Ciclo inicial | Fases 0–8: especificação, design, arquitetura, ferramentas, qualidade, plano, setup, GitHub/CI e prompts | Erick | 2026-12-22 a 2026-12-24 |
| 0 (ciclo 01) | Leitura, linha de base e triagem | Erick | 2026-12-27 |
| 1 (ciclo 01) | Especificação da mudança e linguagem ubíqua | Erick | 2026-12-27 |
| 2 (ciclo 01) | Análise de impacto | Erick | 2026-12-27 |
| 3 (ciclo 01) | Interfaces, contrato visual e marca | Erick | 2026-12-27 |
| 4 (ciclo 01) | Arquitetura, tecnologias, ADR 006 e ferramentas | Erick | 2026-12-27 |
| 5 (ciclo 01) | Qualidade, testes e segurança | Erick | 2026-12-27 |
| 6 (ciclo 01) | Plano de etapas e roteiros de marco | Erick | 2026-12-27 |
| 7 (ciclo 01) | Preparação do ciclo (histórico, AGENTS, fluxo GitHub) | Erick | 2026-12-27 |
| 8 (ciclo 01) | Prompts de execução e revisão | Erick | 2026-12-27 |
