# PROGRESS

- **Projeto:** Retome
- **Porte:** Médio
- **Ciclo/fase/etapa atuais:** Fase 4 — rascunho de tecnologias, ADRs e ferramentas aguardando aprovação
- **Próximo passo:** após aprovação, iniciar a Fase 5 (qualidade, testes e segurança)
- **Validações:** ver tabela abaixo

## Pendências abertas

- Instalar na Fase 7 as ferramentas aprovadas de build/SDK/emulador (ambiente atual sem JDK e Android SDK).

## Decisões vigentes

- Porte Médio — triagem da Fase 0.
- Nome definitivo: Retome — Fase 1.
- Apenas metadados de atividade, sem dados sensíveis; registros de uso não vão para o repositório — Fase 1.
- Ferramentas de design: Google Stitch para telas e Recraft para a marca — Fase 2.
- Contrato visual consolidado em `docs/02-interfaces.md` — Fase 2.
- CSV com `aplicativo,atividade,inicio,fim,duracao_segundos`; nome da atividade opcional (até 40 caracteres) — Fase 2 / `docs/01-especificacao.md` v1.2.
- Arquitetura local com CSV como fonte de verdade, checkpoint por minuto e fila de pendências sem bloqueio — Fase 3 / `docs/03-arquitetura.md`.

## Tabela de validações

| Fase | Entrega | Quem validou | Data |
|---|---|---|---|
| 0 | Triagem de porte e repositório inicial | Erick | 2026-12-22 |
| 1 | Especificação inicial e ideias | Erick | 2026-12-22 |
| 2 | Interfaces, contrato visual e marca | Erick | 2026-12-22 |
| 3 | Arquitetura | Erick | 2026-12-22 |
