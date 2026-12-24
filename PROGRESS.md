# PROGRESS

- **Projeto:** Retome
- **Porte:** Médio
- **Ciclo/fase/etapa atuais:** Fase 7 — rascunho do setup inicial aguardando aprovação
- **Próximo passo:** após aprovação (e conclusão das pendências de KVM e do GitHub), Fase 8 — geração dos prompts de execução
- **Validações:** ver tabela abaixo

## Pendências abertas

- **Emulador/KVM (F-03/F-04/Gate completo):** instalar o APK, capturar tela, executar `connectedDebugAndroidTest` e o gate completo estão pendentes porque o usuário `erick` não está no grupo `kvm`; a emulação por software (TCG) não conclui o boot do Android 16. Destravar com `sudo usermod -aG kvm erick`, nova sessão WSL, `id -nG` contendo `kvm` e `emulator -accel-check` acessível; depois rodar `./scripts/android/emulator-iniciar.sh` e `./scripts/gate-completo.sh` (passos também em `README.md`). Não declarar etapa pronta com essa verificação pendente.
- **GitHub (F-08):** `main` publicada e ruleset `main-protegida` aplicado em 2026-12-24: PR obrigatório, checks obrigatórios `gate-rapido` e `gate-completo`, branches atualizadas antes do merge, force-push e remoção bloqueados, bypass só para administrador e revisão de Code Owners para CI/gates/build. Falta mesclar o PR #1 (`fix/ci-workflow`, checks verdes), que corrige a validação do workflow e registra os checks, usando o bypass de administrador por ser alteração de arquivo do `CODEOWNERS`; depois remover a branch `fix/ci-workflow`. Token fine-grained do agente criado pelo dono, sem administração (conteúdo/PR com leitura/escrita, metadata com leitura), salvo fora do repositório com permissão `600` e exposto como `GH_TOKEN` somente nas sessões do Pi neste projeto via `shellCommandPrefix` em `.pi/settings.json`; verificado `gh auth status` em shell com o prefixo. PR #1 inclui esta configuração.

## Decisões vigentes

- Porte Médio — triagem da Fase 0.
- Nome definitivo: Retome — Fase 1.
- Apenas metadados de atividade, sem dados sensíveis; registros de uso não vão para o repositório — Fase 1.
- Ferramentas de design: Google Stitch para telas e Recraft para a marca — Fase 2.
- Contrato visual consolidado em `docs/02-interfaces.md` — Fase 2.
- CSV com `aplicativo,atividade,inicio,fim,duracao_segundos`; nome da atividade opcional (até 40 caracteres) — Fase 2 / `docs/01-especificacao.md` v1.2.
- Arquitetura local com CSV como fonte de verdade, checkpoint por minuto e arquivos JSON individuais por sessão — Fase 3 / `docs/03-arquitetura.md`.
- Stack Kotlin + Jetpack Compose (API 36), persistência CSV/DataStore/JSON por sessão, serviço em primeiro plano com UsageStats e ferramentas F-01 a F-08 aprovadas — Fase 4 / `docs/04-tecnologias.md`.
- Skills externas mínimas fixadas em `android/skills` v1.0.28 e `gradle/gradle-skills` 1.1.0, em `skills-externas/` via `.pi/settings.json`, sem misturar com `.agents/` — Fase 5 / `docs/05-qualidade-e-testes.md`.
- Marcos do MVP confirmados: Marco 01 na Etapa 04 e Marco 02 na Etapa 06 — Fase 6 / `docs/06-plano-de-etapas.md`.
- Setup Android: AGP 9.0.1 + Gradle 9.1.0 + Kotlin 2.2.10 com `compileSdk`/`targetSdk` 36; Compose BOM 2026.06.01, Core KTX 1.18.0 e Activity Compose 1.13.1 (versões mais novas exigem `compileSdk 37`/AGP 9.1+); dependências travadas com dependency locking — Fase 7.
- Gates oficiais em `scripts/gate-rapido.sh` e `scripts/gate-completo.sh`; pre-commit local em `.githooks/pre-commit` (`git config core.hooksPath .githooks`); CI GitHub Actions com jobs obrigatórios `gate-rapido` e `gate-completo` e actions fixadas por SHA; ktlint não formata Markdown (quebra de prosa preservada) — Fase 7.
- Ruleset `main-protegida` ativo na `main` com PR obrigatório, checks `gate-rapido`/`gate-completo`, force-push e remoção bloqueados, bypass de administrador e revisão de Code Owners para CI/gates/build — Fase 7.
- Ferramentas F-01 a F-08 instaladas com versões fixadas (JDK 17 Temurin, Android SDK/Emulator API 36, scripts `adb`, ktlint/detekt/lint, gitleaks 8.30.1, OSV-Scanner 2.8.1, `gh`); 5 skills externas instaladas em `skills-externas/`; emulador pendente de KVM — Fase 7 / `docs/04-tecnologias.md` v1.1.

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
