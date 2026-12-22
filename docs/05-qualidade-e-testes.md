# Qualidade, testes e segurança — Retome

Versão: 1.2 — 2026-12-22

Este documento define os gates e a estratégia de testes específicos do Retome. A política compartilhada está em `.agents/instrucoes/qualidade-testes-e-seguranca.md`; as ferramentas aprovadas e suas versões estão em `docs/04-tecnologias.md`.

## Quality gates

| Gate | Ferramenta/comando | O que verifica | Onde roda |
|---|---|---|---|
| Formatação | `ktlintCheck` (correção local com `ktlintFormat`) | Estilo e formatação de Kotlin | Gate rápido, pre-commit e CI |
| Lint Android | `lintDebug` | Boas práticas Android, recursos, manifesto e possíveis erros | Gate rápido, pre-commit e CI |
| Análise estática | `detekt` | Complexidade, padrões suspeitos e regras Kotlin | Gate rápido, pre-commit e CI |
| Checagem de tipos | `compileDebugKotlin` | Compilação e tipagem Kotlin | Gate rápido, pre-commit e CI |
| Testes unitários | `testDebugUnitTest` | Regras de domínio, CSV, checkpoint, histórico e formatação | Gate rápido, pre-commit e CI |
| Build | `assembleDebug` | Empacotamento do APK de debug | Gate completo e CI |
| Testes instrumentados/UI | `connectedDebugAndroidTest` | Integração Android, Compose UI, armazenamento, notificações e fluxos de sessão | Gate completo e CI (emulador API 36) |
| Verificação visual | Capturas do emulador comparadas com `docs/design/telas/` e `docs/02-interfaces.md` | Layout, textos, estados, temas claro/escuro e tamanhos de 360 a 430 dp | Agente nas etapas com interface; fora dos checks obrigatórios do CI |
| Varredura de segredos | `gitleaks git . --redact --no-banner` (CI/gate completo) e `gitleaks git --staged --redact --no-banner` (pre-commit) | Tokens, senhas e segredos no repositório ou em arquivos staged | Pre-commit, gate completo e CI |
| Dependências vulneráveis | `osv-scanner scan source -r .` sobre `gradle.lockfile` gerado pelo Gradle dependency locking | Vulnerabilidades conhecidas nas dependências | Gate completo e CI |
| CI | GitHub Actions, jobs `gate-rapido` e `gate-completo` | Reproduz os gates em cada PR e push de verificação | GitHub |
| Pre-commit | Hook local `.githooks/pre-commit` instalado com `git config core.hooksPath .githooks` (configuração local do repo) | Gate rápido + gitleaks em staged | Máquina local |

### Comandos oficiais dos gates

Os comandos ficam encapsulados em scripts versionados em `scripts/` para que agente, pre-commit e CI executem exatamente a mesma sequência. Os scripts e o workflow são protegidos por CODEOWNERS na Fase 7.

**Gate rápido** — `./scripts/gate-rapido.sh`:

```bash
./gradlew ktlintCheck detekt lintDebug compileDebugKotlin testDebugUnitTest
```

**Gate completo** — `./scripts/gate-completo.sh` (exige emulador API 36 em execução; no CI o job sobe o emulador):

```bash
./scripts/gate-rapido.sh
./gradlew assembleDebug connectedDebugAndroidTest
gitleaks git . --redact --no-banner
osv-scanner scan source -r .
```

- O pre-commit executa `./scripts/gate-rapido.sh` e `gitleaks git --staged --redact --no-banner`; se o hook não estiver instalado, a Fase 7 orienta a instalação.
- O gate completo deve rodar antes de declarar uma etapa pronta e é reproduzido no CI, onde os checks obrigatórios do PR se chamam `gate-rapido` e `gate-completo`.
- O CI deve usar `fetch-depth: 0` no checkout para o gitleaks varrer o histórico, fixar as actions por SHA e rodar o job completo em runner Linux com JDK 17, Android SDK 36, emulador API 36 e virtualização.
- A verificação visual não é check obrigatório do CI: é feita pelo agente com modelo que vê imagens, usando capturas do emulador e comparação com as referências, e não substitui o roteiro humano de marco.
- O formatador não deve reformatar Markdown nem quebrar linhas de prosa; `ktlint` atua apenas em arquivos Kotlin.

## Skills externas para agentes

O projeto usa skills externas apenas como apoio opcional aos agentes; elas não substituem workflows do toolkit, este documento nem os gates. O conteúdo de `.agents/` é exclusivo do toolkit e não deve ser editado nem misturado com skills externas.

