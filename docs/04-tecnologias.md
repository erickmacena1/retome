# Tecnologias e ferramentas — Retome

Versão: 1.0 — 2026-12-22

Este documento separa as tecnologias da aplicação das ferramentas de desenvolvimento e verificação dos agentes. As decisões de tecnologia estão registradas nos ADRs em `docs/adr/` (índice em `docs/adr/README.md`); as ferramentas de agentes abaixo foram aprovadas na Fase 4 e serão instaladas e verificadas na Fase 7.

## Tecnologias da aplicação

| Área | Escolha | Alternativas avaliadas e motivo da rejeição | ADR |
|---|---|---|---|
| Linguagem e UI | Kotlin 2.x + Jetpack Compose + Material 3 + Navigation Compose, Activity única | Flutter e React Native/Expo: multiplataforma não é requisito e exigiriam pontes nativas para UsageStats, serviço em primeiro plano e SAF; Kotlin + XML Views: legado e mais verboso; Java: legado | 001 |
| Alvo Android | `minSdk = 36`, `compileSdk = 36`, `targetSdk = 36` (Android 16), pacote `com.erickmacena.retome` | minSdk menor (26/33): sem requisito, só aumenta compatibilidade e complexidade sem uso; outros alvos (iOS/web/desktop) estão fora de escopo | 001 |
| Concorrência e estado | Kotlin Coroutines + Flow, ViewModel e estado unidirecional em Compose | RxJava: mais pesado e legado para o caso; threads manuais: mais suscetíveis a erro | 001 |
| Persistência das sessões | CSV `sessoes.csv` em pasta SAF via `ContentResolver`/`DocumentFile` ou arquivo interno; UTF-8, vírgula, RFC 4180, ISO 8601 UTC com milissegundos, `inicio` como identificador natural | Room/SQLite + exportação CSV: duplicaria a fonte de verdade e exigiria sincronização; banco em nuvem: fora de escopo e sem internet | 002 |
| Preferências e estado interno | DataStore Preferences para configurações; um arquivo JSON interno atômico por sessão com kotlinx.serialization, identificado por `inicio`, para o checkpoint ativo e as pendências (um objeto por arquivo; sem lista única) | SharedPreferences para tudo: menos reativo e pior para estado concorrente; Room/SQLite: peso desnecessário; CSV para checkpoints/pendências: misturaria dados temporários com o arquivo final; arquivo JSON único com lista: um erro comprometeria todos os registros | 002 |
| Sessão e monitoramento | Serviço em primeiro plano com corrotinas; `UsageStatsManager`/`UsageEvents` + `AppOpsManager`; evento de tela desligada; `NotificationManager` com canais; checkpoint a cada minuto | `AccessibilityService`: permissão mais invasiva e proibida pela RNF-06; WorkManager/AlarmManager sem serviço em primeiro plano: não garante notificação persistente nem monitoramento contínuo sob Doze; app em segundo plano comum: encerrado pelo sistema | 003 |
| Abertura e identificação do app-alvo | `PackageManager` para obter o nome e a intent de lançamento normal do pacote configurado (`org.readera` no MVP), sem fixar o nome do app no código | Nome fixo no código: contraria RF-02; forçar nova tarefa: descartado na Fase 1 | 001/003 |
| Compartilhamento e exportação | `FileProvider` + `Intent.ACTION_SEND` com permissão temporária de leitura | Compartilhar URI SAF direto: menos portável entre provedores; permissões amplas de armazenamento: desnecessárias | 002 |
| Recursos visuais | Tokens, componentes e textos de `docs/02-interfaces.md`; fonte Plus Jakarta Sans empacotada localmente (licença OFL); ícones funcionais em VectorDrawable XML próprios derivados de Material Symbols Rounded | Google Fonts remoto: exigiria internet e permissão de rede; biblioteca completa de ícones: peso desnecessário para poucos ícones | 001 |
| Qualidade e testes | JUnit 4, kotlinx-coroutines-test, Compose UI Test/AndroidX Test no emulador; Android Lint, ktlint e detekt; Gradle Kotlin DSL com version catalog e dependency locking | JUnit 5 em testes instrumentados Android: o runner padrão do Android/Compose usa JUnit 4 e a mistura não traz benefício; Robolectric como substituto: não cobre UsageStats, SAF, notificações e telas do sistema; Spotless: configuração extra sem ganho sobre o plugin ktlint | 004 |

### Observações de plataforma e segurança da aplicação

- O app não declara permissão de internet; toda persistência e processamento são locais.
- Permissões mínimas: Acesso ao uso (especial, concedida nas configurações do Android), notificações (`POST_NOTIFICATIONS`) e acesso a pasta via SAF com permissão persistente do usuário; sem serviço de acessibilidade.
- Dependências externas reduzidas: AndroidX/Compose, Coroutines, DataStore, kotlinx.serialization e testes; sem Hilt/Dagger, Room, Retrofit/OkHttp ou bibliotecas de rede.
- Dados de atividade (`sessoes.csv`) não são versionados; fixtures de teste são sintéticas.

