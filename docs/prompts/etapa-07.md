# Etapa 07 — Checkpoint, recuperação e pendências

Esta é a Etapa 07 do Ciclo 01. Execute somente esta etapa, em sessão nova. Leia, nesta ordem: `AGENTS.md`, `PROGRESS.md`, as instruções compartilhadas referenciadas no `AGENTS.md`, a seção "Etapa 07 — Checkpoint, recuperação e pendências" de `docs/06-plano-de-etapas.md`, as seções "7. Configurações" (pendências e erro de escrita do CSV), "8. Diálogos e estados sem imagem" e "9. Notificações e telas do sistema (não desenhadas)" de `docs/02-interfaces.md`, os componentes 2–6, o modelo de dados e os fluxos 4–7 e 10 de `docs/03-arquitetura.md`, `docs/05-qualidade-e-testes.md` e o roteiro `docs/testes/marco-02.md`. Consulte só se precisar: `docs/01-especificacao.md`, `docs/04-tecnologias.md` e `docs/ddd.md`.

Imagens de referência em `docs/design/telas/`: `07-configuracoes-padrao-claro-360x800.png` e `07-configuracoes-padrao-escuro-360x800.png`; os estados de pendências, erro de escrita e conflito seguem o contrato textual.

## Capacidades necessárias e pré-checagem

- Emulador Android API 36 com KVM, scripts `adb` em `scripts/android/` para encerrar/recriar processo do app, relógio/ID injetáveis nos testes, armazenamento temporário e modelo com capacidade de ver imagens.
- Execute a pré-checagem de capacidades de `.agents/instrucoes/execucao-e-verificacao.md` antes de qualquer alteração.

## Objetivo

Implementar a persistência confiável das sessões e das pendências: arquivos JSON individuais por sessão em `filesDir/session-store/<inicio>.json` com escrita atômica, checkpoint inicial e por minuto completo na mesma rotina da notificação persistente, recuperação de sessão ativa órfã, fila de pendências por `inicio`, quarentena de arquivos inválidos, retentativas e cartão inline em Configurações, sem bloquear novas sessões.

## Requisitos cobertos

- RF-15, RF-16, complemento de RF-06/RF-07/RF-08/RF-10, RNF-02, RNF-05 e RNF-08.

## Escopo

- Um arquivo JSON por sessão em `filesDir/session-store/<inicio>.json`, com escrita atômica e nome derivado do `inicio` sanitizado; objeto com `schemaVersao`, `inicio` autoritativo, `aplicativo`, `atividade`, `estado` (`ativa`/`pendente`), `ultimoCheckpointEm`, `fim` e `duracao_segundos`; no máximo um `estado=ativa`; `aplicativo` e `atividade` são snapshots capturados no início (mesmo de passatempos sem nome ou do mesmo app).
- Checkpoint inicial no início da sessão e atualização a cada minuto completo na mesma rotina da notificação persistente; ao encerrar com ≥ 60 s, converter para `estado=pendente` com `fim`/duração completos e remover o arquivo somente após gravação confirmada no CSV; abaixo de 60 s, remover sem resíduo.
- Recuperar arquivo `estado=ativa` órfão ao abrir o Retome ou recuperar o serviço usando `ultimoCheckpointEm` como `fim`, com duração em múltiplos de 60 s; descartar e remover se < 60 s; não duplicar linha já gravada.
- Centralizar filas e reconciliação em `SessionStore` com escrita serializada: processar pendências válidas em ordem crescente de `inicio` antes da sessão atual; se uma pendência válida antiga falhar, a sessão atual também permanece pendente; mover arquivo inválido/corrompido para `filesDir/session-store/quarentena/` e ignorá-lo sem afetar os demais; remover cada arquivo apenas após sucesso.
- Retentativas ao abrir o Retome, ao recuperar o serviço, ao iniciar nova sessão e ao tocar “Tentar novamente” em Configurações; notificação “Não foi possível registrar a sessão” com som padrão; cartão inline em Configurações com a quantidade de sessões pendentes, “Tentar novamente” e “Escolher outra pasta”, sem popups e sem bloquear novas sessões; pendências não aparecem no Histórico nem na exportação antes de gravadas.
- Integrar a Etapa 06 ao checkpoint/estado ativo e à fila de pendências sem alterar o schema do CSV, os textos de notificações ou os fluxos de permissão e de Configurações já existentes.

