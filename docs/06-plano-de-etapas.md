# Plano de etapas — Retome

Versão: 1.1 — 2026-12-27

Este plano divide o MVP em etapas verticais. A Fase 7 (setup inicial, ferramentas F-01 a F-08, skills externas, CI, pre-commit e scripts de gate) é pré-requisito de todas as etapas. Cada etapa roda em sessão limpa, na branch `etapa-NN`, e só é declarada pronta com o gate rápido e o gate completo passando e a verificação visual aplicável concluída.

> **Plano vigente do Ciclo 01:** a base de código atual é a Etapa 01 e as Etapas 02–06 da v1 ainda não foram executadas. O plano vigente de execução é o do Ciclo 01 (Etapas 02–08 e Marcos 01–02), na seção “Ciclo 01 — Lista de passatempos e arquivo vinculado”; as Etapas 02–06 e a cobertura da v1 ficam como histórico e são substituídas. Os prompts de execução foram atualizados na Fase 8 em `docs/prompts/`.

## Resumo das etapas (v1)

| Etapa | Entrega | Marco | Requisitos principais |
|---|---|---|---|
| 01 | Fundação visual, tema, ícone e navegação | Não | RNF-01, RNF-07, ícone aprovado |
| 02 | Boas-vindas, permissões, Início e Configurações | Não | RF-01 (UI), RF-02 (nome), RF-11 (parcial), RF-12, RF-14, RNF-07 |
| 03 | CSV e pasta configurável via SAF | Não | RF-08, RF-11 (pasta), RNF-05 |
| 04 | Sessão ativa, notificações e registro em CSV | **Marco 01** | RF-01, RF-02, RF-03 a RF-07, RF-13, RNF-04, RNF-06 |
| 05 | Checkpoint, recuperação e pendências | Não | RF-15, RF-16, RNF-05 |
| 06 | Histórico, exportação e acabamento | **Marco 02** | RF-09, RF-10, RF-11 (final), RF-14 (histórico), RNF-02, RNF-07 |

## Etapa 01 — Fundação visual, tema, ícone e navegação

### Objetivo e requisitos cobertos

Montar o esqueleto do app de produção sobre o projeto criado na Fase 7: Activity única, tema claro/escuro seguindo o sistema, tokens “Papel e tinta”, fonte Plus Jakarta Sans local, ícones funcionais em VectorDrawable, ícone adaptativo Android a partir de `docs/design/icones/`, Navigation Compose entre Boas-vindas, Início, Histórico e Configurações e os componentes recorrentes de `docs/02-interfaces.md`. As telas ainda não têm lógica de negócio nesta etapa.

Requisitos: RNF-01, RNF-07 (base de tokens, tipografia, alvos e contraste) e integração do ícone aprovado; RF-01 apenas na estrutura de navegação.

### Dependências e riscos

Depende da Fase 7 concluída (F-01 a F-08, gates, CI, hooks e as 5 skills externas instaladas e verificadas em `skills-externas/`). Riscos: divergência de tokens/tipografia em relação ao contrato, conversão incorreta das camadas SVG para recursos Android e ícone adaptativo fora da área segura.

### Critérios de aceite e definição de pronto

- App compila, instala e abre no emulador API 36; o ícone aprovado aparece no launcher e as camadas adaptativas usam os arquivos de `docs/design/icones/`.
- Tema claro/escuro segue o sistema; fontes, cores, raios, espaçamentos, tipografia e componentes base correspondem a `docs/02-interfaces.md`.
- As quatro rotas existem e navegam entre si com telas de estrutura mínima, sem acesso a dados nem regras de sessão.
- Tema e componentes não dependem de internet; `libs.versions.toml` e `gradle.lockfile` atualizados.
- Gate rápido e gate completo verdes; verificação visual da base em claro/escuro registrada no relatório.

### Testes automatizados esperados

- Testes unitários dos tokens/formatadores e da validação de configuração de tema.
- Testes Compose de navegação, tema claro/escuro e componentes base (botões, cartões, chips, campos, diálogo).
- Teste instrumentado de abertura da Activity e troca de tema no emulador API 36.
- Capturas de tela da base e do launcher para comparação com o contrato visual.

### Capacidades necessárias

Emulador API 36 headless, scripts `adb`, modelo com capacidade de ver imagens e referências `docs/design/telas/` e `docs/design/icones/`.

### Marco

Não é marco.

## Etapa 02 (v1, substituída) — Boas-vindas, permissões, Início e Configurações

### Objetivo e requisitos cobertos

Implementar as telas de Boas-vindas, Início e Configurações com DataStore Preferences e integrações de permissão: tela de boas-vindas na primeira abertura e reaberta por “Entender as permissões”; leitura dos status de Acesso ao uso e notificações; abertura das telas do sistema; atualização ao retomar o app; bloqueio do cartão sem Acesso ao uso; aviso não dispensável de notificações negadas; nome do app obtido em tempo de execução do `PackageManager` (pacote-alvo `org.readera` por padrão, com override de fixture por propriedade Gradle); diálogo de edição do nome da atividade; intervalo dos blocos com validação, passos de 5 e salvamento ao sair do campo; seção de permissões nas Configurações. A Início já mostra os estados bloqueado e ativo, mas o toque no cartão ativo só inicia sessão na Etapa 04; a pasta do CSV entra na Etapa 03.

Requisitos: RF-01 (layout, estados, lápis separado e navegação), RF-02 (nome do app em tempo de execução), RF-11 (intervalo, permissões e link de boas-vindas; pasta na Etapa 03), RF-12, RF-14 e RNF-07.

### Dependências e riscos

Depende da Etapa 01. Riscos: diferença de comportamento das telas de permissão do Samsung/Android 16, atualização de status ao retomar o app, validação do campo numérico e persistência de preferências.

### Critérios de aceite e definição de pronto

- Primeira abertura mostra Boas-vindas; “Continuar” fica desabilitado sem Acesso ao uso e habilitado quando concedido; notificações negadas não bloqueiam; textos e chips dos estados pendente/negado/concedido correspondem ao contrato.
- “Entender as permissões” reabre Boas-vindas a partir de Configurações com seta de voltar e ação “Concluir”.
- Início lê o nome real do app, exibe o cartão bloqueado sem Acesso ao uso, o aviso de notificações quando necessário e o diálogo de nome com limite de 40 caracteres após `trim`, vazio retornando ao nome do app e “Cancelar”/voltar sem alterar.
- Intervalo aceita inteiros de 5 a 120; −/+ variam de 5 em 5; valor inválido mostra erro inline e não é salvo; valor válido é aplicado ao sair do campo.
- Configurações mostra status e ações de permissões e o acesso à tela de boas-vindas.
- Gate rápido e gate completo verdes; verificação visual em claro/escuro dos estados especificados.

### Testes automatizados esperados

- Testes unitários de validação do intervalo, limite/trim do nome da atividade, estado de permissões e persistência/leitura no DataStore com fakes e relógio controlado.
- Testes Compose de Boas-vindas, Início (ativo, bloqueado, aviso de notificações), diálogo de nome e Configurações, incluindo semântica de acessibilidade.
- Testes instrumentados de leitura de nome via `PackageManager`, atualização de status ao retomar e abertura das telas do sistema.
- Capturas de tela dos estados de Boas-vindas, Início, diálogo e Configurações em claro/escuro.

### Capacidades necessárias

Emulador API 36, `adb` para `appops set`/`pm grant`, modelo com visão de imagens e imagens de referência `01` a `04` e `07` de `docs/design/telas/`.

### Marco

Não é marco.

