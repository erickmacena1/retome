# Etapa 04 — Sessão ativa, notificações e registro em CSV (Marco 01)

Esta é a Etapa 04. Execute somente esta etapa, em sessão nova. Leia, nesta ordem: `AGENTS.md`, `PROGRESS.md`, as instruções compartilhadas referenciadas no `AGENTS.md`, a seção "Etapa 04 — Sessão ativa, notificações e registro em CSV (Marco 01)" de `docs/06-plano-de-etapas.md`, as seções "Modelo de passatempo, nome exibido e CSV", "2. Início", "5. Notificações e telas do sistema (não desenhadas)" e "Premissas de design" de `docs/02-interfaces.md`, os componentes 2, 3, 4 e 6, o modelo de dados e os fluxos 2 a 4 de `docs/03-arquitetura.md`, `docs/05-qualidade-e-testes.md` e o roteiro `docs/testes/marco-01.md`. Consulte só se precisar: `docs/01-especificacao.md` e `docs/04-tecnologias.md`.

Imagens de referência em `docs/design/telas/`: `02-inicio-padrao-claro-360x800.png`, `02-inicio-padrao-escuro-360x800.png`, `03-inicio-bloqueado-claro-360x800.png` e `03-inicio-bloqueado-escuro-360x800.png`.

## Capacidades necessárias e pré-checagem

- Emulador Android API 36 com KVM, app-alvo de fixture instalado (`./scripts/android/instalar-fixture.sh`), scripts `adb` em `scripts/android/` (`appops-set.sh`, `pm-grant.sh`, `input.sh`, `screencap.sh`, `logcat.sh`) e modelo com capacidade de ver imagens.
- O roteiro humano do Marco 01 será validado por Erick em aparelho Samsung real com ReadEra; o agente não substitui essa validação.
- Execute a pré-checagem de capacidades de `.agents/instrucoes/execucao-e-verificacao.md` antes de qualquer alteração.

## Objetivo

Conectar o cartão ativo ao fluxo principal de sessão: validar Acesso ao uso, iniciar o serviço em primeiro plano antes de abrir o app-alvo, monitorar o primeiro plano, notificar início/blocos/fim, encerrar ao sair ou bloquear a tela e registrar sessões com 60 segundos ou mais no CSV atual.

## Requisitos cobertos

- RF-01, RF-02, RF-03, RF-04, RF-05, RF-06, RF-07, RF-13, RNF-04, RNF-06 e escrita conforme RF-08.

## Escopo

- No toque do cartão ativo: validar Acesso ao uso (sem ele nenhuma sessão inicia), capturar pacote-alvo, nome do app, nome da atividade vigente e intervalo, registrar o início antes da abertura e iniciar o serviço em primeiro plano; abrir o app-alvo normalmente via `PackageManager`, sem forçar nova tarefa/instância, usando `BuildConfig.TARGET_PACKAGE` (fixture no emulador, ReadEra no aparelho real).
- Notificação inicial “Sessão iniciada” com som padrão e vibração leve; notificação persistente “Sessão ativa · X min” sem botões, com minutos arredondados para baixo (0 min no primeiro minuto) e atualizada ao menos a cada minuto; avisos “Bloco de N min concluído” nos múltiplos do intervalo; notificação final “Sessão registrada: X min” para sessões com 60 s ou mais; notificações negadas não impedem a sessão.
- Monitorar o pacote em primeiro plano com `UsageStatsManager`/`UsageEvents` e `AppOpsManager`, e bloquear a tela com evento de tela desligada; encerrar ao voltar à tela inicial, abrir outro app ou bloquear a tela; garantir sessão única.
- Calcular a duração real: sessões menores que 60 segundos são descartadas sem CSV e sem notificação final; sessões com 60 segundos ou mais acrescentam uma linha ao CSV atual via repositório da Etapa 03, com `aplicativo` (nome do app) e `atividade` (nome personalizado vigente ou vazio), respeitando escapes RFC 4180.
- Tratar app-alvo ausente ou falha ao abrir: cancelar sem registro e avisar o usuário.
- Testes unitários da máquina de estados, duração, arredondamento, blocos, descarte e captura de configuração/nome; testes instrumentados do serviço em primeiro plano no API 36 (notificações, atualização por minuto, bloco, tela desligada e encerramento por troca de app/tela inicial); testes de ponta a ponta com a fixture e CSV; testes Compose dos estados da Início; medição de abertura no emulador (RNF-04).