## Ferramentas de desenvolvimento e verificação dos agentes

**Estado:** aprovadas na Fase 4; instalação e verificação na Fase 7. Todas usam fonte confiável, versão fixada (Gradle wrapper, catálogo de versões, instalação explícita do SDK e versões de ferramentas de linha de comando) e nenhuma configuração contém segredos.

| ID | Capacidade | Ferramenta aprovada | Alternativas e trade-offs | Justificativa e formato de uso |
|---|---|---|---|---|
| F-01 | Compilar e rodar o build Android | JDK 17 (Eclipse Temurin/Adoptium), versão fixada; Gradle via wrapper do projeto | JDK 21: compatível, mas o JDK 17 é o mínimo/padrão do AGP 9.0; JDK do sistema sem fixação: risco de divergência | O Gradle/AGP exige JDK; o wrapper fixa a versão do Gradle e o JDK 17 fixo evita variação entre sessões de agentes. Instalar na Fase 7 |
| F-02 | SDK Android e ADB | Android SDK Command-line Tools (versão fixada), `platforms;android-36`, `build-tools;36.0.0` e `platform-tools` (`adb`) | Baixar Android Studio completo: pesado e desnecessário para CLI; SDK do sistema sem fixação: risco de versão divergente | Compilar, instalar o APK, acessar logcat e automatizar o emulador/dispositivo. Fonte: developer.android.com; instalar na Fase 7 |
| F-03 | Executar o app em Android para verificação visual e de sistema | Android Emulator com imagem API 36 (Android 16, Google APIs, x86_64) em modo headless, controlado por `adb` | Dispositivo físico conectado: necessário para a validação humana final, mas não confiável para todas as sessões de agente; Robolectric: não testa integrações reais | Permite abrir o app, trocar de app, desligar a tela, conceder permissões via `adb` e capturar telas. Requer virtualização/CPU disponível; instalar na Fase 7. O teste final em aparelho Samsung real continua sendo humano e obrigatório nos marcos |
| F-04 | Automação de UI, captura de tela, console e tamanhos de tela | Scripts `adb` versionados no repositório (`scripts/android/`): `screencap`, `uiautomator dump`, `input`, `logcat`, `wm size/density`, `pm grant`, `appops set`; app-alvo de fixture instalado só no emulador para testes de ponta a ponta | MCP de automação Android (ex.: mobile-mcp): dependência e superfície de segurança extras sem necessidade para comandos simples; Appium: servidor pesado para um único app; Chrome DevTools MCP: não controla app Android nativo | Cobre console, captura de tela para comparação com `docs/design/telas/`, toque/rolagem, troca de tamanho (360–430 dp), permissões e ciclo de vida. O agente de execução deve usar modelo com capacidade de ver imagens |
| F-05 | Lint, formatação e análise estática | Plugins Gradle: Android Lint, ktlint e detekt, versões fixadas no catálogo | Spotless (formatação): configuração extra sem ganho; Checkstyle: foco em Java; rodar lint só no CI: feedback tardio | Gates rápidos e completos executados pelo agente via `./gradlew`; versões fixadas e sem segredos |
| F-06 | Varredura de segredos | gitleaks (já instalado na máquina, versão 8.30.1; fixar a mesma versão em script/CI) | TruffleHog: também viável, porém gitleaks já está disponível e é simples de rodar em pre-commit e CI | Evita commit de tokens/segredos; configuração no repositório sem credenciais; executar em gate rápido e CI |
| F-07 | Varredura de vulnerabilidades em dependências | OSV-Scanner (versão fixada) sobre `gradle.lockfile` gerado pelo Gradle dependency locking | OWASP Dependency-Check: mais pesado, depende de base NVD/API e é mais lento; Dependabot: só no GitHub, não dá gate local ao agente | Lê o lockfile real do Gradle, é leve e roda localmente e no CI; o build precisa manter os lockfiles atualizados |
| F-08 | Fluxo GitHub, PRs e checks | GitHub CLI `gh` (já autenticado como `erickmacena1`, escopos `repo` e `workflow`) | Tokens manuais em arquivos: risco de segredo; curl/API: mais verboso | Apoia abertura/acompanhamento de PRs e configuração do fluxo de PR na Fase 7; nenhuma credencial é gravada no repositório |

### Requisitos de ambiente e instalação

- O ambiente atual não possui JDK, Android SDK nem emulador; possui `gh` autenticado e `gitleaks` 8.30.1. A Fase 7 instalará as ferramentas aprovadas com versões fixadas ou entregará os comandos exatos de instalação e verificação.
- Capacidades necessárias para instalar/rodar o emulador: espaço em disco (imagem de sistema e SDK), virtualização habilitada e conexão com a internet para baixar os pacotes oficiais.
- Verificação mínima de cada ferramenta após instalar: compilar um projeto vazio/app, gerar e instalar o APK no emulador, capturar uma tela e descrever o que foi visto, além de executar os gates rápidos.
- **Pré-requisito de execução:** como o projeto tem interface, o agente que executar as etapas deve usar um modelo com capacidade de ver imagens.