## Etapa 03 (v1, substituída) — CSV e pasta configurável via SAF

### Objetivo e requisitos cobertos

Implementar o repositório de sessões em CSV e a escolha de pasta: arquivo `sessoes.csv` com cabeçalho `aplicativo,atividade,inicio,fim,duracao_segundos`, UTF-8, vírgula, escape RFC 4180, timestamps UTC ISO 8601 com milissegundos e duração inteira; escrita append-only; leitura tolerante que ignora linhas inválidas e linhas com menos de 60 segundos; armazenamento interno do app como padrão; seletor de pasta via `ACTION_OPEN_DOCUMENT_TREE` com permissão persistente; diálogo de conflito “Cancelar”/“Substituir” com cópia do arquivo atual sobre o destino sem mesclar; falha de cópia mantém a pasta anterior e mostra erro inline; seção “Pasta do CSV” em Configurações. A exportação e a tela de Histórico ficam para a Etapa 06.

Requisitos: RF-08, RF-11 (pasta do CSV) e parte de RNF-02/RNF-03/RNF-05.

### Dependências e riscos

Depende das Etapas 01 e 02. Riscos: diferenças entre provedores SAF do Samsung e do emulador, permissão persistente revogada, conflito de arquivo e falha no meio da cópia.

### Critérios de aceite e definição de pronto

- Arquivo interno é criado com cabeçalho correto; escrita acrescenta linha sem reordenar o arquivo; parser lê UTF-8, RFC 4180 e timestamps UTC e ignora linhas inválidas ou com duração menor que 60.
- Escolher pasta persiste a URI e passa a usar o `sessoes.csv` da pasta; cancelar o seletor não altera nada.
- Se já existir `sessoes.csv` no destino, o diálogo só oferece “Cancelar” (mantém a pasta atual) ou “Substituir” (copia o arquivo atual sobre o existente, sem mesclar).
- Falha de leitura/escrita/cópia mantém a pasta/configuração anterior e exibe erro inline; nenhuma configuração é atualizada antes da cópia bem-sucedida.
- Configurações exibe o nome da pasta atual ou “Armazenamento interno do app”, com ação de escolher/alterar.
- Gate rápido e gate completo verdes; verificação visual dos estados de pasta, conflito e erro.

### Testes automatizados esperados

- Testes unitários do CSV: cabeçalho, escape de vírgula/aspas/quebra de linha, ida e volta, timestamps UTC com milissegundos, duração, linha inválida, linha < 60, arquivo vazio com cabeçalho e append-only.
- Testes unitários do fluxo de troca de pasta com provedor/fake de armazenamento e relógio controlado, incluindo conflito e falha de cópia.
- Testes instrumentados com armazenamento interno e documento SAF temporário no emulador, incluindo persistência de URI e cópia em conflito.
- Testes Compose da seção de pasta, diálogo de conflito e erro inline.
- Capturas de tela dos estados de Configurações com pasta e conflito em claro/escuro.

### Capacidades necessárias

Emulador API 36 com DocumentsUI, `adb`, scripts de fixture de armazenamento e modelo com visão de imagens.

### Marco

Não é marco.

## Etapa 04 (v1, substituída) — Sessão ativa, notificações e registro em CSV (Marco 01)

### Objetivo e requisitos cobertos

Conectar o cartão ativo ao fluxo principal: validar Acesso ao uso, capturar configuração vigente, iniciar o serviço em primeiro plano antes de abrir o app-alvo, abrir o ReadEra normalmente (`PackageManager`), exibir notificação inicial “Sessão iniciada” com som padrão e vibração leve, manter a notificação persistente “Sessão ativa · X min” sem botões atualizada ao menos a cada minuto, emitir “Bloco de N min concluído” nos múltiplos do intervalo, monitorar o pacote em primeiro plano com `UsageStatsManager`/`UsageEvents`, `AppOpsManager` e evento de tela desligada, encerrar ao sair do app-alvo ou bloquear a tela, calcular a duração real, descartar sessões com menos de 60 segundos sem CSV e sem notificação final, acrescentar sessões com 60 segundos ou mais ao CSV atual via repositório da Etapa 03 e exibir “Sessão registrada: X min” com som padrão. Garantir sessão única e tratamento de app-alvo ausente ou falha ao abrir (cancelar sem registro e avisar). O nome personalizado vigente é gravado em `atividade`.

Requisitos: RF-01, RF-02, RF-03, RF-04, RF-05, RF-06, RF-07, RF-13, RNF-04, RNF-06 e escrita conforme RF-08.

### Dependências e riscos

Depende das Etapas 02, 03 e da configuração de fixture da Fase 7 (pacote-alvo substituível no emulador). É a etapa de maior risco técnico: detecção de primeiro plano via `UsageStats` no Android 16/Samsung, ciclo de vida do serviço em primeiro plano, permissão de notificações negada, sons/vibração, sincronização do relógio e precisão dos minutos/avisos. Usa o app-alvo de fixture para testes de ponta a ponta no emulador, sem incluí-lo no APK de produção.

### Critérios de aceite e definição de pronto

- Toque no cartão ativo abre o app-alvo e registra o início antes da abertura, em até dois toques a partir da tela inicial do Android; sem Acesso ao uso nenhuma sessão inicia; só existe uma sessão por vez.
- Notificações inicial, persistente, de bloco e final seguem textos, sons, vibração, minutos arredondados para baixo, atualização mínima por minuto e ausência de botões; notificações negadas não impedem a sessão.
- Sair para a tela inicial, abrir outro app ou bloquear a tela encerra a sessão; duração < 60 s é descartada sem CSV e sem notificação final; duração ≥ 60 s gera uma linha válida no CSV e a notificação final.
- O intervalo configurado vale para sessões iniciadas depois de salvo; o nome da atividade registrado é o vigente no início; app ausente/falha de abertura não gera registro e informa o usuário.
- Gate rápido e gate completo verdes; verificação visual da Início ativa/notificações aplicável; roteiro `docs/testes/marco-01.md` conferido e atualizado para o build da etapa; validação humana aguardada antes da integração.

### Testes automatizados esperados

- Testes unitários da máquina de estados da sessão, cálculo de duração, arredondamento de minutos, agendamento de blocos, descarte < 60 s e captura de configuração/nome.
- Testes instrumentados do serviço em primeiro plano no emulador API 36: início, notificação persistente, atualização por minuto, bloco, tela desligada e encerramento por troca de app/tela inicial, com verificação das notificações e do CSV.
- Testes de ponta a ponta com app-alvo de fixture: abertura normal, retorno/troca de app, descarte e registro, incluindo CSV com nome personalizado e escapes.
- Testes Compose da Início nos estados bloqueado/ativo e do aviso de notificações.
- Medição de abertura do app-alvo a partir do toque (RNF-04) no emulador; validação de consumo e comportamento real no roteiro humano.

### Capacidades necessárias

Emulador API 36 com app-alvo de fixture instalado, `adb` (`appops`, `pm grant`, `input`, `screencap`, `logcat`, `dumpsys notification`), scripts `scripts/android/` e modelo com visão de imagens; aparelho Samsung real com ReadEra para o roteiro humano.

### Marco

**É marco.** Roteiro humano em `docs/testes/marco-01.md`.

## Etapa 05 (v1, substituída) — Checkpoint, recuperação e pendências

### Objetivo e requisitos cobertos