- **Fontes e versões fixadas:** `android/skills` (Google LLC, Apache-2.0), release `v1.0.28`, commit `8e780adf75c24cefcd8d0f239c4b9cd0a4227724` — https://github.com/android/skills/releases/tag/v1.0.28; e `gradle/gradle-skills` (Gradle, Apache-2.0), release `1.1.0`, commit `00b7790139dff32063976f98334b2a2301b50a9d` — https://github.com/gradle/gradle-skills/releases/tag/1.1.0.
- **Skills selecionadas (mínimo aprovado):** `security/android-permissions-security`, `security/android-intent-security`, `testing/testing-setup` e `system/edge-to-edge` (do `android/skills`), mais `gradle-best-practices` (do `gradle/gradle-skills`, versão `1.0.1`), preservando os nomes originais. Não instalar as demais skills desses repositórios sem nova aprovação.
- **Local no repositório:** `skills-externas/android/` com o layout relativo das skills Android, `skills-externas/gradle/gradle-best-practices/`, os respectivos `LICENSE.txt` e `skills-externas/README.md` registrando origem, versão, licença, data de atualização, skills instaladas e verificação de nomes.
- **Descoberta pelo agente:** `.pi/settings.json` com `"skills": ["../skills-externas/android", "../skills-externas/gradle"]`; os caminhos são relativos à pasta `.pi/` e as skills do toolkit em `.agents/skills/` continuam sendo carregadas normalmente. Tudo fica no repositório atual; não instalar em `~/.agents/`, `~/.pi/` nem em diretórios globais.
- **Instalação e atualização:** instalar e verificar na Fase 7; atualizar somente por substituição explícita do conjunto fixado em um commit, após revisar diff, licença e nomes; não usar `android skills add --all`, `npx skills add`, plugins globais, atualização automática, submódulo, symlink nem cópia do `main`.
- **Conflitos e precedência:** antes de instalar ou atualizar, conferir os nomes contra `designer`, `evolucao`, `executar-etapa`, `fechamento`, `projeto-novo` e `revisao`; em caso de colisão, não instalar a skill externa ou manter fork local renomeado e registrado no README. Em qualquer divergência, prevalecem workflows, instruções e gates do toolkit; skills externas não alteram `AGENTS.md` nem a definição de pronto.
- **Referências oficiais:** https://developer.android.com/tools/agents/android-skills, https://developer.android.com/tools/agents/android-cli, https://github.com/gradle/gradle-skills e https://blog.gradle.org/introducing-gradle-skills.

## Estratégia de testes

### Pirâmide adotada

1. **Testes unitários JVM (maioria):** regras puras, com relógio/ID e destinos de arquivo injetados e fakes; rodam sem Android e dão feedback rápido.
2. **Testes instrumentados e de UI (emulador API 36):** integrações reais com Android — `ContentResolver`/SAF e armazenamento interno, `NotificationManager`, serviço em primeiro plano, UsageStats/Acesso ao uso, abertura do app-alvo, tela desligada, `FileProvider` e telas Compose com estados.
3. **Verificação visual pelo agente:** capturas reais do emulador em claro e escuro, nas larguras de 360–430 dp, comparadas com `docs/design/telas/` e com o contrato `docs/02-interfaces.md`; a imagem é referência visual e o texto é o contrato.
4. **Testes humanos de marco:** roteiros em `docs/testes/marco-NN.md`, executados por Erick no aparelho Samsung real com Android 16, com checklists de segurança e visual; só o marco é concluído com o “aprovado”. O agente só pode atualizar o roteiro para refletir o que mudou, sem remover ou enfraquecer verificações.

Não há meta arbitrária de cobertura percentual: a exigência é cobrir os comportamentos críticos e os requisitos abaixo com testes significativos e determinísticos.

### O que testar por área

