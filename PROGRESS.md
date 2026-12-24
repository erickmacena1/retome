# PROGRESS

- **Projeto:** Retome
- **Porte:** Médio
- **Ciclo/fase/etapa atuais:** Fase 6 concluída
- **Próximo passo:** Fase 7 — setup inicial
- **Validações:** ver tabela abaixo

## Pendências abertas

- Instalar e verificar na Fase 7 as ferramentas aprovadas F-01 a F-08 (ambiente atual sem JDK e Android SDK).
- Instalar e verificar na Fase 7 as 5 skills externas aprovadas (`android/skills` v1.0.28 e `gradle/gradle-skills` 1.1.0) em `skills-externas/`, com `.pi/settings.json`, conforme `docs/05-qualidade-e-testes.md`.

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