Implementar a persistência confiável das sessões: arquivos JSON individuais em `filesDir/session-store/<inicio>.json` com escrita atômica; checkpoint inicial e atualização a cada minuto completo na mesma rotina da notificação persistente; conversão para `estado=pendente` ao encerrar com 60 segundos ou mais e remoção após gravação confirmada no CSV; descarte e remoção abaixo de 60 segundos; recuperação de arquivo `estado=ativa` órfão ao abrir o app ou recuperar o serviço usando `ultimoCheckpointEm` como `fim`, com duração em múltiplos de 60 segundos (ou descarte abaixo de 60 segundos); fila de pendências válidas em ordem crescente de `inicio` antes da sessão atual; se um pendente válido antigo falhar, a sessão atual também permanece pendente; quarentena de arquivo inválido/corrompido; retentativas ao abrir o app, ao iniciar nova sessão e por “Tentar novamente”; notificação “Não foi possível registrar a sessão” e cartão inline em Configurações com quantidade de pendentes, “Tentar novamente” e “Escolher outra pasta”, sem popups e sem bloquear novas sessões.

Requisitos: RF-15, RF-16, RNF-05 e complemento de RF-06/RF-07.

### Dependências e riscos

Depende das Etapas 03 e 04. Riscos: atomicidade e concorrência de escrita no diretório interno, processo encerrado no meio da atualização, ordem de pendências por `inicio`, arquivos corrompidos, mudança manual de relógio e isolamento de falhas por arquivo.

### Critérios de aceite e definição de pronto

- Cada sessão ativa tem seu próprio JSON atômico; checkpoint é atualizado a cada minuto completo; existe no máximo um `estado=ativa`.
- Sessão encerrada normalmente vira pendente e só é removida após CSV confirmado; sessão < 60 s é removida sem resíduo.
- Ao abrir o app/serviço após interrupção, sessão ativa órfã é recuperada até o último checkpoint, com duração múltipla de 60 s, ou descartada se menor que 60 s.
- Pendências válidas são gravadas em ordem crescente de `inicio`; falha em pendência anterior impede anexar a mais nova; arquivos inválidos vão para quarentena e não bloqueiam os demais.
- Falha de escrita mantém sessão completa em arquivo pendente, publica a notificação de falha e mostra o cartão inline com contagem e ações; retentativas automáticas e manual ocorrem nos pontos definidos; nenhuma pendência aparece no Histórico ou na exportação antes de gravada.
- Gate rápido e gate completo verdes; verificação visual do cartão de erro e dos estados de Configurações.

### Testes automatizados esperados

- Testes unitários do `SessionStore` com diretório temporário, relógio/ID injetados e gravador fake: escrita atômica, checkpoint, encerramento, descarte, recuperação, ordem por `inicio`, bloqueio por pendência anterior, quarentena e remoção após sucesso.
- Testes de concorrência/serialização de escritas e de falhas injetadas no gravador e no sistema de arquivos.
- Testes instrumentados no emulador: encerramento normal, recuperação após recriação/processo encerrado e retentativa manual.
- Testes Compose do cartão inline de pendências e ações em Configurações.
- Verificação da notificação de falha de gravação e de que novas sessões continuam permitidas com pendências.

### Capacidades necessárias

Emulador API 36, `adb`, scripts para encerrar/recriar o processo do app, relógio injetável nos testes, armazenamento temporário e modelo com visão de imagens.

### Marco

Não é marco. A regressão de recuperação será verificada na validação final do Marco 02.

## Etapa 06 (v1, substituída) — Histórico, exportação e acabamento (Marco 02)

### Objetivo e requisitos cobertos

Implementar a tela de Histórico: leitura do CSV atual ao entrar/retomar, estados carregando, vazio, erro de leitura e com dados; filtro segmentado Dia/Semana/Mês apenas do período corrente no fuso local; cartão de resumo com total e quantidade de sessões; seção “Por atividade” agrupada por `(aplicativo, atividade)` com nome exibido e app secundário; lista de sessões agrupada por dia com horário local, nome exibido e duração; formatação de totais em minutos inteiros arredondados para baixo; botão “Exportar” habilitado apenas com dados, copiando o CSV atual para o cache e compartilhando via `FileProvider` + `Intent.ACTION_SEND` com permissão temporária de leitura; ações de erro “Tentar novamente” e “Abrir Configurações”. Concluir o acabamento visual e de acessibilidade de todas as telas nas larguras de 360–430 dp, temas claro/escuro, escala de fonte, alvos de toque, contraste, rótulos e redução de movimento.

Requisitos: RF-09, RF-10, RF-08 (leitura), RF-11/RF-14 (exibição no histórico), RF-01 (navegação), RNF-01, RNF-02, RNF-03, RNF-07; regressão dos RF-01 a RF-16.

### Dependências e riscos

Depende das Etapas 02, 03, 04 e 05. Riscos: limites de semana/mês no fuso local e na virada do dia, arredondamento de totais e durações, agrupamento com nomes gravados antigos, exportação com URI temporária e compatibilidade da folha de compartilhamento, fidelidade visual em estados sem imagem de referência e acessibilidade.

### Critérios de aceite e definição de pronto

- Histórico mostra carregando, vazio (com Caco, texto e “Ir para o Início”), erro (com tentar novamente e abrir Configurações) e dados; “Exportar” fica desabilitado em vazio/carregando/erro e habilitado só com dados.
- Dia = hoje, Semana = segunda a domingo corrente e Mês = mês corrente, no fuso local; alternar período não relê o CSV; totais e quantidades conferem com a soma das linhas do período; sessões < 60 s não aparecem; linhas inválidas são ignoradas com aviso não bloqueante quando aplicável.
- “Por atividade” usa os nomes gravados em cada sessão, com título e app secundário conforme contrato; lista agrupada por dia e horários em fuso local; durações e totais formatados conforme `docs/02-interfaces.md`.
- Exportar compartilha o mesmo conteúdo do `sessoes.csv` atual via folha do Android, com permissão temporária de leitura e sem copiar dados para lugar nenhum fora do cache do app; cancelar o compartilhamento não altera o CSV.
- Revisão final de acessibilidade e responsividade em 360–430 dp e tema claro/escuro; nenhuma divergência não justificada em relação ao contrato textual e às referências visuais.
- Gate rápido e gate completo verdes; verificação visual de todas as telas/estados aplicáveis; roteiro `docs/testes/marco-02.md` conferido/atualizado; validação humana aguardada.

### Testes automatizados esperados

- Testes unitários de períodos Dia/Semana/Mês no fuso local, viradas de dia/semana/mês, filtragem, agrupamento por atividade, nomes antigos preservados, somas, arredondamento e formatação de duração.
- Testes unitários da leitura do CSV com linhas inválidas, cabeçalho vazio e linha < 60.
- Testes Compose do Histórico nos quatro estados, troca de filtro, ações de erro e botão Exportar; testes de semântica e acessibilidade.
- Testes instrumentados de leitura do CSV atual, cópia para cache e compartilhamento via `FileProvider` no emulador API 36 (incluindo permissão temporária da URI).
- Capturas de tela em claro/escuro, 360–430 dp, comparadas com `docs/design/telas/` e `docs/02-interfaces.md`; regressão dos fluxos principais de sessão e recuperação.

### Capacidades necessárias

Emulador API 36, `adb`, `FileProvider`/folha de compartilhamento do sistema, modelo com visão de imagens, imagens de referência `05` e `06` e contrato textual; aparelho Samsung real para o roteiro humano.

### Marco

**É marco.** Roteiro humano em `docs/testes/marco-02.md`.

## Cobertura dos requisitos (v1)

