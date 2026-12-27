# Etapa 02 — Fundação, primeiro acesso e Configurações

Esta é a Etapa 02 do Ciclo 01. Execute somente esta etapa, em sessão nova. Leia, nesta ordem: `AGENTS.md`, `PROGRESS.md`, as instruções compartilhadas referenciadas no `AGENTS.md`, a seção "Etapa 02 — Fundação, primeiro acesso e Configurações" de `docs/06-plano-de-etapas.md`, as seções "Modelo de passatempo, nome exibido e CSV", "1. Boas-vindas e permissões", "7. Configurações", "Premissas de design", "Componentes recorrentes" e "Acessibilidade e contraste" de `docs/02-interfaces.md`, os componentes 1, 2, 5 e 6 de `docs/03-arquitetura.md`, a tabela "Dependências do ciclo 01" de `docs/04-tecnologias.md` e `docs/05-qualidade-e-testes.md`. Consulte só se precisar: `docs/01-especificacao.md`, `docs/adr/006-passatempos-configurados.md` e `docs/ddd.md`.

Imagens de referência em `docs/design/telas/`: `01-boas-vindas-permissoes-claro-360x800.png`, `01-boas-vindas-permissoes-escuro-360x800.png`, `07-configuracoes-padrao-claro-360x800.png` e `07-configuracoes-padrao-escuro-360x800.png`. Estados sem imagem seguem o contrato textual.

## Capacidades necessárias e pré-checagem

- Emulador Android API 36 com KVM, scripts `adb` em `scripts/android/` (`appops-set.sh`, `pm-grant.sh`, `screencap.sh`, `uiautomator-dump.sh`, `input.sh`, `logcat.sh`), JDK 17/SDK 36 e modelo com capacidade de ver imagens.
- Execute a pré-checagem de capacidades de `.agents/instrucoes/execucao-e-verificacao.md` antes de qualquer alteração.

## Objetivo

Desbloquear a linha de base do Ciclo 01 e entregar o primeiro acesso e as configurações essenciais: corrigir a dependência de navegação e os lockfiles, declarar as consultas restritas de pacotes no manifesto, criar a navegação inicial entre Boas-vindas, Início (estrutura), Configurações e rotas reservadas, persistir as preferências existentes no DataStore Preferences, integrar o status das permissões e implementar Boas-vindas e Configurações com intervalo e permissões.

## Requisitos cobertos

- RF-01 (estrutura/navegação inicial), RF-11 (intervalo, permissões e link de Boas-vindas; pasta do CSV na Etapa 05), RF-12, RNF-01, RNF-03, RNF-06, RNF-07 e RNF-08.

## Escopo

- Trocar `navigation-compose` para `2.9.8` no version catalog, ajustar o build e regenerar os lockfiles com `--write-locks`, mantendo `compileSdk 36` e AGP `9.0.1`; manter as demais dependências do ciclo fixadas conforme `docs/04-tecnologias.md`.
- Declarar em `AndroidManifest.xml` `<queries>` restrito a `MAIN`/`LAUNCHER` e `VIEW` de `content`, sem `QUERY_ALL_PACKAGES`, internet ou acessibilidade; preservar o título “Retome”.
- Criar a navegação e as rotas iniciais de Boas-vindas, Início (estrutura), Configurações e destinos reservados do ciclo; manter o tema, tokens, tipografia, ícones e ícone adaptativo existentes.
- Implementar preferências no DataStore Preferences para intervalo, boas-vindas e URI da pasta do CSV preservando as chaves da v1; o intervalo aceita inteiro de 5 a 120, botões − e + em passos de 5, entrada direta, validação inline, aplicação ao sair do campo e sem botão “Salvar”.
- Ler status de Acesso ao uso (`AppOpsManager`) e notificações, abrir as telas do sistema, atualizar ao retomar o app e persistir o estado de boas-vindas.
- Implementar Boas-vindas na primeira abertura e reaberta por “Entender as permissões” de Configurações (e da Início quando a rota existir), com seta de voltar e ação “Concluir” quando reaberta; estados pendente/negada/concedida e combinação de notificações negadas não bloqueante conforme o contrato; “Continuar”/“Começar” desabilitado sem Acesso ao uso.
- Implementar Configurações com as seções de intervalo e permissões, o acesso “Entender as permissões” e os estados textuais de permissões; a seção de pasta do CSV e o cartão de erro de escrita entram nas Etapas 05/07.
- Manter a Início como estrutura mínima: sem lista de passatempos funcional, sem estados visuais completos e sem iniciar sessão; o Histórico permanece rota estrutural.
- Manter a suíte existente passando (`AppSmokeTest`, `IconeAppTest`, `ThemeConfigTest`, `TokensTest`, `MainActivitySmokeTest`) e acrescentar os testes da etapa.

