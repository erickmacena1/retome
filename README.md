# Retome

Aplicativo Android pessoal que substitui o hábito inconsciente de abrir redes sociais por passatempos conscientes pré-selecionados (ReadEra no MVP): inicia a sessão em até dois toques, acompanha o tempo em blocos configuráveis, encerra ao sair do app-alvo, registra as sessões em `sessoes.csv` e mostra o histórico do período corrente.

## Stack

- Kotlin 2.2.10 + Jetpack Compose + Material 3 + Navigation Compose, Activity única, pacote `com.erickmacena.retome`.
- `minSdk`, `compileSdk` e `targetSdk` 36 (Android 16); Gradle 9.1.0 via wrapper; Android Gradle Plugin 9.0.1; JDK 17.
- Compose BOM 2026.06.01 (Compose UI 1.11.4, Material 3 1.4.0), Core KTX 1.18.0 e Activity Compose 1.13.1 — versões compatíveis com `compileSdk 36`; as versões mais novas exigem `compileSdk 37` e AGP 9.1+.
- Gradle Kotlin DSL com version catalog (`gradle/libs.versions.toml`) e dependency locking (`app/gradle.lockfile`, `fixture-alvo/gradle.lockfile`, `settings-gradle.lockfile`).
- DataStore Preferences, Coroutines/Flow, kotlinx.serialization e CSV local serão adicionados nas etapas correspondentes (ver `docs/06-plano-de-etapas.md`).

Documentos de planejamento, arquitetura, design, qualidade e plano de etapas ficam em `docs/`; o estado atual fica em `PROGRESS.md` e as regras para agentes em `AGENTS.md`.

## Estrutura

- `app/`: aplicativo de produção.
- `fixture-alvo/`: app-alvo mínimo para testes de ponta a ponta no emulador (pacote `com.erickmacena.retome.fixture`); o pacote-alvo do app pode ser sobrescrito por `-Pretome.targetPackage=...`.
- `scripts/gate-rapido.sh` e `scripts/gate-completo.sh`: gates oficiais.
- `scripts/android/`: automação `adb` (screenshot, `uiautomator dump`, input, logcat, tamanho/densidade, permissões e fixture) e ciclo do emulador.
- `scripts/design/`: utilitários Node.js sem dependências npm para adaptar HTMLs exportados do Stitch (Caco JPEG → PNG transparente e tema escuro) e renderizar os PNGs finais; requisitos e uso em `scripts/design/README.md`.
- `skills-externas/` e `.pi/settings.json`: skills externas fixadas; em `.agents/` fica somente o toolkit.
- `.githooks/pre-commit`, `.github/workflows/ci.yml` e `.github/CODEOWNERS`: pre-commit, CI e proteção dos arquivos de gate.

## Ambiente local (WSL2 Ubuntu)

Versões instaladas e fixadas nesta máquina:

- JDK 17 Temurin `17.0.21.1+2` em `~/.local/share/jdks/temurin-17.0.21.1+2`, com binários ligados em `~/.local/bin`.
- Android SDK em `~/Android/Sdk`: Command-line Tools `17093898`, `platform-tools` `37.0.3`, `platforms;android-36` (r02), `build-tools;36.0.0`, `emulator` `37.3.10` e `system-images;android-36;google_apis;x86_64` (r07).
- AVD `retome_api36` criado com perfil `medium_phone`.
- Ferramentas de agente: `gitleaks` 8.30.1, `osv-scanner` 2.8.1, ktlint-gradle 15.0.1, detekt 2.0.0-alpha.8 e `gh` autenticado como `erickmacena1`.

O `local.properties` aponta `sdk.dir=/home/erick/Android/Sdk` e não é versionado. Em outra máquina, instale JDK 17, copie/defina `ANDROID_HOME` e crie o AVD com o mesmo nome; os comandos abaixo usam os valores padrão `$HOME/Android/Sdk` e `$HOME/.local/bin`.

### Requisitos do emulador no WSL2

- O emulador precisa de KVM e de bibliotecas de áudio do sistema. Nesta máquina, as bibliotecas ausentes (`libpulse0`, `libsndfile1`, `libmpg123`, entre outras) foram extraídas em `~/.local/share/android-libs`, e `~/.local/bin/emulator` é um wrapper que inclui esse diretório em `LD_LIBRARY_PATH` antes de chamar o emulador do SDK.
- O usuário precisa pertencer ao grupo `kvm`; sem isso o emulador não inicia com aceleração e `connectedDebugAndroidTest` fica bloqueado. Emulação por software (TCG) não conclui o boot do Android 16 nesta máquina. Setup em WSL2:

