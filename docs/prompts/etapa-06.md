# Etapa 06 — Sessão ativa, notificações e execução com/sem arquivo (Marco 01)

Esta é a Etapa 06 do Ciclo 01. Execute somente esta etapa, em sessão nova. Leia, nesta ordem: `AGENTS.md`, `PROGRESS.md`, as instruções compartilhadas referenciadas no `AGENTS.md`, a seção "Etapa 06 — Sessão ativa, notificações e execução com/sem arquivo (Marco 01)" de `docs/06-plano-de-etapas.md`, as seções "Modelo de passatempo, nome exibido e CSV", "2. Início", "7. Configurações", "8. Diálogos e estados sem imagem", "9. Notificações e telas do sistema (não desenhadas)" e "Premissas de design" de `docs/02-interfaces.md`, os componentes 2, 3, 4 e 6, o modelo de dados e os fluxos 4–7 e 10 de `docs/03-arquitetura.md`, `docs/05-qualidade-e-testes.md`, `docs/adr/006-passatempos-configurados.md` e o roteiro `docs/testes/marco-01.md`. Consulte só se precisar: `docs/01-especificacao.md`, `docs/04-tecnologias.md` e `docs/ddd.md`.

Imagens de referência em `docs/design/telas/`: `08-inicio-lista-claro-360x800.png`, `08-inicio-lista-escuro-360x800.png`, `10-inicio-bloqueado-claro-360x800.png` e `10-inicio-bloqueado-escuro-360x800.png`. Notificações e diálogos usam o contrato textual.

## Capacidades necessárias e pré-checagem

- Emulador Android API 36 com KVM, fixture(s) instalados (`./scripts/android/instalar-fixture.sh`), scripts `adb` em `scripts/android/` (`appops-set.sh`, `pm-grant.sh`, `input.sh`, `screencap.sh`, `uiautomator-dump.sh`, `logcat.sh`) e `dumpsys notification`/`cmd package`.
- O roteiro humano do Marco 01 será validado por Erick em aparelho Samsung real com ReadEra e arquivos sintéticos EPUB/MOBI/PDF; o agente não substitui essa validação.
- Execute a pré-checagem de capacidades de `.agents/instrucoes/execucao-e-verificacao.md` antes de qualquer alteração.

## Objetivo

Conectar o toque no passatempo disponível ao fluxo real de sessão e abertura do app de destino: implementar `StartSessionForPastime`, o serviço em primeiro plano, notificações, monitoramento do `targetPackage` e registro no CSV atual com ou sem arquivo vinculado. A persistência durável de checkpoint, fila de pendências, recuperação, quarentena e cartão inline de erro de escrita fica para a Etapa 07.

## Requisitos cobertos

- RF-01 (execução), RF-02, RF-03, RF-04, RF-05, RF-06, RF-07, RF-08 (escrita), RF-13, RF-14 (snapshot), RF-18/RF-19 (execução e erros), RNF-02, RNF-04, RNF-06 e RNF-08.

## Escopo

- `StartSessionForPastime`: validar Acesso ao uso e disponibilidade; capturar snapshot de `targetPackage`, `appLabel`, `customName` e intervalo; registrar o início antes de abrir o app; iniciar o serviço em primeiro plano; abrir o app normalmente (sem arquivo) ou com `ACTION_VIEW` explícito (URI, MIME, `setPackage`, `FLAG_GRANT_READ_URI_PERMISSION`, sem seletor); cancelar a sessão sem CSV, pendência, histórico ou notificação final em falha de abertura e informar o usuário com o diálogo “Não foi possível abrir o passatempo” e ação “Editar”.
- Início executa o passatempo disponível no toque, sem confirmação; item indisponível abre “Passatempo indisponível” com motivo e “Editar” sem iniciar; sem Acesso ao uso nenhum item inicia; apenas uma sessão ativa por vez; dois passatempos do mesmo app usam o mesmo `targetPackage` monitorado, sem distinguir pelo `PastimeId`.
- Serviço em primeiro plano antes da abertura: notificação inicial “Sessão iniciada” com som padrão e vibração leve; notificação persistente “Sessão ativa · X min” com minutos arredondados para baixo (0 min no primeiro minuto), atualizada ao menos a cada minuto e sem botões; avisos “Bloco de N min concluído” nos múltiplos do intervalo salvo no início; notificação final “Sessão registrada: X min” com som padrão para sessões com 60 s ou mais; notificações negadas não impedem a sessão nem o registro.
- Monitorar o pacote-alvo capturado em primeiro plano com `UsageStatsManager`/`UsageEvents` e `AppOpsManager`, e bloquear a tela pelo evento de tela desligada; encerrar ao voltar à tela inicial, abrir outro app ou bloquear a tela; aplicar a revogação de Acesso ao uso durante a sessão com o último instante válido; notificação final em até 5 s.
- Calcular a duração real no encerramento: sessões < 60 s são descartadas sem CSV e sem notificação final; sessões ≥ 60 s acrescentam uma linha ao CSV atual via repositório da Etapa 05 com `aplicativo` (`appLabel`), `atividade` (`customName` ou vazio), `inicio`/`fim` UTC com milissegundos e `duracao_segundos` inteira; sem URI, nome de arquivo ou `PastimeId` no CSV.
- Falha de gravação de CSV deve ser tratada na Etapa 07 (arquivo pendente, fila, notificação de falha e cartão inline); nesta etapa, não perca a sessão silenciosamente e não bloqueie novas sessões, deixando o fluxo preparado para a etapa seguinte.
- Verificação visual da Início nos estados aplicáveis e das notificações do sistema; medição de abertura do app de destino no emulador (RNF-04).

