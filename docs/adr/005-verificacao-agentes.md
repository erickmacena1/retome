# 005 — Verificação dos agentes com emulador Android e ADB

- **Data:** 2026-12-22
- **Status:** Vigente

## Contexto

O agente de execução precisa construir, rodar, ver a interface, capturar telas, ler console, alterar tamanho de tela e interagir com permissões, notificações, seletor de pastas e troca de app. O projeto tem interface e o contrato visual está em `docs/design/telas/` e `docs/02-interfaces.md`. O ambiente atual não tem JDK/SDK Android; a Fase 7 instalará as ferramentas aprovadas.

## Decisão

- Usar Android SDK Command-line Tools, platform 36, build-tools 36.0.0, platform-tools (`adb`) e Android Emulator com imagem API 36 (Android 16, Google APIs, x86_64) em modo headless.
- Automatizar por scripts `adb` versionados em `scripts/android/`: `screencap` para screenshots, `uiautomator dump` e `input` para toque/rolagem, `logcat` para console, `wm size/density` para larguras de 360 a 430 dp, `pm grant`/`appops set` para permissões, além de abrir outro app, voltar à tela inicial e desligar a tela.
- Para testes de ponta a ponta no emulador, instalar um app-alvo de fixture mínimo (ficha de teste, fora do APK de produção) e permitir override do pacote-alvo por propriedade Gradle; o valor padrão continua `org.readera`.
- Exigir que o modelo do agente de execução tenha capacidade de ver imagens para comparar as capturas com `docs/design/telas/` e descrever o que viu.
- A validação final em aparelho Samsung real com Android 16 (UsageStats, notificações, otimizações de bateria e ReadEra) continua sendo feita por humano nos marcos.

## Alternativas avaliadas

- **Servidor MCP de automação Android (ex.: mobile-mcp):** adiciona dependência/servidor e superfície de segurança sem necessidade para comandos ADB simples; rejeitado.
- **Apenas dispositivo físico:** depende de aparelho conectado em todas as sessões de agente e não permite execução autônoma; mantido apenas para validação humana final. Rejeitado como estratégia principal.
- **Apenas testes JVM/Robolectric e screenshots de Compose:** não exercitam UsageStats, SAF, notificações, serviço em primeiro plano e telas do sistema; rejeitado.
- **Chrome DevTools MCP:** controla navegador/web, não app Android nativo; rejeitado.

## Consequências

- A Fase 7 exige instalar JDK 17, Android SDK, imagem do emulador e virtualização; os comandos exatos serão registrados no setup se a instalação não for automática.
- Os scripts ADB e o app-fixture tornam a verificação reproduzível sem depender de serviço externo.
- A verificação visual é obrigatória em etapas com interface e fica fora dos checks obrigatórios do CI.
- O emulador pode consumir CPU/RAM e disco; a validação de OEM fica no roteiro humano de marco.