## Fora de escopo

- Alterar o CSV para banco ou lista única; reordenar o CSV; botões na notificação persistente; tela própria de sessão ativa; novos passatempos/gerenciamento; alterar schema do CSV; remover ou enfraquecer testes/gates.
- Copiar ou ler conteúdo de arquivos vinculados; usar internet, telemetria, acessibilidade ou permissões amplas.

## Compatibilidade (evolução)

- Preserve o CSV `aplicativo,atividade,inicio,fim,duracao_segundos` e todos os fluxos das Etapas 02–06: início em dois toques, abertura com/sem arquivo, notificações, intervalo, pasta do CSV, permissões, gerenciamento de passatempos e Histórico/exportação.
- Preserve sessões já gravadas e arquivos existentes; a recuperação e a fila devem ser idempotentes e nunca inserir uma sessão mais nova antes de uma pendência válida mais antiga.

## Critérios de aceite e definição de pronto

- Cada sessão ativa tem seu próprio JSON atômico e existe no máximo um `estado=ativa`; checkpoint inicial e atualização por minuto completo funcionam junto à notificação persistente; encerramento normal vira pendente e só é removido após CSV confirmado; sessão < 60 s é removida sem resíduo; sessão ativa órfã é recuperada até o último checkpoint em múltiplos de 60 s ou descartada, sem duplicar linha.
- Pendências válidas são gravadas por `inicio` crescente; falha em pendência anterior impede anexar a mais nova; arquivos inválidos vão para quarentena e não bloqueiam os demais; retentativas ocorrem ao abrir o app, iniciar nova sessão e tocar “Tentar novamente”.
- Falha de escrita mantém a sessão completa pendente, publica “Não foi possível registrar a sessão” com som padrão e mostra o cartão inline em Configurações com quantidade, “Tentar novamente” e “Escolher outra pasta”; nenhuma pendência aparece no Histórico/exportação; novas sessões continuam permitidas sem popup.
- Testes unitários do `SessionStore` com diretório temporário, relógio/ID injetados e gravador fake (escrita atômica, checkpoint, encerramento, descarte, recuperação, ordem, bloqueio por pendência anterior, quarentena, remoção após sucesso, concorrência e falhas injetadas); testes de retentativas/notificação de falha; testes Compose do cartão inline e ações; testes instrumentados de recuperação após encerramento/recriação de processo, encerramento normal, retentativa manual, notificação de falha e nova sessão com pendências; verificação de exclusão de pendências do Histórico/exportação; regressão das etapas anteriores.
- Verificação visual do cartão inline e das seções de Configurações em claro/escuro, 360–430 dp; gates rápido e completo verdes.

## Método

Apresente um plano curto e aguarde meu OK. Escreva testes, implemente em commits pequenos, rode os quality gates e a verificação visual quando houver interface. Siga `.agents/instrucoes/execucao-e-verificacao.md`.

## Regras

- Não crie popups nem bloqueie o início de novas sessões por pendências; o CSV é append-only e nunca reordenado.
- Nunca registre URI, nome de arquivo, `customName` ou linhas reais do CSV em logs, relatórios, testes ou capturas; use dados 100% sintéticos.
- O texto de `docs/02-interfaces.md` é o contrato e as imagens são referência visual; em divergência, pergunte antes de decidir.
- Não altere `.agents/` nem os gates; sem permissões amplas, internet, telemetria ou acessibilidade.
- Gates, proibições, política de Git e relatório seguem as instruções compartilhadas referenciadas pelo `AGENTS.md`.

## Git e entrega

- **Branch:** `etapa-07` conforme o fluxo.
- Siga `.agents/instrucoes/git-e-entrega.md` e o `AGENTS.md` para branch, PR (para `ciclo-01` quando o fluxo de PR estiver ativo), checks obrigatórios, integração, tags e issues; se eu indicar uma issue, leia-a e referencie-a em commits/PR/relatório (`Closes #N` ou `Refs #N`).

## Entrega

- Atualize `PROGRESS.md` e `docs/historico.md`.
- Entregue o relatório curto definido em `.agents/instrucoes/agentes-e-relatorios.md` (o que foi feito, status dos gates, verificação visual feita ou não feita e o motivo, decisões que pedem minha aprovação, hash do commit, pendências; sem listar arquivos).
