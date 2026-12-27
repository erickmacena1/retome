# Plano de etapas — Retome

Versão: 1.0 — 2026-12-22

Este plano divide o MVP em 6 etapas verticais. A Fase 7 (setup inicial, ferramentas F-01 a F-08, skills externas, CI, pre-commit e scripts de gate) é pré-requisito de todas as etapas. Cada etapa roda em sessão limpa, na branch `etapa-NN`, e só é declarada pronta com o gate rápido e o gate completo passando e a verificação visual aplicável concluída.

## Resumo das etapas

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

## Etapa 02 — Boas-vindas, permissões, Início e Configurações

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

## Etapa 03 — CSV e pasta configurável via SAF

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

## Etapa 04 — Sessão ativa, notificações e registro em CSV (Marco 01)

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

## Etapa 05 — Checkpoint, recuperação e pendências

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

## Etapa 06 — Histórico, exportação e acabamento (Marco 02)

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

## Cobertura dos requisitos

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

### Análise de impacto (Fase 2)

- **Requisitos afetados:** alteração de RF-01, RF-02 e RF-14; novos RF-17 a RF-20; ajustes em RF-10 (rótulo “Por passatempo”), RF-12 (bloqueio por Acesso ao uso na lista), RNF-02, RNF-04 e RNF-06. RF-03 a RF-09, RF-13, RF-15 e RF-16 permanecem em comportamento, com o pacote do passatempo capturado no início da sessão.
- **Módulos e arquivos:** manifesto (`<queries>`), catálogo Gradle e lockfiles (correção da versão compatível de `navigation-compose`), navegação e Início/edição em `ui/navigation` e `ui/screens`, domínio `domain/pastime` e `domain/session`, dados `data/preferences`, integrações `platform/package`, `platform/files` e `platform/launch`, `fixture-alvo` para testes de abertura e `docs/02`, `docs/03`, `docs/04`, `docs/05`, `docs/06` e prompts.
- **Conflitos e decisões:** sem conflito com os ADRs 001–005. A premissa v1 de passatempo único/ReadEra foi substituída pela especificação v1.3 aprovada. A extensão do DataStore para a lista de passatempos e a manutenção do CSV serão registradas em ADR 006 na Fase 4. A dependência `navigation-compose 2.10.2` é incompatível com `compileSdk 36`/AGP `9.0.1` e deve ser corrigida antes da execução, sem novo ADR.
- **Compatibilidade:** CSV e sessões já gravadas permanecem inalterados; preferências existentes (intervalo, pasta do CSV e boas-vindas) são preservadas; havendo sinal de uso/configuração antiga, a migração cria um passatempo do app antigo sem arquivo e instalação nova começa vazia. Permissões persistentes da pasta do CSV não podem ser liberadas pela reconciliação de arquivos.
- **Riscos de regressão:** início em dois toques e bloqueio por Acesso ao uso, notificações e encerramento de sessão, leitura/escrita do CSV e Histórico, Configurações (intervalo, pasta e permissões), navegação entre telas, permissões persistentes de arquivos, acessibilidade e temas claro/escuro.
