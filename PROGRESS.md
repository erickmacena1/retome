# PROGRESS

- **Projeto:** Retome
- **Porte:** Médio
- **Ciclo/fase/etapa atuais:** Ciclo 01 — Fase 7 (preparação do ciclo)
- **Próximo passo:** arquivar resumo anterior, verificar fluxo GitHub/AGENTS e preparar o ciclo
- **Validações:** ver tabela abaixo

## Pendências abertas

- Divergência entre documentação v1 e código: os documentos descrevem o app completo, mas o código tem só a fundação visual da Etapa 01; considerar o código atual como base real e `plan.md`/`docs/ddd.md` como guia da mudança.
- Remover `plan.md` quando todos os seus itens estiverem incorporados aos documentos definitivos do projeto (até a Fase 8).

## Decisões vigentes

- Porte Médio — triagem da Fase 0.
- Nome definitivo: Retome — Fase 1.
- Apenas metadados de sessão, sem dados sensíveis; registros de uso não vão para o repositório — Fase 1.
- Ferramentas de design: Google Stitch para telas e Recraft para a marca — Fase 2.
- Contrato visual consolidado em `docs/02-interfaces.md` v1.2 com lista de passatempos, gerenciamento, arquivo vinculado e campo “Nome” — Fase 3.
- CSV com `aplicativo,atividade,inicio,fim,duracao_segundos`; nome personalizado opcional (até 40 caracteres; campo “Nome”) — Fase 1 / `docs/01-especificacao.md` v1.3.
- Arquitetura local com CSV como fonte de verdade, checkpoint por minuto e arquivos JSON individuais por sessão — Fase 3 / `docs/03-arquitetura.md`.
- Stack Kotlin + Jetpack Compose (API 36), persistência CSV/DataStore/JSON por sessão, serviço em primeiro plano com UsageStats e ferramentas F-01 a F-08 aprovadas — Fase 4 / `docs/04-tecnologias.md`.
- Skills externas mínimas fixadas em `android/skills` v1.0.28 e `gradle/gradle-skills` 1.1.0, em `skills-externas/` via `.pi/settings.json`, sem misturar com `.agents/` — Fase 5 / `docs/05-qualidade-e-testes.md`.
- Marcos do MVP confirmados: Marco 01 na Etapa 04 e Marco 02 na Etapa 06 — Fase 6 / `docs/06-plano-de-etapas.md`.
- Setup Android: AGP 9.0.1 + Gradle 9.1.0 + Kotlin 2.2.10 com `compileSdk`/`targetSdk` 36; Compose BOM 2026.06.01, Core KTX 1.18.0 e Activity Compose 1.13.1 (versões mais novas exigem `compileSdk 37`/AGP 9.1+); dependências travadas com dependency locking — Fase 7.
- Gates oficiais em `scripts/gate-rapido.sh` e `scripts/gate-completo.sh`; pre-commit local em `.githooks/pre-commit` (`git config core.hooksPath .githooks`); CI GitHub Actions com jobs obrigatórios `gate-rapido` e `gate-completo` e actions fixadas por SHA; ktlint não formata Markdown (quebra de prosa preservada) — Fase 7.
- GitHub: `main` protegida pelo ruleset `main-protegida` (PR obrigatório, checks `gate-rapido`/`gate-completo`, branches atualizadas, force-push e remoção bloqueados, bypass de administrador e revisão de Code Owners para CI/gates/build); agente usa token fine-grained sem administração via `shellCommandPrefix` em `.pi/settings.json`, lendo o token fora do repositório — Fase 7 / `README.md`.
- Ferramentas F-01 a F-08 instaladas e verificadas com versões fixadas (JDK 17 Temurin, Android SDK/Emulator API 36 com KVM, scripts `adb`, ktlint/detekt/lint, gitleaks 8.30.1, OSV-Scanner 2.8.1, `gh`); 5 skills externas instaladas em `skills-externas/`; gate rápido e gate completo verdes — Fase 7 / `docs/04-tecnologias.md` v1.2.
- Prompts de execução das 6 etapas e de revisão em `docs/prompts/`, com índice em `docs/prompts/README.md`; cada etapa roda em sessão nova — Fase 8 / `docs/06-plano-de-etapas.md`.
- Termo do domínio: passatempo (`Pastime`); coluna `atividade` do CSV mantém o nome histórico e guarda o nome personalizado — Fase 1 / `docs/01-especificacao.md` v1.3, `docs/ddd.md`.
- Lista de passatempos com arquivo vinculado opcional, mesmo app com vários passatempos, migração por sinais de uso/configuração antiga; CSV inalterado e ReadEra apenas app de teste — Fase 1 / `docs/01-especificacao.md` v1.3.
- Deltas do ciclo 01: passatempos em chave JSON versionada no DataStore, CSV inalterado, arquivo vinculado via SAF com permissão persistente e reconciliação de URIs; dependências compatíveis com `compileSdk 36`/AGP 9.0.1 (`navigation-compose 2.9.8`, `datastore-preferences 1.2.1`, `kotlinx-serialization-json 1.9.0`, `kotlinx-coroutines-test 1.9.0`) — Fase 4 / `docs/03-arquitetura.md` v1.3, `docs/04-tecnologias.md` v1.3, `docs/adr/006-passatempos-configurados.md`.

## Tabela de validações

| Fase | Entrega | Quem validou | Data |
|---|---|---|---|
| 0 | Triagem de porte e repositório inicial | Erick | 2026-12-22 |
| 1 | Especificação inicial e ideias | Erick | 2026-12-22 |
| 2 | Interfaces, contrato visual e marca | Erick | 2026-12-22 |
| 3 | Arquitetura | Erick | 2026-12-22 |
| 4 | Tecnologias, ADRs e ferramentas | Erick | 2026-12-22 |
| 5 | Qualidade, testes e segurança | Erick | 2026-12-22 |
| 6 | Plano de etapas e roteiros de marco | Erick | 2026-12-22 |
| 7 | Setup inicial, ferramentas, CI, ruleset e skills externas | Erick | 2026-12-24 |
| 8 | Prompts de execução e revisão | Erick | 2026-12-24 |
| 0 (ciclo 01) | Leitura, linha de base e triagem | Erick | 2026-12-27 |
| 1 (ciclo 01) | Especificação da mudança e linguagem ubíqua | Erick | 2026-12-27 |
| 2 (ciclo 01) | Análise de impacto | Erick | 2026-12-27 |
| 3 (ciclo 01) | Interfaces, contrato visual e marca | Erick | 2026-12-27 |
| 4 (ciclo 01) | Arquitetura, tecnologias, ADR 006 e ferramentas | Erick | 2026-12-27 |
| 5 (ciclo 01) | Qualidade, testes e segurança | Erick | 2026-12-27 |
| 6 (ciclo 01) | Plano de etapas e roteiros de marco | Erick | 2026-12-27 |