## Fora de escopo

- Checkpoint por minuto, recuperação após processo encerrado/desligamento, pendências de gravação, fila por `inicio`, quarentena e cartão de erro (Etapa 05).
- Tela de Histórico com dados, exportação (Etapa 06), múltiplos passatempos, botões na notificação persistente e leitura de conteúdo de qualquer app.

## Critérios de aceite e definição de pronto

- Toque no cartão ativo abre o app-alvo e registra o início antes da abertura, em até dois toques a partir da tela inicial do Android; sem Acesso ao uso nenhuma sessão inicia; só existe uma sessão por vez.
- Notificações inicial, persistente, de bloco e final seguem textos, sons, vibração, minutos arredondados para baixo, atualização mínima por minuto e ausência de botões; notificações negadas não impedem a sessão.
- Sair para a tela inicial, abrir outro app ou bloquear a tela encerra a sessão; duração < 60 s é descartada sem CSV e sem notificação final; duração ≥ 60 s gera uma linha válida no CSV e a notificação final.
- O intervalo configurado vale para sessões iniciadas depois de salvo; o nome da atividade registrado é o vigente no início; app ausente/falha de abertura não gera registro e informa o usuário.
- Testes previstos na seção "Testes automatizados esperados" de `docs/06-plano-de-etapas.md` implementados e verdes.
- Gate rápido e gate completo verdes; verificação visual da Início ativa e das notificações aplicável; roteiro `docs/testes/marco-01.md` conferido e atualizado para o build da etapa; validação humana aguardada antes da integração.

## Método

Apresente um plano curto e aguarde meu OK. Escreva testes, implemente em commits pequenos, rode os quality gates e a verificação visual quando houver interface. Siga `.agents/instrucoes/execucao-e-verificacao.md`.

## Regras

- A fixture existe só no emulador; o APK de produção não deve incluí-la nem fixar o nome do app no código.
- Não use serviço de acessibilidade, permissão de internet, telemetria nem leia conteúdo de outros apps; logs e relatórios não devem conter nomes reais de atividade nem linhas reais do CSV.
- O serviço em primeiro plano deve ser iniciado antes de abrir o app-alvo e usar apenas os canais e sons padrão do sistema.
- Se for marco, o PR pode ficar verde, mas a integração aguarda minha validação do roteiro; não altere `docs/testes/marco-01.md` para remover ou enfraquecer verificações.

## Git e entrega

- **Branch:** `etapa-04` conforme o fluxo.
- Siga `.agents/instrucoes/git-e-entrega.md` e o `AGENTS.md` para branch, PR, checks obrigatórios, integração, tags e issues; se eu indicar uma issue, leia-a e referencie-a em commits/PR/relatório (`Closes #N` ou `Refs #N`).
- Se for marco: confira e atualize `docs/testes/marco-01.md` (sem remover verificações, registrando o commit a testar), informe no relatório o que mudou e pare para minha validação; o PR pode ficar verde, mas a integração aguarda meu "aprovado".

## Entrega

- Atualize `PROGRESS.md` e `docs/historico.md`.
- Entregue o relatório curto definido em `.agents/instrucoes/agentes-e-relatorios.md` (o que foi feito, status dos gates, verificação visual feita ou não feita e o motivo, decisões que pedem minha aprovação, hash do commit, pendências; sem listar arquivos).
