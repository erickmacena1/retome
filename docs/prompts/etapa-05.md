# Etapa 05 — CSV, pasta configurável, Histórico e exportação

Esta é a Etapa 05 do Ciclo 01. Execute somente esta etapa, em sessão nova. Leia, nesta ordem: `AGENTS.md`, `PROGRESS.md`, as instruções compartilhadas referenciadas no `AGENTS.md`, a seção "Etapa 05 — CSV, pasta configurável, Histórico e exportação" de `docs/06-plano-de-etapas.md`, as seções "Modelo de passatempo, nome exibido e CSV", "6. Histórico", "7. Configurações", "Premissas de design", "Componentes recorrentes" e "Acessibilidade e contraste" de `docs/02-interfaces.md`, os componentes 1, 2, 4, 5 e 6, o modelo de dados e os fluxos 8–10 de `docs/03-arquitetura.md`, `docs/05-qualidade-e-testes.md` e `docs/adr/002-persistencia-local.md`. Consulte só se precisar: `docs/01-especificacao.md`, `docs/04-tecnologias.md`, `docs/adr/006-passatempos-configurados.md` e `docs/ddd.md`.

Imagens de referência em `docs/design/telas/`: `05-historico-vazio-claro-360x800.png`, `05-historico-vazio-escuro-360x800.png`, `06-historico-dados-claro-360x800.png`, `06-historico-dados-escuro-360x800.png`, `07-configuracoes-padrao-claro-360x800.png` e `07-configuracoes-padrao-escuro-360x800.png`. Estados sem imagem seguem o contrato textual.

## Capacidades necessárias e pré-checagem

- Emulador Android API 36 com KVM e DocumentsUI, scripts `adb` em `scripts/android/`, `FileProvider`/folha de compartilhamento do sistema, JDK 17/SDK 36 e modelo com capacidade de ver imagens.
- Execute a pré-checagem de capacidades de `.agents/instrucoes/execucao-e-verificacao.md` antes de qualquer alteração.

## Objetivo

Implementar o repositório de sessões em `sessoes.csv`, a escolha de pasta configurável via SAF, a seção “Pasta do CSV” em Configurações e a tela de Histórico com período corrente e exportação. A sessão que gera linhas novas no CSV e as notificações entram na Etapa 06; checkpoint/pendências ficam para a Etapa 07.

## Requisitos cobertos

- RF-08, RF-09, RF-10, RF-11 (pasta do CSV), RF-20 (compatibilidade e agrupamento), RNF-01, RNF-02, RNF-03, RNF-05, RNF-07 e RNF-08.

## Escopo

- Repositório CSV em `sessoes.csv`: cabeçalho `aplicativo,atividade,inicio,fim,duracao_segundos`, UTF-8, vírgula, escape RFC 4180, timestamps ISO 8601 UTC com milissegundos, duração inteira; `inicio` como identificador natural sem coluna `id`; `aplicativo` = rótulo do app; `atividade` = nome personalizado ou vazio; sem `PastimeId`, URI ou nome de arquivo; escrita append-only e serializada; cabeçalho criado ao criar o arquivo; leitura tolerante que ignora linhas inválidas ou com `duracao_segundos` menor que 60 e tolera arquivo vazio com cabeçalho.
- Armazenamento interno do app como padrão; seletor de pasta via `ACTION_OPEN_DOCUMENT_TREE` com permissão persistente de leitura/escrita; manipulação apenas por `ContentResolver`/documentos; Configurações exibindo a pasta atual ou “Armazenamento interno do app” e ação “Escolher pasta”/“Alterar pasta”.
- Troca de pasta: se já existir `sessoes.csv` no destino, diálogo “Já existe um sessoes.csv” somente com “Cancelar” (mantém a pasta atual) e “Substituir” (copia o arquivo atual sobre o destino, sem mesclar); cancelar o seletor não altera nada; falha de leitura/escrita/cópia mantém a pasta/configuração anterior e exibe erro inline; nenhuma configuração é atualizada antes da cópia bem-sucedida.
- Histórico: leitura do CSV atual ao entrar/retomar; estados carregando, vazio (Caco, texto, “Ir para o Início”), erro de leitura (“Tentar novamente” e “Abrir Configurações”) e com dados; top app bar com voltar, título “Histórico” e ação “Exportar” (habilitada só com dados, desabilitada em carregando/vazio/erro); segmento Dia/Semana/Mês apenas do período corrente no fuso local (Dia = hoje, Semana = segunda a domingo, Mês = mês atual); alternar período não relê o CSV; cartão de resumo com total e quantidade de sessões; seção “Por passatempo” agrupada por `(aplicativo, atividade)` gravados em cada linha, com nome exibido e app secundário quando há nome personalizado; lista de sessões agrupada por dia com horário local, nome exibido e duração; totais e durações em minutos inteiros arredondados para baixo; linhas inválidas ignoradas com aviso não bloqueante quando aplicável; sem gráficos e sem navegação a períodos passados.
- Exportação: copiar o CSV atual para um arquivo temporário no cache do app e compartilhar via `FileProvider` + `Intent.ACTION_SEND` com permissão temporária de leitura; cancelar o compartilhamento não altera o CSV; não copiar para lugar nenhum fora do cache.
- O CSV existente e os nomes gravados em sessões antigas não mudam; dois passatempos do mesmo app com o mesmo nome continuam agrupados conforme o CSV.

