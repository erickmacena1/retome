# 001 — Stack Android nativo com Kotlin e Jetpack Compose

- **Data:** 2026-12-22
- **Status:** Vigente

## Contexto

O Retome é um app Android pessoal para Android 16, offline, com interface própria em 7 telas/estados e integrações nativas com UsageStats, serviço em primeiro plano, notificações, SAF e PackageManager. Não há requisito de multiplataforma, backend ou sincronização.

## Decisão

Usar Kotlin com Jetpack Compose, Material 3, Navigation Compose e uma única Activity; `minSdk = 36`, `compileSdk = 36` e `targetSdk = 36`; pacote `com.erickmacena.retome`; estado com ViewModel/StateFlow; Coroutines/Flow; fonte Plus Jakarta Sans empacotada localmente e ícones funcionais em VectorDrawable XML derivados de Material Symbols Rounded.

## Alternativas avaliadas

- **Flutter:** multiplataforma não é requisito; exigiria plugins/pontes nativos para UsageStats, serviço em primeiro plano, SAF e PackageManager, além de toolchain Dart separada. Rejeitado.
- **React Native/Expo:** mesmo custo de ponte nativa e toolchain JavaScript; o app é de um único alvo Android. Rejeitado.
- **Kotlin com XML Views:** funciona, mas é o modelo legado e traz mais boilerplate de layout/estado; Compose é o toolkit padrão atual e se aproxima mais dos tokens e estados do contrato visual. Rejeitado.
- **Java:** legado, mais verboso e menos aderente ao ecossistema Android moderno. Rejeitado.
- **minSdk 26/33:** ampliaria compatibilidade sem requisito; o alvo é apenas o aparelho Android 16 do usuário, e minSdk 36 reduz caminhos de compatibilidade. Rejeitado.

## Consequências

- O projeto depende de JDK, Android SDK e Gradle; não há build iOS/web.
- O acesso direto às APIs do Android simplifica a implementação de UsageStats, notificações, SAF e serviço em primeiro plano.
- O UI fica testável com Compose UI Test e a verificação visual pode usar screenshots do emulador.
- Kotlin/Compose e AndroidX concentram o ecossistema e a manutenção de longo prazo.