| Requisito | Etapas |
|---|---|
| RF-01 | 01, 02, 04, 06 |
| RF-02 | 02, 04 |
| RF-03, RF-04, RF-05 | 04 |
| RF-06, RF-07 | 04, 05 |
| RF-08 | 03, 04, 06 |
| RF-09, RF-10 | 06 |
| RF-11 | 02, 03 |
| RF-12 | 02, 04 |
| RF-13 | 04 |
| RF-14 | 02, 04, 06 |
| RF-15, RF-16 | 05 |
| RNF-01 | 01 a 06 |
| RNF-02 | 01, 03, 05, 06 |
| RNF-03 | 01 a 06 |
| RNF-04 | 04 (emulador + Marco 01) |
| RNF-05 | 03, 04, 05 |
| RNF-06 | 02, 04 |
| RNF-07 | 01, 02, 06 |
| RNF-08 | 01 a 06 (gates em todas as etapas) |

## Ciclo 01 — Lista de passatempos e arquivo vinculado

| Etapa | Entrega | Marco |
|---|---|---|
| 02 | Fundação, primeiro acesso e Configurações | Não |
| 03 | Núcleo de passatempos, migração e integrações Android | Não |
| 04 | Telas de Início, Passatempos, formulário e escolher app | Não |
| 05 | CSV, pasta configurável, Histórico e exportação | Não |
| 06 | Sessão ativa, notificações e execução com/sem arquivo | **Marco 01** |
| 07 | Checkpoint, recuperação e pendências | Não |
| 08 | Acabamento visual, acessibilidade, regressão e validação final | **Marco 02** |

### Análise de impacto (Fase 2)

- **Requisitos afetados:** alteração de RF-01, RF-02 e RF-14; novos RF-17 a RF-20; ajustes em RF-10 (rótulo “Por passatempo”), RF-12 (bloqueio por Acesso ao uso na lista), RNF-02, RNF-04 e RNF-06. RF-03 a RF-09, RF-13, RF-15 e RF-16 permanecem em comportamento, com o pacote do passatempo capturado no início da sessão.
- **Módulos e arquivos:** manifesto (`<queries>`), catálogo Gradle e lockfiles (correção da versão compatível de `navigation-compose`), navegação e Início/edição em `ui/navigation` e `ui/screens`, domínio `domain/pastime` e `domain/session`, dados `data/preferences`, integrações `platform/package`, `platform/files` e `platform/launch`, `fixture-alvo` para testes de abertura e `docs/02`, `docs/03`, `docs/04`, `docs/05`, `docs/06` e prompts.
- **Conflitos e decisões:** sem conflito com os ADRs 001–005. A premissa v1 de passatempo único/ReadEra foi substituída pela especificação v1.3 aprovada. A extensão do DataStore para a lista de passatempos e a manutenção do CSV serão registradas em ADR 006 na Fase 4. A dependência `navigation-compose 2.10.2` é incompatível com `compileSdk 36`/AGP `9.0.1` e deve ser corrigida antes da execução, sem novo ADR.
- **Compatibilidade:** CSV e sessões já gravadas permanecem inalterados; preferências existentes (intervalo, pasta do CSV e boas-vindas) são preservadas; havendo sinal de uso/configuração antiga, a migração cria um passatempo do app antigo sem arquivo e instalação nova começa vazia. Permissões persistentes da pasta do CSV não podem ser liberadas pela reconciliação de arquivos.
- **Riscos de regressão:** início em dois toques e bloqueio por Acesso ao uso, notificações e encerramento de sessão, leitura/escrita do CSV e Histórico, Configurações (intervalo, pasta e permissões), navegação entre telas, permissões persistentes de arquivos, acessibilidade e temas claro/escuro.

### Etapas do ciclo

As Etapas 02–08 abaixo substituem as Etapas 02–06 da v1 ainda não executadas e incorporam a especificação v1.3 e o contrato visual v1.2. As fatias são verticais e ordenadas por risco/dependência: a linha de base e as preferências vêm primeiro, o modelo/migração e as integrações de apps/arquivo antes das telas que os usam, o CSV antes da sessão, a sessão antes de checkpoint/pendências e o acabamento/validação final por último. Os roteiros `docs/testes/marco-01.md` e `docs/testes/marco-02.md` foram atualizados nesta fase para a nova Início, o gerenciamento de passatempos, o arquivo vinculado e a regressão; o Marco 01 fica após a Etapa 06 e o Marco 02 após a Etapa 08.

#### Etapa 02 — Fundação, primeiro acesso e Configurações

**Objetivo e requisitos cobertos:** desbloquear a linha de base e entregar o primeiro acesso e as configurações essenciais. Corrigir `navigation-compose` para a versão compatível (`2.9.8`) e regenerar os lockfiles; declarar `<queries>` para `MAIN`/`LAUNCHER` e `VIEW` de `content`; criar a navegação inicial entre Boas-vindas, Início (estrutura), Configurações e rotas reservadas; implementar preferências no DataStore (intervalo, boas-vindas e URI da pasta do CSV, preservando as chaves existentes); verificar e abrir as telas do sistema de Acesso ao uso e notificações, com atualização ao retomar o app; implementar Boas-vindas (primeira abertura e reabertura por “Entender as permissões”, com seta e “Concluir” quando aberta de Configurações/Início) e Configurações com intervalo de blocos, permissões e link para Boas-vindas. A seção de pasta do CSV entra na Etapa 05; a lista de passatempos, os estados visuais de Início e o Histórico entram nas Etapas 04/05. Requisitos: RF-01 (navegação/estrutura), RF-11 (intervalo, permissões e link de Boas-vindas; pasta do CSV na Etapa 05), RF-12, RNF-01, RNF-03, RNF-06, RNF-07 e RNF-08.

**Dependências e riscos:** depende da Etapa 01. Riscos: incompatibilidade de dependências transitivas de navegação com `compileSdk 36`/AGP 9.0.1; diferenças de comportamento das telas de permissão no Android 16/Samsung; atualização de status ao retomar; validação do campo numérico e persistência no DataStore; não deixar a seção de boas-vindas depender de notificações.

**Critérios de aceite e definição de pronto:**
- `./scripts/gate-rapido.sh` verde com `navigation-compose 2.9.8` e lockfiles regenerados; manifesto com `<queries>` restrito; app instala, abre no emulador e mantém o título “Retome”.
- Primeira abertura mostra Boas-vindas; “Continuar”/“Começar” fica desabilitado sem Acesso ao uso e habilitado quando concedido; notificações pendentes/negadas não bloqueiam; estados pendente/negada/concedida e combinação seguem `docs/02-interfaces.md`; “Entender as permissões” reabre Boas-vindas com seta de voltar e “Concluir” retornando à origem.
- Status de permissões são relidos ao retomar o app e as ações abrem as telas do sistema; sem Acesso ao uso nenhuma sessão poderá iniciar nas etapas seguintes (o bloqueio visual completo da Início é verificado na Etapa 04).
- Intervalo aceita inteiros de 5 a 120; −/+ variam de 5 em 5; valor inválido mostra erro inline e não é salvo; valor válido é aplicado ao sair do campo, sem botão “Salvar”.
- Configurações mostra status e ações de permissões, intervalo e acesso a Boas-vindas; a seção de pasta é adicionada na Etapa 05.
- Verificação visual de Boas-vindas (imagem `01`) e das seções de intervalo/permissões de Configurações em claro/escuro, 360–430 dp; estados sem imagem conforme `docs/02-interfaces.md`; gate rápido e gate completo verdes.

