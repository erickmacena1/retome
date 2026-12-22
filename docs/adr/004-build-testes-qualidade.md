# 004 — Build, testes e qualidade com Gradle, JUnit e verificações estáticas

- **Data:** 2026-12-22
- **Status:** Vigente

## Contexto

O projeto é um app Android pequeno, mantido por agentes em sessões independentes, e precisa de build reproduzível, testes automatizados, lint/formatação, varredura de segredos e de dependências vulneráveis, além de integração com GitHub para PRs e checks obrigatórios.

## Decisão

- Gradle Kotlin DSL com version catalog (`libs.versions.toml`) e dependency locking (`gradle.lockfile`), Gradle wrapper fixado; JDK 17; AGP 9.0.1; Kotlin 2.x; compile/target/minSdk 36.
- Testes: JUnit 4 na JVM para regras/CSV/agendamento, kotlinx-coroutines-test; Compose UI Test + AndroidX Test no emulador; sem Robolectric como substituto das integrações.
- Qualidade: Android Lint, ktlint e detekt via plugins Gradle; gitleaks para segredos; OSV-Scanner sobre `gradle.lockfile` para vulnerabilidades.
- CI no GitHub Actions com gate rápido e gate completo; GitHub CLI `gh` para PRs e checks.
- Verificação visual fora dos checks obrigatórios do CI, feita com emulador + ADB (ADR 005).

## Alternativas avaliadas

- **JUnit 5 em testes instrumentados:** o runner Android/Compose usa JUnit 4; adotar JUnit 4 em toda a suíte reduz mistura de frameworks. Rejeitado.
- **Robolectric para tudo:** mais rápido, mas não cobre UsageStats, SAF, notificações, serviço em primeiro plano e telas do sistema; pode complementar testes JVM, mas não substitui o emulador. Rejeitado como estratégia principal.
- **Spotless para formatação:** configuração extra sem ganho sobre o plugin ktlint; rejeitado.
- **OWASP Dependency-Check:** mais pesado, depende de base NVD/API e é mais lento que OSV-Scanner com lockfile; rejeitado.
- **Maven/Bazel:** fora do padrão Android e sem benefício para um módulo; rejeitado.
- **Sem lockfile de dependências:** o OSV-Scanner não enxergaria as dependências reais do Gradle; rejeitado.

## Consequências

- Toda alteração de dependência exige regenerar o `gradle.lockfile`.
- O gate rápido roda sem emulador; o gate completo inclui build, testes instrumentados no emulador e varreduras.
- O ambiente precisa de JDK 17, Android SDK e emulador; a Fase 7 fixa versões e instala/verifica as ferramentas.
- Checks obrigatórios do PR serão os gates definidos em `docs/05-qualidade-e-testes.md`; a verificação visual é responsabilidade do agente e não bloqueia o CI.
