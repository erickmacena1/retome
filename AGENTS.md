# AGENTS.md

> Ponto de entrada do projeto. Regras compartilhadas ficam em `.agents/instrucoes/`; este arquivo contém o que é específico do projeto e aponta para os donos das regras, sem copiá-las.

## Stack e comandos

- **Stack:** Kotlin 2.2.10 + Jetpack Compose + Material 3 + Navigation Compose, Activity única; `minSdk/compileSdk/targetSdk = 36`; pacote `com.erickmacena.retome`; Gradle 9.1.0 (wrapper), AGP 9.0.1 e JDK 17. Versões fixas em `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties` e nos lockfiles `app/gradle.lockfile`, `fixture-alvo/gradle.lockfile` e `settings-gradle.lockfile`.
- **Instalar/verificar ambiente:** Android SDK em `~/Android/Sdk` (`local.properties` não versionado) e AVD `retome_api36`; ferramentas de linha de comando em `~/.local/bin`. Em WSL2, o emulador exige acesso a `/dev/kvm` e as bibliotecas locais de `~/.local/share/android-libs` (ver `README.md`).
- **Rodar no emulador:** `./scripts/android/emulator-iniciar.sh`; parar com `./scripts/android/emulator-parar.sh`. Fixture de app-alvo: `./scripts/android/instalar-fixture.sh`.
- **Testar:** `./gradlew testDebugUnitTest` (JVM) e `./gradlew connectedDebugAndroidTest` (emulador API 36); `connectedDebugAndroidTest` exige o emulador em execução.
- **Lint/formatação/tipos:** `./gradlew ktlintCheck detekt lintDebug compileDebugKotlin`; correção local de Kotlin com `ktlintFormat` (o formatador não altera Markdown).
- **Gate rápido (em cada commit):** `./scripts/gate-rapido.sh`.
- **Gate completo (antes de declarar a etapa pronta):** `./scripts/gate-completo.sh` (gate rápido + `assembleDebug` + `connectedDebugAndroidTest` + gitleaks + OSV-Scanner).
- **Ferramentas de verificação disponíveis:** emulador Android API 36 headless, scripts `adb` em `scripts/android/` (`screencap.sh`, `uiautomator-dump.sh`, `input.sh`, `logcat.sh`, `wm-size.sh`, `wm-density.sh`, `pm-grant.sh`, `appops-set.sh`), app-alvo de fixture e `gh` autenticado. O agente de execução deve usar modelo com capacidade de ver imagens.

## Convenções e definição de pronto

- Kotlin oficial com ktlint; código e nomes de domínio em português quando fizer sentido; textos de interface em pt-BR conforme `docs/02-interfaces.md`; horários UTC no CSV e convertidos para o fuso local na interface.
- Toda alteração de dependência atualiza o version catalog e regenera os lockfiles com `./gradlew ... --write-locks`; o OSV-Scanner lê os lockfiles.
- **Definição de pronto específica do projeto:** `docs/05-qualidade-e-testes.md` (gates, testes, dados sintéticos, verificação visual pelo agente e roteiros humanos de marco). A política geral está em `.agents/instrucoes/qualidade-testes-e-seguranca.md` e `.agents/instrucoes/execucao-e-verificacao.md`.

## Proibições específicas

- Não editar `.agents/` (cópia local do toolkit) nem misturar skills externas com `.agents/skills/`.
- Skills externas autorizadas ficam em `skills-externas/` e são carregadas por `.pi/settings.json`; atualizações só por substituição explícita da versão fixada, com revisão de licença e nomes (ver `skills-externas/README.md`). Em divergência, prevalecem workflows, instruções e gates do toolkit.
- Não instalar skills externas em diretórios globais/fora do repositório nem usar instaladores automáticos (`android skills add --all`, `npx skills add`, plugins globais).
- Não desativar, remover ou enfraquecer gates, testes, workflows de CI, pre-commit ou regras de lint para fazer uma etapa passar; não usar `--no-verify`.
- Não declarar etapa pronta com o gate completo pendente por falta do emulador; registrar a pendência e não integrar.

## Privacidade e dados sensíveis

- O Retome registra apenas metadados de sessão (`aplicativo`, `atividade`, `inicio`, `fim`, `duracao_segundos`) e a configuração local dos passatempos (pacote, rótulo do app, nome personalizado, URI, nome e tipo do arquivo vinculado); nunca ler, copiar, armazenar, registrar em log ou mostrar conteúdo de livros, páginas ou telas de outros apps.
- Fixtures, massas, capturas e relatórios usam dados 100% sintéticos; nunca usar nomes reais de passatempos, apps, livros, arquivos ou linhas reais de `sessoes.csv` em commits, logs, testes ou relatórios.
- `sessoes.csv` não é versionado; `local.properties`, `.env` e arquivos de build/segredos também não. O app não declara permissão de internet, não usa telemetria e não envia dados para fora do aparelho.

## Navegação

Regras compartilhadas (donos):
- Conduta e contexto: `.agents/instrucoes/conduta-e-contexto.md`
- Estado e memória: `.agents/instrucoes/estado-e-memoria.md`
- Git e entrega: `.agents/instrucoes/git-e-entrega.md`
- Qualidade, testes e segurança: `.agents/instrucoes/qualidade-testes-e-seguranca.md`
- Execução e verificação: `.agents/instrucoes/execucao-e-verificacao.md`
- Agentes, relatórios e formato do relatório de fim de etapa: `.agents/instrucoes/agentes-e-relatorios.md`
- Navegação, referências e ponteiros: `.agents/instrucoes/navegacao-e-referencias.md`

Documentos do projeto (donos do estado desejado e registros):
- Estado atual: `PROGRESS.md`
- Especificação: `docs/01-especificacao.md`
- Interfaces, contrato visual e design: `docs/02-interfaces.md`, `docs/design/`
- Arquitetura e decisões: `docs/03-arquitetura.md`, `docs/adr/README.md`
- Tecnologias e ferramentas: `docs/04-tecnologias.md`
- Qualidade, testes e segurança: `docs/05-qualidade-e-testes.md`
- Plano de etapas e roteiros humanos: `docs/06-plano-de-etapas.md`, `docs/testes/`
- Skills externas: `skills-externas/README.md`
- Histórico, ideias e prompts: `docs/historico.md`, `docs/ideias.md`, `docs/prompts/README.md`
- Ambiente e comandos: `README.md`