**Testes automatizados esperados:** unitários de validação/normalização do intervalo, estado de permissões e round-trip/preservação das preferências no DataStore com fakes e relógio controlado; Compose de Boas-vindas nos estados e combinações, Configurações, reabertura por “Entender as permissões”, validação inline e semântica de acessibilidade; instrumentado de abertura das telas do sistema e atualização ao retomar; manutenção de `AppSmokeTest`, `IconeAppTest`, `ThemeConfigTest`, `TokensTest` e `MainActivitySmokeTest`; regressão da suíte existente e, quando existir, `docs/testes/regressao.md`.

**Capacidades necessárias:** emulador API 36 com KVM, `adb` e scripts `scripts/android/` (`appops-set.sh`, `pm-grant.sh`, `screencap.sh`, `uiautomator-dump.sh`, `input.sh`, `logcat.sh`), modelo com capacidade de ver imagens e imagens `01-boas-vindas-permissoes-*` e `07-configuracoes-padrao-*`.

**Marco:** não é marco.

#### Etapa 03 — Núcleo de passatempos, migração e integrações Android

**Objetivo e requisitos cobertos:** implementar o modelo e as integrações de plataforma que sustentam a lista, sem ainda montar as telas de produção. Criar `Pastime`/`PastimeId`/`LinkedFile`, `PastimeRules`, `PastimeAvailability`, `RetomePreferences` complementar, `PastimeRepository` com chave JSON versionada no DataStore Preferences, `PastimeMigration` idempotente; criar `InstalledAppCatalog`, `AppAvailabilityChecker`, `FileMimeResolver`, `AppFileAcceptanceChecker`, `LinkedFilePermissionManager`, `FileMetadataReader` e `TargetAppLauncher`; ampliar `fixture-alvo` com `ACTION_VIEW` para tipos sintéticos e variante sem suporte a um tipo; manter `NameOrigin` fora do modelo persistido. Requisitos: RF-02 (intents/pacote), RF-14 (regras de nome), RF-17 (modelo/ordem), RF-18 (identidade, ícone, disponibilidade), RF-19 (metadados, MIME, aceite, permissões, abertura), RF-20 (migração), RNF-02 e RNF-06.

**Dependências e riscos:** depende da Etapa 02. Riscos: visibilidade de pacotes no Android 16; provedores SAF com MIME ausente/genérico ou sem permissão persistente; limite de permissões de URI; app desinstalado/desativado; corrupção/versão desconhecida do JSON; migração duplicada; fixture sem suporte a um tipo; exceções de abertura e grants de leitura.

**Critérios de aceite e definição de pronto:**
- Regras puras cobrem trim, limite de 40 caracteres Unicode, vazio removendo personalização, `displayName` com fallback para `appLabel`, nome do arquivo sem a extensão final, proteção do nome digitado manualmente no formulário atual, atualização ao reabrir/trocar e limpeza ao desvincular.
- Repositório preserva ordem de criação, permite mesmo pacote e nomes duplicados, faz round-trip do JSON versionado e expõe erro de leitura/corrupção/versão desconhecida sem sobrescrever dados; falha de gravação mantém os dados anteriores.
- Migração cria um único passatempo sem arquivo do app antigo com `customName` preservado quando houver qualquer sinal v1 (boas-vindas, CSV/pasta ou nome salvo), não cria nada em instalação nova, é idempotente e preserva intervalo/pasta/boas-vindas; CSV e JSON de sessão não são usados para configuração.
- Catálogo lista apps lançáveis instalados e obtém rótulo/ícone em runtime com fallback; `AppAvailabilityChecker` distingue não instalado, desativado e sem intent; `PastimeAvailability` aplica prioridade app > arquivo > tipo e não é persistida; `appLabel` é atualizado quando disponível e usado como fallback quando indisponível.
- MIME resolve provedor + tabela local para EPUB, MOBI, AZW3, PDF, TXT, CBZ e CBR, tratando `null`, `*/*` e `application/octet-stream`; tipo conhecido não aceito e provedor sem permissão persistente não salvam vínculo; tipo desconhecido é sinalizado; `LinkedFilePermissionManager` solicita/verifica permissão de leitura, libera somente URI não referenciada, preserva URI compartilhada, nunca libera a árvore do CSV e reconcilia órfãs; metadados não leem conteúdo; `TargetAppLauncher` monta intent normal ou `ACTION_VIEW` com URI/MIME/`setPackage`/`FLAG_GRANT_READ_URI_PERMISSION` e mapeia falhas de abertura.
- Fixture recebe `ACTION_VIEW` e expõe URI/MIME/permissão nos testes; variante sem suporte permite verificar não aceite.
- Verificação visual não se aplica a esta etapa (sem telas de produção novas); gate rápido e gate completo verdes.

**Testes automatizados esperados:** unitários de `PastimeRules`, repositório/JSON/corrupção/ordem/duplicados, migração com e sem dados v1 e repetição, `PastimeAvailability`, tabela/matriz de MIME, aceite de tipo, montagem/flags de intents, `TargetAppLauncher` com fakes e reconciliação de permissões (URI compartilhada, pasta do CSV, órfã); instrumentados de catálogo/ícone/rótulo com fixture, app desativado/desinstalado, `OpenDocument` real com permissão persistente sobrevivendo a reinício, fixture recebendo URI/MIME/grant, tipo não suportado e `dumpsys uri_grants` antes/depois; regressão da suíte existente e, quando existir, `docs/testes/regressao.md`.

**Capacidades necessárias:** emulador API 36 com DocumentsUI, `adb` (`pm disable-user`/`enable`, instalação da fixture e variantes), `dumpsys uri_grants`, scripts `scripts/android/`; não exige modelo com visão de imagens para verificação visual de produção.

**Marco:** não é marco.

#### Etapa 04 — Telas de Início, Passatempos, formulário e escolher app

**Objetivo e requisitos cobertos:** implementar a lista inicial e o gerenciamento completo de passatempos sobre o domínio e as integrações da Etapa 03. Entregar Início nos estados lista, vazio, bloqueado por Acesso ao uso, carregando, erro de leitura das configurações e aviso de notificações; Passatempos com lista/gerenciamento, vazio, carregando e erro; formulário de adicionar/editar com campo “Nome”, arquivo vinculado (escolher/trocar/desvincular), validações/avisos e barra inferior; “Escolher app” com seleção/check; diálogos de passatempo indisponível, remover e descartar alterações; integração do seletor `ACTION_OPEN_DOCUMENT` via Activity Result e persistência da permissão de leitura; Caco nos lugares previstos. O toque em passatempo disponível e a abertura do app ficam para a Etapa 06; nesta etapa o cartão não inicia sessão. O Histórico ficam como rota estrutural até a Etapa 05. Requisitos: RF-01 (UI), RF-02 (catálogo/identidade), RF-12 (bloqueio/aviso), RF-14, RF-17, RF-18, RF-19 (UI/vínculo), RF-20 (exibição de migrado), RNF-01, RNF-02, RNF-07 e RNF-08.

**Dependências e riscos:** depende das Etapas 02 e 03. Riscos: fidelidade visual às imagens `08`–`12` e aos estados textuais; estado de nome manual no formulário; cancelamento/erros do seletor de arquivo; erro de gravação mantendo o formulário; acessibilidade e fonte ampliada; listas longas; classificação de disponibilidade e ícones em runtime; remoção sem apagar arquivo/CSV/histórico.

