# Etapa 01 — Fundação visual, tema, ícone e navegação

> Nota: esta etapa já foi executada na fundação visual atual (base de código do Ciclo 01). O prompt é mantido como registro; as referências visuais vigentes são as de `docs/02-interfaces.md`.

Esta é a Etapa 01. Execute somente esta etapa, em sessão nova. Leia, nesta ordem: `AGENTS.md`, `PROGRESS.md`, as instruções compartilhadas referenciadas no `AGENTS.md`, a seção "Etapa 01 — Fundação visual, tema, ícone e navegação" de `docs/06-plano-de-etapas.md`, as seções "Estilo base e tokens visuais", "Componentes recorrentes", "Iconografia e personagem", "Acessibilidade e contraste", "Índice de imagens de telas" e "Índice de ícones e marca" de `docs/02-interfaces.md`, e `docs/04-tecnologias.md`. Consulte só se precisar: `docs/01-especificacao.md`, `docs/03-arquitetura.md` e `docs/05-qualidade-e-testes.md`.

## Capacidades necessárias e pré-checagem

- Emulador Android API 36 com KVM (`./scripts/android/emulator-iniciar.sh`), scripts `adb` em `scripts/android/`, JDK 17/SDK 36 instalados e modelo com capacidade de ver imagens.
- Execute a pré-checagem de capacidades de `.agents/instrucoes/execucao-e-verificacao.md` antes de qualquer alteração.

## Objetivo

Montar o esqueleto visual do app de produção: Activity única, tema claro/escuro seguindo o sistema, tokens “Papel e tinta”, tipografia Plus Jakarta Sans local, ícones funcionais em VectorDrawable, ícone adaptativo Android a partir de `docs/design/icones/` e Navigation Compose entre Boas-vindas, Início, Histórico e Configurações, ainda sem regras de negócio.

## Requisitos cobertos

- RNF-01 e RNF-07 (base de tokens, tipografia, alvos de toque e contraste).
- Integração do ícone aprovado.
- RF-01 apenas na estrutura de navegação.

## Escopo

- Configurar o tema Compose/Material 3 claro e escuro pelos tokens de `docs/02-interfaces.md`, com a fonte Plus Jakarta Sans empacotada localmente (licença OFL) e ícones funcionais em VectorDrawable XML derivados de Material Symbols Rounded.
- Montar o ícone adaptativo Android a partir de `marca-fundo-cor-108dp.svg`, `marca-frente-cor-108dp.svg` e `marca-icone-mono-108dp.svg`, respeitando a área segura de 66×66 dp em 108×108 dp, sem logo com o nome; usar `marca-icone-cor-108dp.svg` e `marca-icone-cor-512.png` como referência.
- Implementar os componentes recorrentes de `docs/02-interfaces.md` (botões, cartões, chips, campos, diálogo, top app bar e estados de foco/desabilitado) e as quatro rotas de estrutura mínima com Navigation Compose: Boas-vindas, Início, Histórico e Configurações.
- Usar as imagens de `docs/design/telas/` (`01` a `07`, claro e escuro) apenas como referência visual da base.
- Manter as dependências no catálogo e nos lockfiles; qualquer inclusão deve atualizar `gradle/libs.versions.toml` e ser seguida de `./gradlew ... --write-locks` nos módulos afetados.

## Fora de escopo

- Lógica de permissões, DataStore, abertura de telas do sistema, CSV/SAF, serviço de sessão, notificações, histórico com dados, exportação e persistência.
- Logo com o nome do app, mipmaps legados, fontes remotas, permissão de internet ou bibliotecas fora do escopo.

## Critérios de aceite e definição de pronto

- App compila, instala e abre no emulador API 36; o ícone aprovado aparece no launcher e as camadas adaptativas correspondem aos SVGs.
- Tema claro/escuro segue o sistema; cores, tipografia, raios, espaçamentos, componentes base e alvos de toque correspondem a `docs/02-interfaces.md`.
- As quatro rotas existem e navegam entre si com telas de estrutura mínima, sem acesso a dados nem regras de sessão.
- Testes unitários de tokens/formatadores e validação de configuração de tema; testes Compose de navegação, tema e componentes base; teste instrumentado de abertura da Activity no API 36.
- Gate rápido e gate completo verdes; verificação visual da base em claro/escuro e do launcher registrada no relatório.

## Método

Apresente um plano curto e aguarde meu OK. Escreva testes, implemente em commits pequenos, rode os quality gates e a verificação visual quando houver interface. Siga `.agents/instrucoes/execucao-e-verificacao.md`.

## Regras

- Não antecipe funcionalidades das etapas seguintes nem preencha as telas com conteúdo funcional.
- Não altere `.agents/` nem os gates; skills externas são apoio opcional e não substituem o toolkit.
- O ícone adaptativo deve usar os arquivos aprovados, sem marca com o nome e dentro da área segura.

## Git e entrega

- **Branch:** `etapa-01` conforme o fluxo.
- Siga `.agents/instrucoes/git-e-entrega.md` e o `AGENTS.md` para branch, PR, checks obrigatórios, integração, tags e issues; se eu indicar uma issue, leia-a e referencie-a em commits/PR/relatório (`Closes #N` ou `Refs #N`).

## Entrega

- Atualize `PROGRESS.md` e `docs/historico.md`.
- Entregue o relatório curto definido em `.agents/instrucoes/agentes-e-relatorios.md` (o que foi feito, status dos gates, verificação visual feita ou não feita e o motivo, decisões que pedem minha aprovação, hash do commit, pendências; sem listar arquivos).
