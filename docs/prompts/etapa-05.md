# Etapa 05 — Checkpoint, recuperação e pendências

Esta é a Etapa 05. Execute somente esta etapa, em sessão nova. Leia, nesta ordem: `AGENTS.md`, `PROGRESS.md`, as instruções compartilhadas referenciadas no `AGENTS.md`, a seção "Etapa 05 — Checkpoint, recuperação e pendências" de `docs/06-plano-de-etapas.md`, as seções "4. Configurações" (estados de pendências e erro de escrita do CSV) e "5. Notificações e telas do sistema (não desenhadas)" de `docs/02-interfaces.md`, os componentes 2 a 6, o modelo de dados e os fluxos 4, 5 e 8 de `docs/03-arquitetura.md`, e `docs/05-qualidade-e-testes.md`. Consulte só se precisar: `docs/01-especificacao.md` e `docs/04-tecnologias.md`.

Imagem de referência em `docs/design/telas/`: `07-configuracoes-padrao-claro-360x800.png` e `07-configuracoes-padrao-escuro-360x800.png`; os estados de pendências, erro de escrita e conflito seguem o contrato textual.

## Capacidades necessárias e pré-checagem

- Emulador Android API 36 com KVM, scripts `adb` em `scripts/android/` para encerrar/recriar o processo do app, relógio injetável nos testes, armazenamento temporário e modelo com capacidade de ver imagens.
- Execute a pré-checagem de capacidades de `.agents/instrucoes/execucao-e-verificacao.md` antes de qualquer alteração.

## Objetivo

Implementar a persistência confiável das sessões com arquivos JSON individuais por sessão, checkpoint por minuto, recuperação de sessão ativa órfã, fila de pendências ordenada por `inicio`, quarentena de arquivos inválidos e retentativas sem bloquear novas sessões.

## Requisitos cobertos

- RF-15, RF-16, RNF-05 e complemento de RF-06/RF-07.

## Escopo

- Um arquivo JSON por sessão em `filesDir/session-store/<inicio>.json`, com escrita atômica, `schemaVersao`, `inicio` sanitizado no nome e autoritativo no conteúdo, `aplicativo`, `atividade`, `estado` (`ativa` ou `pendente`), `ultimoCheckpointEm`, `fim` e `duracao_segundos`; no máximo um `estado=ativa`.
- Checkpoint inicial e atualização a cada minuto completo na mesma rotina da notificação persistente; ao encerrar com 60 s ou mais, converter para `estado=pendente` e remover o arquivo somente após gravação confirmada no CSV; abaixo de 60 s, remover sem resíduo.
- Recuperar arquivo `estado=ativa` órfão ao abrir o app ou recuperar o serviço usando `ultimoCheckpointEm` como `fim`, com duração em múltiplos de 60 segundos, ou descartar se menor que 60 s.
- Filas e reconciliação centralizadas no `SessionStore`, com escrita serializada: processar pendências válidas em ordem crescente de `inicio` antes da sessão atual; se uma pendência válida antiga falhar, a sessão atual também permanece pendente; mover arquivo inválido/corrompido para `filesDir/session-store/quarentena/` e ignorá-lo sem afetar os demais.
- Retentativas ao abrir o app (e ao recuperar o serviço), ao iniciar nova sessão e ao tocar “Tentar novamente”; cartão inline em Configurações com a quantidade de sessões pendentes, “Tentar novamente” e “Escolher outra pasta”, sem popups e sem bloquear novas sessões; notificação “Não foi possível registrar a sessão” com som padrão; pendências não aparecem no Histórico nem na exportação antes de gravadas.
- Testes unitários do `SessionStore` com diretório temporário, relógio/ID injetados e gravador fake: escrita atômica, checkpoint, encerramento, descarte, recuperação, ordem por `inicio`, bloqueio por pendência anterior, quarentena, remoção após sucesso, concorrência e falhas injetadas; testes instrumentados de encerramento, recuperação e retentativa manual; testes Compose do cartão de pendências e ações.

## Fora de escopo

- Tela de Histórico com dados e exportação (Etapa 06); tela própria de sessão ativa; botões na notificação persistente; gerenciamento de múltiplos passatempos.
- Alterar a fonte de verdade para banco de dados ou arquivo único de lista; remover ou enfraquecer testes/gates; mudar textos ou fluxos de permissão da Etapa 02.

## Critérios de aceite e definição de pronto

- Cada sessão ativa tem seu próprio JSON atômico; checkpoint é atualizado a cada minuto completo; existe no máximo um `estado=ativa`.
- Sessão encerrada normalmente vira pendente e só é removida após CSV confirmado; sessão < 60 s é removida sem resíduo.
- Ao abrir o app/serviço após interrupção, sessão ativa órfã é recuperada até o último checkpoint, com duração múltipla de 60 s, ou descartada se menor que 60 s.
- Pendências válidas são gravadas em ordem crescente de `inicio`; falha em pendência anterior impede anexar a mais nova; arquivos inválidos vão para quarentena e não bloqueiam os demais.
- Falha de escrita mantém a sessão completa em arquivo pendente, publica a notificação de falha e mostra o cartão inline com contagem e ações; retentativas automáticas e manual ocorrem nos pontos definidos; nenhuma pendência aparece no Histórico ou na exportação antes de gravada.
- Testes previstos na seção "Testes automatizados esperados" de `docs/06-plano-de-etapas.md` implementados e verdes.
- Gate rápido e gate completo verdes; verificação visual do cartão de erro e dos estados de Configurações em claro/escuro registrada no relatório.

## Método

Apresente um plano curto e aguarde meu OK. Escreva testes, implemente em commits pequenos, rode os quality gates e a verificação visual quando houver interface. Siga `.agents/instrucoes/execucao-e-verificacao.md`.

## Regras

- Não crie popups nem bloqueie o início de novas sessões por causa de pendências.
- O CSV é append-only e nunca reordenado; não grave uma sessão mais nova antes de pendências válidas mais antigas.
- Logs e relatórios não devem conter nomes reais de atividade nem linhas reais do CSV; use dados sintéticos.
- Não altere `.agents/` nem os gates; skills externas são apoio opcional.

## Git e entrega

- **Branch:** `etapa-05` conforme o fluxo.
- Siga `.agents/instrucoes/git-e-entrega.md` e o `AGENTS.md` para branch, PR, checks obrigatórios, integração, tags e issues; se eu indicar uma issue, leia-a e referencie-a em commits/PR/relatório (`Closes #N` ou `Refs #N`).

## Entrega

- Atualize `PROGRESS.md` e `docs/historico.md`.
- Entregue o relatório curto definido em `.agents/instrucoes/agentes-e-relatorios.md` (o que foi feito, status dos gates, verificação visual feita ou não feita e o motivo, decisões que pedem minha aprovação, hash do commit, pendências; sem listar arquivos).