**Critérios de aceite e definição de pronto:**
- Início exibe lista, vazio, bloqueado, carregando, erro de leitura e aviso de notificações conforme `docs/02-interfaces.md`; “Editar” só aparece com passatempos e leitura concluída; sem Acesso ao uso os cartões não têm setas e não iniciam; cartão com problema mostra chip de motivo e abre “Passatempo indisponível” com “Editar”; cartões agrupados navegam para Histórico (rota estrutural até a Etapa 05) e Configurações; cartão disponível não inicia sessão nesta etapa.
- Passatempos lista cartões com “Editar”/“Remover”, estados vazio/carregando/erro e botão “Adicionar passatempo”; remoção exige “Remover passatempo?” e preserva arquivo, CSV e histórico.
- Formulário cobre app obrigatório, “Nome” opcional com contador N/40 e limite após trim, nome vazio exibindo `appLabel`, arquivo opcional com nome/“Trocar”/“Desvincular”, preenchimento pelo arquivo sem sobrescrever nome manual do formulário atual, reabertura/troca atualizando o nome, desvínculo limpando o nome e voltando ao app, erros bloqueantes/avisos de arquivo, falha de gravação inline mantendo dados, descarte ao voltar/cancelar e remoção no modo editar.
- “Escolher app” lista apps lançáveis instalados com check no selecionado, estados carregando/vazio/erro e ações acessíveis; o app selecionado atualiza o formulário.
- Nenhum arquivo do usuário é copiado, lido ou apagado; a permissão persistente é solicitada somente após arquivo válido e a liberação respeita referências e a pasta do CSV.
- Verificação visual das referências `08`–`12` em claro/escuro, 360–430 dp, e dos estados sem imagem descritos; semântica de acessibilidade e alvos de toque; gate rápido e gate completo verdes.

**Testes automatizados esperados:** ViewModel com fakes para carregando/vazio/lista/erro, disponibilidade, adicionar/editar/remover, regras de nome e proteção de nome manual, vínculo/troca/desvínculo, validações de arquivo, falha de gravação e retorno à origem; Compose de Início, Passatempos, formulário, picker, diálogos, estados sem imagem e semântica de acessibilidade; instrumentados com fixture(s) e DocumentsUI para catálogo/ícone/status, escolha/troca/desvínculo de arquivo e permissão persistente; capturas em claro/escuro e 360–430 dp das telas novas e estados aplicáveis; regressão das Etapas 02/03 e, quando existir, `docs/testes/regressao.md`.

**Capacidades necessárias:** emulador API 36 com DocumentsUI e fixture(s) instalados, `adb` e scripts `scripts/android/` (`pm`, `appops`, `input`, `uiautomator`, `screencap`, `logcat`), modelo com capacidade de ver imagens, imagens `08-inicio-*`, `09-inicio-*`, `10-inicio-*`, `11-passatempos-*`, `12-adicionar-passatempo-*` e o contrato textual de `docs/02-interfaces.md`.

**Marco:** não é marco.

#### Etapa 05 — CSV, pasta configurável, Histórico e exportação

**Objetivo e requisitos cobertos:** implementar o repositório de sessões em CSV e a pasta configurável via SAF, a seção de pasta do CSV em Configurações e a tela de Histórico com exportação. O CSV mantém `aplicativo,atividade,inicio,fim,duracao_segundos`, UTF-8, vírgula, escape RFC 4180, UTC ISO 8601 com milissegundos, duração inteira e `inicio` como identificador natural; leitura tolerante ignora linhas inválidas ou com menos de 60 segundos; escrita append-only e serializada; pasta interna como padrão; `ACTION_OPEN_DOCUMENT_TREE` com permissão persistente; conflito com “Cancelar”/“Substituir” sem mesclar; falha de cópia mantém a pasta anterior e mostra erro inline; Histórico lê o CSV ao entrar/retomar, mostra carregando/vazio/erro/com dados, períodos correntes Dia/Semana/Mês no fuso local, seção “Por passatempo” agrupada por `(aplicativo, atividade)`, totais e durações arredondados para baixo, e exporta o CSV atual via `FileProvider` + `Intent.ACTION_SEND` com permissão temporária. Requisitos: RF-08, RF-09, RF-10, RF-11 (pasta do CSV), RF-20 (compatibilidade/agrupamento), RNF-01, RNF-02, RNF-03, RNF-05, RNF-07 e RNF-08.

**Dependências e riscos:** depende das Etapas 02 (preferências/Configurações/Início estrutural) e 03/04 (para a origem da pasta e navegação); a sessão que gera linhas novas entra na Etapa 06. Riscos: provedores SAF diferentes entre Samsung e emulador; permissão persistente revogada; conflito/falha no meio da cópia; escape RFC 4180; fronteiras de dia/semana/mês e fuso local; agrupamento de nomes antigos/duplicados; cópia de exportação e privacidade; linha de arquivo inválido/corrompido no leitor.

**Critérios de aceite e definição de pronto:**
- Arquivo interno criado com cabeçalho correto; escrita acrescenta linha sem reordenar; parser lê UTF-8/RFC 4180/timestamps UTC com milissegundos e ignora linhas inválidas ou com duração < 60; escrita concorrente é serializada; erros de leitura/escrita são tratados.
- Escolher pasta persiste a URI e passa a usar `sessoes.csv` na pasta; cancelar o seletor não altera; se existir `sessoes.csv` no destino, apenas “Cancelar” mantém a pasta atual ou “Substituir” copia o arquivo atual sobre o existente sem mesclar; falha mantém a pasta anterior e mostra erro inline; Configurações exibe nome da pasta ou “Armazenamento interno do app” com ação de escolher/alterar.
- Histórico mostra carregando, vazio (Caco, texto, “Ir para o Início”), erro (Tentar novamente/Abrir Configurações) e dados; Dia = hoje, Semana = segunda a domingo, Mês = mês atual no fuso local; alternar período não relê o CSV; totais/quantidades conferem com o período e duração < 60 não aparece; “Por passatempo” usa os nomes gravados em cada linha, com app secundário quando há nome personalizado; dois passatempos do mesmo app com o mesmo nome agrupam conforme o CSV; horários em fuso local e durações em minutos inteiros para baixo.
- “Exportar” fica visível/desabilitado em vazio/carregando/erro e habilita só com dados; compartilha o mesmo conteúdo do CSV via folha do Android com permissão temporária de leitura, sem alterar o CSV; cancelar não muda o arquivo.
- Verificação visual das imagens `05`, `06` e `07` atualizada com a seção de pasta, em claro/escuro, 360–430 dp, mais estados textuais; gate rápido e gate completo verdes.

**Testes automatizados esperados:** unitários de CSV (cabeçalho, escape de vírgula/aspas/quebra de linha, ida e volta, timestamps, duração, linha inválida, < 60, arquivo vazio com cabeçalho, append-only, serialização); fluxo de troca de pasta com provedor fake (cancelar, conflito, substituir, falha); períodos/fuso local/viradas de dia-semana-mês, agrupamento por nomes gravados/duplicados, somas/arredondamento e formatação; ViewModel/Compose de Configurações (seção de pasta e diálogo) e Histórico (quatro estados, filtro, ações, exportar, acessibilidade); instrumentados com armazenamento interno e SAF/documento temporário no emulador (permissão persistente, cópia em conflito, leitura real) e cópia para cache/`FileProvider`/folha de compartilhamento; capturas de tela em claro/escuro e 360–430 dp; regressão das etapas anteriores e, quando existir, `docs/testes/regressao.md`.

**Capacidades necessárias:** emulador API 36 com DocumentsUI, `adb` e scripts `scripts/android/`, `FileProvider`/folha de compartilhamento, modelo com capacidade de ver imagens, imagens `05-historico-vazio-*`, `06-historico-dados-*` e `07-configuracoes-padrao-*`.

**Marco:** não é marco.

#### Etapa 06 — Sessão ativa, notificações e execução com/sem arquivo (Marco 01)