## Fora de escopo

- Serviço de sessão, abertura do app de destino, notificações e geração de novas linhas (Etapa 06); checkpoint, recuperação, fila de pendências, quarentena e cartão de erro de escrita (Etapa 07).
- Mesclar arquivos CSV, editar o CSV pela interface, adicionar `PastimeId`/URI/nome de arquivo ao CSV, permissões amplas de armazenamento, gráficos, sincronização, internet ou leitura de conteúdo de qualquer app.

## Compatibilidade (evolução)

- Preserve as preferências existentes de intervalo, boas-vindas e URI da pasta do CSV; a URI de árvore da pasta do CSV nunca pode ser liberada pela reconciliação de permissões de arquivos vinculados (Etapas 03/04).
- Preserve a navegação, o tema, a suíte existente e os fluxos das Etapas 02–04; a seção de pasta do CSV é adicionada em Configurações sem remover intervalo, permissões ou “Entender as permissões”.
- O formato do CSV é o mesmo da v1; sessões já gravadas permanecem íntegras e legíveis; o histórico respeita os nomes registrados em cada linha.

## Critérios de aceite e definição de pronto

- Arquivo interno criado com cabeçalho correto; escrita acrescenta linha sem reordenar; parser lê UTF-8/RFC 4180/timestamps UTC com milissegundos e ignora linhas inválidas ou com duração < 60; escrita concorrente é serializada; erros de leitura/escrita são tratados.
- Escolher pasta persiste a URI e passa a usar `sessoes.csv` na pasta; cancelar não altera; conflito oferece só “Cancelar”/“Substituir” sem mesclar; falha mantém a pasta anterior e mostra erro inline; Configurações exibe a pasta atual com ação de escolher/alterar.
- Histórico mostra os quatro estados conforme contrato; Dia/Semana/Mês respeitam calendário local e viradas; alternar período não relê; seção “Por passatempo” reflete nomes gravados e agrupamento por `(aplicativo, atividade)`; totais/quantidades conferem e duração < 60 não aparece; horários e durações formatados conforme contrato.
- “Exportar” só habilita com dados e compartilha o mesmo conteúdo do CSV via folha do Android com permissão temporária de leitura, sem alterar o CSV.
- Testes unitários de CSV, fluxo de troca de pasta com fakes, períodos/fuso local/viradas, agrupamento/somas/arredondamento e formatação; testes Compose de Configurações e Histórico; testados instrumentados com armazenamento interno e SAF/documento temporário, cópia para cache e compartilhamento via `FileProvider`; capturas em claro/escuro e 360–430 dp das telas `05`, `06` e `07` atualizada; gates rápido e completo verdes.

## Método

Apresente um plano curto e aguarde meu OK. Escreva testes, implemente em commits pequenos, rode os quality gates e a verificação visual quando houver interface. Siga `.agents/instrucoes/execucao-e-verificacao.md`.

## Regras

- O texto de `docs/02-interfaces.md` é o contrato e as imagens são referência visual; em divergência, pergunte antes de decidir. Use o rótulo “Por passatempo” e não altere o schema do CSV.
- Não copie o CSV para fora do cache do app; use `FileProvider` com permissão temporária de leitura.
- Use dados sintéticos em testes, capturas e relatórios; nunca registre linhas reais do CSV, URI, nome de arquivo ou nomes reais de apps/passatempos em logs.
- Não altere `.agents/` nem os gates; sem permissões amplas, internet, acessibilidade ou serviço de terceiros.
- Gates, proibições, política de Git e relatório seguem as instruções compartilhadas referenciadas pelo `AGENTS.md`.

## Git e entrega

- **Branch:** `etapa-05` conforme o fluxo.
- Siga `.agents/instrucoes/git-e-entrega.md` e o `AGENTS.md` para branch, PR (para `ciclo-01` quando o fluxo de PR estiver ativo), checks obrigatórios, integração, tags e issues; se eu indicar uma issue, leia-a e referencie-a em commits/PR/relatório (`Closes #N` ou `Refs #N`).

## Entrega

- Atualize `PROGRESS.md` e `docs/historico.md`.
- Entregue o relatório curto definido em `.agents/instrucoes/agentes-e-relatorios.md` (o que foi feito, status dos gates, verificação visual feita ou não feita e o motivo, decisões que pedem minha aprovação, hash do commit, pendências; sem listar arquivos).