## Fora de escopo

- Lista de passatempos, telas de Início/Passatempos/formulário/escolher app, gerenciamento, arquivo vinculado, migração de passatempos e catálogo de apps (Etapas 03/04).
- CSV, pasta configurável, Histórico com dados e exportação (Etapa 05); sessão ativa, serviço em primeiro plano, notificações reais, abertura de apps e registro de sessões (Etapa 06); checkpoint, recuperação e pendências (Etapa 07).
- Elevar `compileSdk`/AGP, adicionar Room, bibliotecas de imagens, Hilt/Dagger, internet, permissões amplas ou serviço de acessibilidade; fixar nome de app no código.

## Compatibilidade (evolução)

- O código atual é a fundação visual da Etapa 01; preserve os recursos de tema, tokens, tipografia, ícones, ícone adaptativo, suíte existente e o app de fixture.
- Preserve as chaves de preferências da v1 (`intervalo`, `pasta do CSV`/URI e `boas-vindas`) para que a migração da Etapa 03 e a compatibilidade da Etapa 05 funcionem; não crie ainda a chave de lista de passatempos.

## Critérios de aceite e definição de pronto

- Gates rápido e completo verdes com `navigation-compose 2.9.8` e lockfiles regenerados; app instala, abre no emulador API 36 e mantém o título “Retome”.
- Manifesto contém apenas as consultas restritas necessárias; lint e revisão confirmam ausência de internet, acessibilidade e permissões amplas.
- Primeira abertura mostra Boas-vindas conforme `01` e o contrato textual; “Continuar”/“Começar” fica desabilitado sem Acesso ao uso e habilitado quando concedido; notificações negadas não bloqueiam; estados negado/concedido e combinação combinada seguem o texto.
- “Entender as permissões” reabre Boas-vindas com seta de voltar e “Concluir” retornando à origem; status de permissões são relidos ao retomar e as ações abrem as telas do sistema.
- Intervalo valida 5–120 com passos de 5, entrada direta, erro inline sem salvar e persistência ao sair do campo; Configurações exibe intervalo, permissões e o acesso às boas-vindas.
- Testes unitários de validação/normalização do intervalo, estado de permissões e round-trip/preservação das preferências no DataStore com fakes e relógio controlado; testes Compose de Boas-vindas, Configurações, reabertura, validação inline e semântica de acessibilidade; testes instrumentados de abertura das telas do sistema e atualização ao retomar.
- Verificação visual de Boas-vindas (`01`) e das seções de Configurações (`07`) em claro/escuro e 360–430 dp, mais estados sem imagem conforme o contrato textual; pendências registradas no relatório se o emulador não estiver disponível.

## Método

Apresente um plano curto e aguarde meu OK. Escreva testes, implemente em commits pequenos, rode os quality gates e a verificação visual quando houver interface. Siga `.agents/instrucoes/execucao-e-verificacao.md`.

## Regras

- Não implemente funcionalidades das etapas seguintes nem copie dados de passatempos, CSV ou sessão nesta etapa.
- Não fixe nomes de apps no código; não use ReadEra como padrão de produto; não adicione permissões além de Acesso ao uso e `POST_NOTIFICATIONS`.
- O texto de `docs/02-interfaces.md` é o contrato e as imagens são referência visual; em divergência, pergunte antes de decidir.
- Gates, proibições, privacidade, política de Git e relatório seguem as instruções compartilhadas referenciadas pelo `AGENTS.md`.

## Git e entrega

- **Branch:** `etapa-02` conforme o fluxo.
- Siga `.agents/instrucoes/git-e-entrega.md` e o `AGENTS.md` para branch, PR (para `ciclo-01` quando o fluxo de PR estiver ativo), checks obrigatórios, integração, tags e issues; se eu indicar uma issue, leia-a e referencie-a em commits/PR/relatório (`Closes #N` ou `Refs #N`).

## Entrega

- Atualize `PROGRESS.md` e `docs/historico.md`.
- Entregue o relatório curto definido em `.agents/instrucoes/agentes-e-relatorios.md` (o que foi feito, status dos gates, verificação visual feita ou não feita e o motivo, decisões que pedem minha aprovação, hash do commit, pendências; sem listar arquivos).
