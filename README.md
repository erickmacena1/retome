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
- O usuário precisa pertencer ao grupo `kvm`; sem isso o emulador não inicia com aceleração e `connectedDebugAndroidTest` fica bloqueado. Emulação por software (TCG) foi tentada e não conclui o boot do Android 16 nesta máquina. Para destravar, rode em um terminal com senha de administrador e abra uma nova sessão WSL depois:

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

O ktlint formata apenas arquivos Kotlin; não há formatador de Markdown nos gates, e `.editorconfig` desativa `max_line_length` para `.md` para preservar a quebra de linha da prosa.

## Skills externas

As 5 skills externas aprovadas (4 de `android/skills` `v1.0.28` e `gradle-best-practices` de `gradle/gradle-skills` `1.1.0`) ficam em `skills-externas/` e são carregadas por `.pi/settings.json`; detalhes de origem, licença e atualização em `skills-externas/README.md`. Elas são auxiliares: prevalecem os workflows, instruções e gates do toolkit em `.agents/`.

## GitHub e proteção da `main` (ação manual do dono)

O fluxo de PR e os checks obrigatórios só ficam ativos depois que a `main` estiver publicada e o ruleset for aplicado; o agente não faz push direto na branch protegida nem presume a configuração aplicada. Passos:

1. Depois de aprovada a Fase 7, publique a `main`: `git push -u origin main`.
2. No GitHub, abra **Settings → Rules → Rulesets → New ruleset → New branch ruleset**;
3. Nomeie como `main-protegida`, aponte para `refs/heads/main`, ative o enforcement e deixe o bypass somente para **Repository admin**.
4. Marque **Restrict deletions** e **Block force pushes**.
5. Em **Require a pull request before merging**, deixe aprovações obrigatórias em `0` (para permitir auto-merge das etapas não-marco) e marque **Require review from Code Owners** apenas para os arquivos protegidos pelo `CODEOWNERS` (CI, gates e build); em PRs de aplicação que não tocam esses arquivos, não há aprovação humana obrigatória.
6. Em **Require status checks to pass**, adicione os checks `gate-rapido` e `gate-completo` do workflow `CI`; marque também **Require branches to be up to date before merging**.
7. Crie e use para o agente um token fine-grained sem permissão de administração (conteúdo e pull requests com leitura/escrita; metadata com leitura; actions/checks com leitura para acompanhar o CI), para que o bypass de administrador não seja usado pelo agente; a conta `erickmacena1` continua sendo a única administradora. Salve o token fora do repositório (por exemplo, `~/.config/retome/gh-token` com permissão `600`) e exponha-o como `GH_TOKEN` somente nas sessões do Pi neste projeto: `.pi/settings.json` define `shellCommandPrefix` condicional que lê esse arquivo antes de cada comando do tool `bash` (o valor do token não fica versionado). O manual do `gh` recomenda `GH_TOKEN` para tokens fine-grained em vez de `gh auth login --with-token`; nunca coloque o token em `.env`, no `settings.json` ou em `AGENTS.md`.
8. Rode `gh api repos/erickmacena1/retome/rulesets` para conferir o ruleset e registre a confirmação no `PROGRESS.md` (enquanto não estiver aplicado, a pendência permanece aberta).

## Privacidade

O app não usa internet, telemetria ou conta. Os registros de atividade (`sessoes.csv`) não são versionados; fixtures, capturas e testes usam dados sintéticos. Não registre conteúdo de leitura, títulos de livros ou dados reais em logs, relatórios, testes ou commits.