**Objetivo e requisitos cobertos:** conectar o toque no passatempo disponível ao início da sessão e à abertura do app de destino. Implementar `StartSessionForPastime`: validar Acesso ao uso e disponibilidade, capturar snapshot de `targetPackage`, `appLabel`, `customName` e intervalo, registrar o início antes de abrir o app, iniciar o serviço em primeiro plano, abrir o app normalmente (sem arquivo) ou com `ACTION_VIEW` explícito (URI, MIME, `setPackage`, `FLAG_GRANT_READ_URI_PERMISSION`, sem seletor), cancelar a sessão sem CSV/pendência/histórico/notificação final em falha de abertura e avisar; serviço com notificações inicial/persistente/avisos de bloco/final, monitoramento do `targetPackage` por `UsageStatsManager`/eventos, tela desligada e encerramento ao sair/trocar de app/bloquear; sessão única; descarte < 60 s sem CSV/final; registro de duração ≥ 60 s no CSV pelo repositório da Etapa 05 com os snapshots; notificações negadas não bloqueiam a sessão. Checkpoint/pendências/recuperação completa ficam na Etapa 07. Requisitos: RF-01 (execução), RF-02, RF-03, RF-04, RF-05, RF-06, RF-07, RF-08 (escrita), RF-13, RF-14 (snapshot), RF-18/RF-19 (execução/erros), RNF-02, RNF-04, RNF-06 e RNF-08.

**Dependências e riscos:** depende das Etapas 02–05 e da fixture com `ACTION_VIEW` da Etapa 03. É a etapa de maior risco técnico: detecção de primeiro plano via UsageStats no Android 16/Samsung; restrições de serviço em primeiro plano; som/vibração de notificações e permissão negada; precisão de minutos/avisos; ciclo de vida/processo; falha de abertura de app/arquivo; grant de URI e comportamento do ReadEra (abrir versus importar/duplicar); sessão única e cancelamento sem registro fantasma.

**Critérios de aceite e definição de pronto:**
- Tocar em passatempo disponível inicia a sessão antes de abrir o app e abre o app em até 2 s; com arquivo usa `ACTION_VIEW` com URI/MIME/pacote e grant de leitura sem seletor; sem arquivo usa a intent normal; toque em item indisponível abre o diálogo de motivo sem sessão; falha em runtime não cria CSV/pendência/histórico nem notificação final e informa o erro; apenas uma sessão ativa.
- Notificação inicial “Sessão iniciada” com som padrão/vibração leve; persistente “Sessão ativa · X min” com minutos arredondados para baixo, atualizada ao menos por minuto, sem botões; “Bloco de N min concluído” nos múltiplos do intervalo salvo no início; notificação final “Sessão registrada: X min” só para ≥ 60 s, com som padrão; notificações negadas não impedem a sessão nem o registro.
- Sair para a tela inicial, abrir outro app ou bloquear a tela encerra a sessão (notificação final em até 5 s, conforme critério de sucesso) e calcula a duração real; < 60 s descarta sem CSV/final; ≥ 60 s gera uma linha válida no CSV com `appLabel`, `customName` (ou vazio), `inicio`/`fim` UTC com milissegundos e duração inteira, sem URI/nome de arquivo/`PastimeId`.
- O pacote monitorado é o `targetPackage` capturado no início, inclusive com dois passatempos do mesmo app; o intervalo vigente é o da sessão iniciada após salvar; o CSV continua com o schema atual.
- Verificação visual da Início nos estados aplicáveis e das notificações do sistema; roteiro `docs/testes/marco-01.md` conferido/atualizado; gate rápido e gate completo verdes; validação humana aguardada antes da integração.

**Testes automatizados esperados:** unitários da máquina de estados/cálculo de duração/arredondamento de minutos/agendamento de blocos/descarte < 60 s, captura de snapshot, ordem sessão-antes-de-abrir, cancelamento em falha de launcher/intent, flags/pacote e construtores de notificação; instrumentados no emulador API 36 para serviço em primeiro plano, notificações inicial/persistente/bloco/final (textos, canais, sem botões), tela desligada, troca de app/tela inicial, abertura normal e `ACTION_VIEW` na fixture conferindo URI/MIME/grant, app desativado/desinstalado, arquivo inválido/permissão revogada, CSV e sessão única; ponta a ponta com fixture para descarte e registro, incluindo nome com vírgula/aspas; Compose da Início/erro/diálogo; medição de abertura no emulador (RNF-04); regressão das etapas anteriores e, quando existir, `docs/testes/regressao.md`.

**Capacidades necessárias:** emulador API 36 com fixture(s) instalados, `adb` (`appops`, `pm grant`, `input`, `screencap`, `logcat`, `dumpsys notification`, `cmd package`), scripts `scripts/android/`, modelo com capacidade de ver imagens para a Início/notificações e aparelho Samsung real com ReadEra e arquivos sintéticos para o roteiro humano.

**Marco:** **é marco.** Roteiro humano em `docs/testes/marco-01.md` (atualizado nesta fase para a nova lista, gerenciamento de passatempos, arquivo vinculado e execução no ReadEra).

#### Etapa 07 — Checkpoint, recuperação e pendências

**Objetivo e requisitos cobertos:** implementar a persistência confiável da sessão em arquivos JSON individuais em `filesDir/session-store/<inicio>.json` com escrita atômica; checkpoint inicial e atualização a cada minuto completo na mesma rotina da notificação persistente; conversão para `estado=pendente` ao encerrar com ≥ 60 s e remoção após gravação confirmada no CSV; descarte/remoção abaixo de 60 s; recuperação de arquivo `estado=ativa` órfão ao abrir o app ou recuperar o serviço usando `ultimoCheckpointEm` como `fim` e duração em múltiplos de 60 s (ou descarte < 60 s); fila de pendências válidas em ordem crescente de `inicio` antes da sessão atual; se uma pendência válida antiga falhar, a sessão atual também permanece pendente; quarentena de arquivo inválido/corrompido; retentativas ao abrir o Retome, ao iniciar nova sessão e por “Tentar novamente”; notificação “Não foi possível registrar a sessão” e cartão inline em Configurações com contagem e ações “Tentar novamente”/“Escolher outra pasta”, sem popups e sem bloquear novas sessões; pendências não aparecem no Histórico nem na exportação. Requisitos: RF-15, RF-16, complemento de RF-06/RF-07/RF-08/RF-10, RNF-02, RNF-05 e RNF-08.

**Dependências e riscos:** depende das Etapas 05 e 06. Riscos: atomicidade e concorrência de escrita no diretório interno; processo encerrado no meio da atualização; ordem por `inicio`; arquivos corrompidos; mudança manual de relógio; isolamento de falhas por arquivo; notificação de falha; cartão inline em Configurações sem afetar navegação/sessão.

**Critérios de aceite e definição de pronto:**
- Cada sessão ativa tem seu próprio JSON atômico e existe no máximo um `estado=ativa`; checkpoint inicial e atualização por minuto completo funcionam junto à notificação persistente; encerramento normal vira pendente e só é removido após CSV confirmado; sessão < 60 s é removida sem resíduo; sessão ativa órfã é recuperada até o último checkpoint (múltiplo de 60 s) ou descartada, sem duplicar linha.
- Pendências válidas são gravadas por `inicio` crescente; falha em pendência anterior impede anexar a mais nova; arquivos inválidos vão para quarentena e não bloqueiam os demais; retentativas ocorrem ao abrir o app, iniciar nova sessão e tocar “Tentar novamente”.
- Falha de escrita mantém a sessão completa pendente, publica “Não foi possível registrar a sessão” com som padrão e mostra o cartão inline em Configurações com quantidade, “Tentar novamente” e “Escolher outra pasta”; nenhuma pendência aparece no Histórico/exportação; novas sessões continuam permitidas sem popup.
- Verificação visual do cartão inline de pendências e das seções de Configurações em claro/escuro, 360–430 dp; gate rápido e gate completo verdes.