- **CSV e dados de sessão:** cabeçalho e ordem de colunas `aplicativo,atividade,inicio,fim,duracao_segundos`; UTF-8; timestamps UTC ISO 8601 com milissegundos; escape RFC 4180 para vírgula, aspas e quebra de linha; duração inteira ≥ 60; `inicio` como identificador natural; leitura ignorando linhas inválidas ou com menos de 60 segundos; escrita append-only; serialização de escritas concorrentes; erro de leitura e de escrita.
- **Checkpoint e recuperação:** arquivo JSON por sessão em `filesDir/session-store/`, nome derivado de `inicio`, `estado=ativa|pendente`, escrita atômica; criação no início; atualização a cada minuto completo; conversão para pendente ao encerrar com ≥ 60 s; exclusão ao encerrar com < 60 s; recuperação de arquivo ativo órfão usando `ultimoCheckpointEm` como `fim`; isolamento de arquivo corrompido em quarentena sem afetar os demais.
- **Ordem e pendências:** pendências válidas processadas por `inicio` crescente; se uma pendência válida antiga falhar, a sessão atual também fica pendente e o CSV não recebe linha mais nova antes dela; arquivos independentes permitem criar novas sessões mesmo com pendências; nenhuma pendência bloqueia o uso nem exige popup; remoção do arquivo somente após gravação confirmada no CSV.
- **Sessão e tempo:** início no toque/registro antes de abrir o app-alvo; abertura normal do app-alvo; serviço em primeiro plano; notificação persistente “Sessão ativa · X min” com minutos arredondados para baixo e atualização ao menos a cada minuto; notificação inicial com som padrão/vibração leve; avisos “Bloco de N min concluído” nos múltiplos; encerramento ao sair do app-alvo, trocar de app, ir para a tela inicial ou bloquear a tela; encerramento sem notificação final abaixo de 60 s; notificação final “Sessão registrada: X min” a partir de 60 s; sessão única.
- **Permissões e boas-vindas:** primeira abertura; estado pendente/negado/concedido de Acesso ao uso e notificações; sem Acesso ao uso o cartão fica bloqueado e nenhuma sessão inicia; notificações negadas não bloqueiam a sessão e mostram o aviso com ação; status relidos ao retomar o app; abertura das telas do sistema.
- **Configurações e nome:** intervalo de 5 a 120 com passos de 5 e entrada direta, validação inline, salvamento ao sair do campo e efeito nas sessões seguintes; edição do nome da atividade (até 40 caracteres após trim, vazio remove a personalização, duplicados permitidos, sessões antigas preservam o nome gravado); escolha de pasta via SAF; conflito com “Cancelar”/“Substituir” sem mesclar; troca de pasta copiando o CSV; erro de escrita inline com quantidade de pendências e “Tentar novamente”/“Escolher outra pasta”.
- **Histórico e exportação:** períodos correntes Dia/Semana/Mês no fuso local a partir de timestamps UTC; agrupamento por `(aplicativo, atividade)` e nome exibido correto; totais e quantidade de sessões; estado vazio, carregando, erro de leitura e com dados; “Exportar” habilitado só com dados e compartilhamento via `FileProvider`.
- **Privacidade e segurança:** manifesto sem permissão de internet; apenas permissões mínimas (Acesso ao uso, notificações, SAF); sem serviço de acessibilidade; logs sem nomes de atividade reais ou linhas do CSV; fixtures sintéticas; `sessoes.csv` fora do Git; gitleaks e OSV-Scanner sem achados; dependências travadas em `gradle.lockfile`.

### Dados de teste

- Fixtures e massas 100% sintéticas (`App de teste`, `Meu livro`, timestamps fixos UTC); nunca usar nomes reais de atividades, livros ou linhas reais do `sessoes.csv` em testes, capturas, logs ou relatórios.
- Testes de arquivo usam diretórios temporários isolados por teste; testes de dispositivo usam armazenamento interno do app/emulador.
- Datas e relógio são injetados nos testes unitários para evitar dependência do horário real.

### Roteiros humanos e rastreabilidade

- Cada marco terá roteiro em `docs/testes/marco-NN.md` (criado na Fase 6) com passos, dados sintéticos, resultado esperado, checklist de segurança e checklist visual, e tabela de resultado por execução.
- A verificação final em aparelho Samsung real com Android 16 valida o que o emulador não garante: detecção de primeiro plano via UsageStats, notificações e canais, otimizações de bateria do fabricante, tela desligada, abertura do ReadEra e comportamento de sons/vibração.
- O agente não pode remover, desativar ou enfraquecer testes ou gates para fazer uma etapa passar; mudanças em requisitos que afetem testes existentes devem ser justificadas no relatório e aprovadas.

## Definição de pronto (específica do projeto)

- Gate rápido passando no pre-commit e no CI, e gate completo passando antes de declarar a etapa pronta (ou pendência registrada quando o emulador não estiver disponível, sem declarar a etapa pronta).
- Testes novos/ajustados cobrindo o comportamento entregue e os requisitos da etapa; nenhum teste ou gate enfraquecido.
- Verificação visual feita pelo agente em etapas com interface, comparando capturas com as imagens e o contrato; se não for possível verificar, registrar “visual não verificado pelo agente”, gerar checklist visual e não substituir por inspeção de código.
- Sem segredos, dados reais de atividade ou `sessoes.csv` versionados; privacidade e permissões mínimas respeitadas.
- Relatório curto da etapa, atualização de `PROGRESS.md` e `docs/historico.md`; em etapa de marco, roteiro `docs/testes/marco-NN.md` conferido/atualizado e validação humana aguardada antes da integração.