```bash
sudo usermod -aG kvm "$USER"
# feche e reabra a sessão WSL (ou execute `wsl --shutdown` no Windows)
id -nG | tr ' ' '\n' | grep -x kvm      # deve imprimir: kvm
emulator -accel-check                    # deve indicar KVM acessível
./scripts/android/emulator-iniciar.sh
./scripts/gate-completo.sh
```
- O sistema de imagem usado é `android-36;google_apis;x86_64` e o AVD padrão é `retome_api36`.

## Comandos

```bash
# Instalar o hook local (uma vez por clone)
git config core.hooksPath .githooks

# Gate rápido (formatação, análise estática, lint, compilação e testes unitários)
./scripts/gate-rapido.sh

# Gate completo (gate rápido + build + testes instrumentados + gitleaks + OSV-Scanner)
./scripts/android/emulator-iniciar.sh
./scripts/gate-completo.sh
./scripts/android/emulator-parar.sh

# Comandos úteis
./gradlew ktlintCheck detekt lintDebug compileDebugKotlin testDebugUnitTest
./gradlew assembleDebug connectedDebugAndroidTest
./gradlew :fixture-alvo:assembleDebug
./scripts/android/instalar-fixture.sh
./scripts/android/screencap.sh capturas/inicio.png
./scripts/android/uiautomator-dump.sh
```

Scripts auxiliares em `scripts/android/`: `screencap.sh`, `uiautomator-dump.sh`, `input.sh`, `logcat.sh`, `wm-size.sh`, `wm-density.sh`, `pm-grant.sh`, `appops-set.sh`, `instalar-fixture.sh`, `emulator-iniciar.sh` e `emulator-parar.sh`.

Utilitários de design em `scripts/design/` (`adaptar-html-stitch.mjs` e `renderizar-html.mjs`) exigem Node.js 22+ e Chrome/Chromium, sem dependências npm; o uso e o fluxo para novas exportações do Stitch estão em `scripts/design/README.md`.

O ktlint formata apenas arquivos Kotlin; não há formatador de Markdown nos gates, e `.editorconfig` desativa `max_line_length` para `.md` para preservar a quebra de linha da prosa.

## Skills externas

As 5 skills externas aprovadas (4 de `android/skills` `v1.0.28` e `gradle-best-practices` de `gradle/gradle-skills` `1.1.0`) ficam em `skills-externas/` e são carregadas por `.pi/settings.json`; detalhes de origem, licença e atualização em `skills-externas/README.md`. Elas são auxiliares: prevalecem os workflows, instruções e gates do toolkit em `.agents/`.

## GitHub e proteção da `main`

O fluxo de PR está ativo desde 2026-12-24: `main` publicada e protegida pelo ruleset `main-protegida`, com PR obrigatório, checks obrigatórios `gate-rapido` e `gate-completo`, branches atualizadas antes do merge, force-push e remoção bloqueados, bypass apenas de administrador e revisão de Code Owners para CI/gates/build. O agente não faz push direto na `main`: cada etapa roda em `etapa-NN` e entra por PR.

No Ciclo 01, cada etapa roda em `etapa-NN` criada a partir de `ciclo-01` e abre PR contra `ciclo-01`; a integração do ciclo em `main` ocorre somente no fechamento. Antes da Fase 9, a branch `ciclo-01` deve ser publicada no remoto com autorização explícita e protegida por um ruleset equivalente ao da `main` (PR obrigatório, checks `gate-rapido` e `gate-completo`, branches atualizadas, force-push/remoção bloqueados, bypass de administrador e Code Owners para CI/gates/build). Até que isso seja aplicado, a pendência fica registrada no `PROGRESS.md`.

O agente usa um token fine-grained sem administração (conteúdo e pull requests com leitura/escrita; metadata, actions e checks com leitura), salvo fora do repositório em `~/.config/retome/gh-token` com permissão `600`. `.pi/settings.json` define `shellCommandPrefix` que exporta `GH_TOKEN` somente nos comandos executados pelo Pi neste projeto; nunca coloque o token em `.env`, no `settings.json` ou em `AGENTS.md`. O manual do `gh` recomenda `GH_TOKEN` para tokens fine-grained em vez de `gh auth login --with-token`. A credencial administrativa do dono permanece em `~/.config/gh/hosts.yml`; para operações administrativas no `gh`, o dono pode usar `env -u GH_TOKEN gh ...`.

## Privacidade

O app não usa internet, telemetria ou conta. Os metadados de sessão (`sessoes.csv`) e a configuração local dos passatempos (pacote, rótulo, nome personalizado, URI, nome e tipo do arquivo vinculado) ficam no aparelho; `sessoes.csv` não é versionado e fixtures, capturas e testes usam dados sintéticos. Não registre conteúdo de leitura, títulos de livros, URI/nome de arquivo ou dados reais em logs, relatórios, testes ou commits.