## Fora de escopo

- Implementação completa de checkpoint por minuto em arquivo JSON durável, recuperação de sessão ativa órfã, fila de pendências, quarentena e cartão inline de erro de escrita em Configurações (Etapa 07).
- Tela própria de sessão ativa, pausa/retomada, botões na notificação persistente, múltiplos arquivos por passatempo, leitura de conteúdo de qualquer app, internet, telemetria, acessibilidade ou permissões amplas.
- Alterar o schema do CSV; mudar textos/fluxos de permissões ou de gerenciamento das Etapas 02–05; remover ou enfraquecer testes/gates.

## Compatibilidade (evolução)

- Preserve as telas, preferências, migração, lista de passatempos, permissões de arquivos e pasta do CSV das Etapas 02–05; o CSV continua com o mesmo schema e agrupamento; o intervalo vigente é o da sessão iniciada após salvar.
- O app de destino é escolhido pelo usuário; a fixture existe só no emulador e o ReadEra é apenas validação manual, não padrão do produto. O APK de produção não inclui a fixture nem fixa nome de app no código.
- Mensagens, notificações, sons e vibração seguem `docs/02-interfaces.md`; o texto é contrato e as imagens são referência visual.

## Critérios de aceite e definição de pronto

- Toque em passatempo disponível inicia a sessão antes de abrir o app e abre o app em até 2 s; com arquivo usa `ACTION_VIEW` com URI/MIME/pacote/grant de leitura e sem seletor; sem arquivo usa a intent normal; item indisponível abre o diálogo de motivo sem sessão; falha em runtime não cria CSV/arquivo pendente/histórico/notificação final e informa o erro; apenas uma sessão ativa.
- Notificações inicial, persistente, de bloco e final seguem textos, sons, vibração, minutos arredondados para baixo, atualização mínima por minuto e ausência de botões; notificações negadas não impedem sessão/registro.
- Sair para a tela inicial, abrir outro app ou bloquear a tela encerra a sessão e calcula a duração real; < 60 s descarta sem CSV/final; ≥ 60 s gera uma linha válida no CSV com snapshot correto; notificação final em até 5 s; revogação de Acesso ao uso encerra com último instante válido.
- O pacote monitorado é o `targetPackage` capturado no início, inclusive com dois passatempos do mesmo app; o intervalo vigente é o salvo no início; CSV permanece com `aplicativo,atividade,inicio,fim,duracao_segundos`.
- Testes previstos na seção "Testes automatizados esperados" da etapa em `docs/06-plano-de-etapas.md` implementados e verdes; testes instrumentados com fixture para abertura normal, `ACTION_VIEW` conferindo URI/MIME/grant, app desativado/desinstalado, arquivo inválido/permissão revogada, sessão única, tela desligada e encerramento; Compose da Início/diálogo/erro; medição de RNF-04; regressão das etapas anteriores.
- Gate rápido e gate completo verdes; verificação visual aplicável em claro/escuro; roteiro `docs/testes/marco-01.md` conferido/atualizado para o build da etapa (sem remover ou enfraquecer verificações), registrando o commit a testar; validação humana aguardada antes da integração.

## Método

Apresente um plano curto e aguarde meu OK. Escreva testes, implemente em commits pequenos, rode os quality gates e a verificação visual quando houver interface. Siga `.agents/instrucoes/execucao-e-verificacao.md`.

## Regras

- O serviço em primeiro plano deve ser iniciado antes de abrir o app-alvo e usar apenas canais e sons padrão do sistema; sem Acesso ao uso nenhuma sessão inicia; não use serviço de acessibilidade, internet, telemetria nem leia conteúdo de outros apps.
- Nunca registre URI, nome de arquivo, `customName` ou linhas reais do CSV em logs, relatórios, testes ou capturas; use dados sintéticos.
- Não altere `docs/testes/marco-01.md` para remover ou enfraquecer verificações; em caso de divergência entre texto e imagem de design, pergunte antes de decidir.
- Gates, proibições, política de Git e relatório seguem as instruções compartilhadas referenciadas pelo `AGENTS.md`.

## Git e entrega

- **Branch:** `etapa-06` conforme o fluxo.
- Siga `.agents/instrucoes/git-e-entrega.md` e o `AGENTS.md` para branch, PR (para `ciclo-01` quando o fluxo de PR estiver ativo), checks obrigatórios, integração, tags e issues; se eu indicar uma issue, leia-a e referencie-a em commits/PR/relatório (`Closes #N` ou `Refs #N`).
- **É marco (Marco 01):** confira e atualize `docs/testes/marco-01.md` (sem remover verificações, registrando o commit a testar), informe no relatório o que mudou e pare para minha validação; o PR pode ficar verde, mas a integração aguarda meu “aprovado”.

## Entrega

- Atualize `PROGRESS.md` e `docs/historico.md`.
- Entregue o relatório curto definido em `.agents/instrucoes/agentes-e-relatorios.md` (o que foi feito, status dos gates, verificação visual feita ou não feita e o motivo, decisões que pedem minha aprovação, hash do commit, pendências; sem listar arquivos).