**Testes automatizados esperados:** unitários de `SessionStore`/diretório temporário/relógio-ID injetados/gravador fake para escrita atômica, checkpoint, encerramento, descarte, recuperação, ordem, bloqueio por pendência anterior, quarentena e remoção após sucesso; concorrência/serialização e falhas injetadas de gravação; retentativas e notificação de falha; ViewModel/Compose do cartão inline em Configurações; instrumentados de recuperação após encerramento/recriação de processo, encerramento normal, retentativa manual, notificação de falha e nova sessão com pendências; verificação de exclusão de pendências do Histórico/exportação; regressão das etapas anteriores e, quando existir, `docs/testes/regressao.md`.

**Capacidades necessárias:** emulador API 36, `adb` e scripts `scripts/android/` (inclusive encerrar/recriar processo), armazenamento temporário/relógio injetável nos testes, modelo com capacidade de ver imagens, imagens `07-configuracoes-padrao-*` e contrato textual dos estados de erro.

**Marco:** não é marco (a regressão de recuperação/pendências integra o Marco 02).

#### Etapa 08 — Acabamento visual, acessibilidade, regressão e validação final (Marco 02)

**Objetivo e requisitos cobertos:** fechar o ciclo com revisão de interface/acessibilidade, cobertura de regressão e evidência de testes. Revisar textos pt-BR, temas claro/escuro, larguras de 360–430 dp, fonte ampliada, alvos de toque, contraste, foco visível, semântica de acessibilidade, redução de movimento e ilustrações do Caco (incluindo substituição de placeholder quando houver arte final autorizada); completar testes de regressão de migração, lista vazia/bloqueada, múltiplos passatempos do mesmo app, troca/desvínculo/liberação de permissões, MIME genérico, app desinstalado/desativado, arquivo movido/apagado, limite de permissões, abertura com fixture e falhas de abertura; conferir/atualizar `docs/testes/marco-02.md` e registrar o resultado manual do ReadEra com EPUB/MOBI/PDF. Requisitos: RF-01 a RF-20 (regressão final), RF-09/RF-10 (revisão final), RNF-01 a RNF-08 (validação final, com ênfase em RNF-02 e RNF-07).

**Dependências e riscos:** depende das Etapas 02–07. Riscos: lacunas visuais/de acessibilidade em estados sem imagem; divergências entre texto e imagem; flakiness de testes instrumentados; comportamento real do ReadEra (importar/duplicar) e do Samsung; limites de permissões persistentes; regressões de integração entre telas/CSV/sessão; pendência de validação humana bloquear a integração.

**Critérios de aceite e definição de pronto:**
- Todas as telas e estados de `docs/02-interfaces.md` e das imagens `01`, `05`, `06`, `07`, `08`, `09`, `10`, `11`, `12` em claro/escuro, 360–430 dp, com fonte ampliada, sem cortes/reticências em ações/status, alvos de toque ≥ 48 dp, contraste legível, foco e semântica corretos, movimento reduzido respeitado.
- Suíte completa (unitária e instrumentada) passa, incluindo migração/idempotência, múltiplos passatempos do mesmo app, MIME genérico/desconhecido, permissões persistentes (URI compartilhada, órfã, pasta do CSV preservada), app desinstalado/desativado, arquivo inválido/permissão revogada, abertura com fixture e falha de abertura, recuperação/pendências, CSV/Histórico/exportação e sessão/notificações.
- `docs/testes/marco-02.md` atualizado refletindo o build da etapa e a regressão dos fluxos críticos; resultado do ReadEra real com EPUB/MOBI/PDF e comportamento observado (abrir na leitura ou importar/duplicar) registrado na tabela do roteiro; validação humana aguardada antes da integração; nenhuma verificação removida ou enfraquecida.
- Gate rápido e gate completo verdes; verificação visual de todas as telas/estados aplicáveis feita por agente com modelo com visão de imagens; sem segredos, dados reais, URI/nome de arquivo real ou `sessoes.csv` versionados.

**Testes automatizados esperados:** suíte completa de unitários e instrumentados; regressão dos fluxos críticos dos roteiros `marco-01.md`/`marco-02.md` (e de `docs/testes/regressao.md` quando existir); testes adicionais de migração sem/com sinais, mesmo app/duplicados, MIME desconhecido/genérico, troca/desvínculo/remoção com URI compartilhada e preservação do CSV, app indisponível, arquivo movido/revogado, limite/órfãs, recuperação/pendências e exportação; Compose de semântica/acessibilidade em todas as telas; capturas comparativas finais em claro/escuro e 360–430 dp.

**Capacidades necessárias:** emulador API 36 com DocumentsUI e fixture(s), `adb` e scripts `scripts/android/` (`screencap`, `uiautomator`, `input`, `logcat`, `pm`, `appops`, `dumpsys uri_grants`), modelo com capacidade de ver imagens e todas as imagens de `docs/design/telas/`; aparelho Samsung real com Android 16, ReadEra e arquivos sintéticos EPUB/MOBI/PDF para o roteiro humano.

**Marco:** **é marco e última etapa do ciclo.** Roteiro humano em `docs/testes/marco-02.md` (atualizado nesta fase com regressão completa, recuperação/pendências, Histórico/exportação, acessibilidade e validação do arquivo vinculado no ReadEra).

### Cobertura dos requisitos do Ciclo 01

| Requisito | Etapas |
|---|---|
| RF-01 | 02 (navegação), 04 (UI), 05 (navegação Histórico), 06 (execução), 08 (regressão) |
| RF-02 | 03 (intents/launcher), 04 (catálogo/identidade), 06 (execução), 08 |
| RF-03, RF-04, RF-05 | 06, 08 |
| RF-06, RF-07 | 06, 07, 08 |
| RF-08 | 05, 06, 07, 08 |
| RF-09, RF-10 | 05, 08 |
| RF-11 | 02 (intervalo/permissões/Boas-vindas), 05 (pasta e conflito), 07 (erro de escrita), 08 |
| RF-12 | 02, 04, 06, 08 |
| RF-13 | 06, 08 |
| RF-14 | 03 (regras), 04 (formulário), 06 (snapshot), 08 |
| RF-15 | 07, 08 |
| RF-16 | 07, 08 |
| RF-17 | 03 (modelo), 04 (gerenciamento), 08 |
| RF-18 | 03 (catálogo/disponibilidade), 04 (ícone/estados), 06 (revalidação/erro), 08 |
| RF-19 | 03 (integrações), 04 (vínculo), 06 (abertura/grant), 08 |
| RF-20 | 02 (preferências legadas preservadas), 03 (migração), 04 (exibição), 05 (CSV/agrupamento), 08 |
| RNF-01 | 02 a 08 |
| RNF-02 | 02, 03, 04, 05, 06, 07, 08 |
| RNF-03 | 02 a 08 |
| RNF-04 | 06 (emulador + Marco 01) e 08 (regressão) |
| RNF-05 | 05, 06, 07, 08 |
| RNF-06 | 02, 03, 04, 05, 06, 08 |
| RNF-07 | 02, 04, 05, 07, 08 |
| RNF-08 | 02 a 08 (gates em todas as etapas) |
