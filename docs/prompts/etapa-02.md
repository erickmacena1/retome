# Etapa 02 — Boas-vindas, permissões, Início e Configurações

Esta é a Etapa 02. Execute somente esta etapa, em sessão nova. Leia, nesta ordem: `AGENTS.md`, `PROGRESS.md`, as instruções compartilhadas referenciadas no `AGENTS.md`, a seção "Etapa 02 — Boas-vindas, permissões, Início e Configurações" de `docs/06-plano-de-etapas.md`, as seções "Modelo de passatempo, nome exibido e CSV", "1. Boas-vindas e permissões", "2. Início", "4. Configurações" e "Premissas de design" de `docs/02-interfaces.md`, os componentes 1, 2, 5 e 6 de `docs/03-arquitetura.md`, e `docs/05-qualidade-e-testes.md`. Consulte só se precisar: `docs/01-especificacao.md` e `docs/04-tecnologias.md`.

Imagens de referência em `docs/design/telas/`: `01-boas-vindas-permissoes-claro-360x800.png`, `01-boas-vindas-permissoes-escuro-360x800.png`, `02-inicio-padrao-claro-360x800.png`, `02-inicio-padrao-escuro-360x800.png`, `03-inicio-bloqueado-claro-360x800.png`, `03-inicio-bloqueado-escuro-360x800.png`, `04-inicio-editar-nome-claro-360x800.png`, `04-inicio-editar-nome-escuro-360x800.png`, `07-configuracoes-padrao-claro-360x800.png` e `07-configuracoes-padrao-escuro-360x800.png`.

## Capacidades necessárias e pré-checagem

- Emulador Android API 36 com KVM, scripts `adb` em `scripts/android/` (`appops-set.sh`, `pm-grant.sh`, `screencap.sh`, `uiautomator-dump.sh`, `input.sh`, `logcat.sh`), JDK 17/SDK 36 e modelo com capacidade de ver imagens.
- Execute a pré-checagem de capacidades de `.agents/instrucoes/execucao-e-verificacao.md` antes de qualquer alteração.

## Objetivo

Implementar Boas-vindas, Início e Configurações com DataStore Preferences e integrações de permissão, incluindo leitura de status de Acesso ao uso e notificações, nome do app em tempo de execução, edição do nome da atividade e intervalo dos blocos.

## Requisitos cobertos

- RF-01 (layout, estados, lápis separado e navegação), RF-02 (nome do app em tempo de execução), RF-11 (intervalo, permissões e link de boas-vindas; pasta na Etapa 03), RF-12, RF-14, RNF-06 e RNF-07.

## Escopo

- Boas-vindas na primeira abertura e reaberta por “Entender as permissões” nas Configurações, com seta de voltar e ação “Concluir” quando aberta por lá; estados pendente/negada/concedida e variações combinadas conforme o contrato textual; “Continuar” desabilitado sem Acesso ao uso e notificações negadas sem bloquear.
- Leitura dos status de Acesso ao uso (`AppOpsManager`) e notificações, abertura das telas do sistema e atualização ao retomar o app; persistir o estado de boas-vindas no DataStore.
- Início nos estados bloqueado, padrão e aviso não dispensável de notificações negadas; lápis separado (48 dp) abrindo o diálogo de nome com limite de 40 caracteres após `trim`, vazio retornando ao nome do app e “Cancelar”/voltar sem alterar; o toque no cartão ativo não inicia sessão nesta etapa.
- Nome do app obtido via `PackageManager` em tempo de execução usando o pacote-alvo de `BuildConfig.TARGET_PACKAGE` (padrão `org.readera`, com override de fixture), sem fixar o nome no código.
- Configurações com a seção de intervalo dos blocos (inteiro 5–120, botões − e + em passos de 5, entrada direta, erro inline e salvamento ao sair do campo) e a seção de permissões com status, ações e “Entender as permissões”.
- A seção “Pasta do CSV” fica para a Etapa 03; nesta etapa, não implementar CSV, sessão, notificações reais nem Histórico com dados.

## Fora de escopo

- Serviço de sessão, abertura do app-alvo, notificações de sessão, CSV/SAF, pasta configurável, histórico com dados, exportação e pendências.
- Escolha de múltiplos apps ou edição do nome do app associado.

## Critérios de aceite e definição de pronto

- Primeira abertura mostra Boas-vindas; “Continuar” fica desabilitado sem Acesso ao uso e habilitado quando concedido; notificações negadas não bloqueiam; textos e chips correspondem a `docs/02-interfaces.md`.
- “Entender as permissões” reabre Boas-vindas a partir de Configurações com seta de voltar e ação “Concluir”.
- Início lê o nome real do app, exibe o cartão bloqueado sem Acesso ao uso, o aviso de notificações quando necessário e o diálogo de nome conforme o contrato; o cartão ativo não inicia sessão ainda.
- Intervalo aceita inteiros de 5 a 120; −/+ variam de 5 em 5; valor inválido mostra erro inline e não é salvo; valor válido é aplicado ao sair do campo.
- Configurações mostra status e ações de permissões e o acesso à tela de boas-vindas.
- Testes unitários de validação, nome, permissões e DataStore com fakes/relógio controlado; testes Compose dos estados e do diálogo; testes instrumentados de leitura via `PackageManager`, atualização ao retomar e abertura das telas do sistema.
- Gate rápido e gate completo verdes; verificação visual em claro/escuro dos estados de Boas-vindas, Início, diálogo e Configurações.

## Método

Apresente um plano curto e aguarde meu OK. Escreva testes, implemente em commits pequenos, rode os quality gates e a verificação visual quando houver interface. Siga `.agents/instrucoes/execucao-e-verificacao.md`.

## Regras

- Não salve nem registre dados de sessão nesta etapa e não abra o ReadEra ao tocar no cartão.
- Não use nomes de apps fixos no código; o pacote-alvo vem de `BuildConfig.TARGET_PACKAGE`.
- Não adicione permissões além de Acesso ao uso e `POST_NOTIFICATIONS`; não use serviço de acessibilidade.
- Não altere `.agents/` nem os gates; skills externas são apoio opcional.

## Git e entrega

- **Branch:** `etapa-02` conforme o fluxo.
- Siga `.agents/instrucoes/git-e-entrega.md` e o `AGENTS.md` para branch, PR, checks obrigatórios, integração, tags e issues; se eu indicar uma issue, leia-a e referencie-a em commits/PR/relatório (`Closes #N` ou `Refs #N`).

## Entrega

- Atualize `PROGRESS.md` e `docs/historico.md`.
- Entregue o relatório curto definido em `.agents/instrucoes/agentes-e-relatorios.md` (o que foi feito, status dos gates, verificação visual feita ou não feita e o motivo, decisões que pedem minha aprovação, hash do commit, pendências; sem listar arquivos).
