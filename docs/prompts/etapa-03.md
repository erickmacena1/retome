# Etapa 03 — CSV e pasta configurável via SAF

Esta é a Etapa 03. Execute somente esta etapa, em sessão nova. Leia, nesta ordem: `AGENTS.md`, `PROGRESS.md`, as instruções compartilhadas referenciadas no `AGENTS.md`, a seção "Etapa 03 — CSV e pasta configurável via SAF" de `docs/06-plano-de-etapas.md`, as seções "Modelo de passatempo, nome exibido e CSV", "4. Configurações" e "Premissas de design" de `docs/02-interfaces.md`, os componentes 4, 5 e 6 e o fluxo 7 de `docs/03-arquitetura.md`, e `docs/05-qualidade-e-testes.md`. Consulte só se precisar: `docs/01-especificacao.md` e `docs/04-tecnologias.md`.

Imagens de referência em `docs/design/telas/`: `07-configuracoes-padrao-claro-360x800.png` e `07-configuracoes-padrao-escuro-360x800.png`; os estados de conflito, erro e pasta escolhida seguem o contrato textual.

## Capacidades necessárias e pré-checagem

- Emulador Android API 36 com KVM e DocumentsUI, scripts `adb` em `scripts/android/` e modelo com capacidade de ver imagens.
- Execute a pré-checagem de capacidades de `.agents/instrucoes/execucao-e-verificacao.md` antes de qualquer alteração.

## Objetivo

Implementar o repositório de sessões em `sessoes.csv` e a escolha de pasta configurável via SAF, com leitura tolerante, escrita append-only, cópia em conflito e erro inline nas Configurações.

## Requisitos cobertos

- RF-08, RF-11 (pasta do CSV) e parte de RNF-02, RNF-03 e RNF-05.

## Escopo

- Arquivo `sessoes.csv` com cabeçalho `aplicativo,atividade,inicio,fim,duracao_segundos`, UTF-8, separador vírgula, escape RFC 4180, timestamps ISO 8601 UTC com milissegundos e duração inteira; escrita append-only, sem reordenar o arquivo.
- Leitura tolerante: arquivo vazio com cabeçalho, linhas inválidas ignoradas e linhas com `duracao_segundos` menor que 60 ignoradas; timestamps convertidos para o fuso local apenas na apresentação.
- Armazenamento interno do app como padrão; seletor `ACTION_OPEN_DOCUMENT_TREE` com permissão persistente; usar `ContentResolver`/documentos, sem permissões amplas de armazenamento.
- Diálogo de conflito quando já existir `sessoes.csv` no destino, com apenas “Cancelar” (mantém a pasta atual) e “Substituir” (copia o arquivo atual sobre o existente, sem mesclar); falha de cópia mantém a pasta/configuração anterior e mostra erro inline; nenhuma configuração é atualizada antes da cópia bem-sucedida.
- Seção “Pasta do CSV” em Configurações com o nome da pasta atual ou “Armazenamento interno do app” e ação de escolher/alterar; estados de conflito e erro conforme `docs/02-interfaces.md`.
- Testes unitários do codec CSV, do fluxo de troca de pasta com fakes e do conflito/cópia; testes instrumentados com armazenamento interno e documento SAF temporário no emulador; testes Compose da seção de pasta, diálogo e erro.

## Fora de escopo

- Tela de Histórico com dados e exportação (Etapa 06); serviço de sessão, abertura do app-alvo e notificações (Etapa 04); checkpoint, recuperação, pendências e quarentena (Etapa 05).
- Mesclar arquivos CSV, editar o CSV pela interface ou usar permissões amplas de armazenamento.

## Critérios de aceite e definição de pronto

- Arquivo interno é criado com cabeçalho correto; escrita acrescenta linha sem reordenar o arquivo; parser lê UTF-8, RFC 4180 e timestamps UTC e ignora linhas inválidas ou com duração menor que 60.
- Escolher pasta persiste a URI e passa a usar o `sessoes.csv` da pasta; cancelar o seletor não altera nada.
- Conflito oferece só “Cancelar” ou “Substituir”, sem mesclar; “Substituir” copia o arquivo atual sobre o destino.
- Falha de leitura/escrita/cópia mantém a pasta/configuração anterior e exibe erro inline; cancelar/voltar do diálogo mantém tudo.
- Configurações exibe a pasta atual ou “Armazenamento interno do app” com ação de escolher/alterar.
- Gate rápido e gate completo verdes; verificação visual dos estados de pasta, conflito e erro em claro/escuro registrada no relatório.

## Método

Apresente um plano curto e aguarde meu OK. Escreva testes, implemente em commits pequenos, rode os quality gates e a verificação visual quando houver interface. Siga `.agents/instrucoes/execucao-e-verificacao.md`.

## Regras

- Não implemente gravação de sessões nem histórico nesta etapa; exponha o repositório CSV pronto para as etapas seguintes.
- Não use permissões amplas de armazenamento nem internet; todo acesso à pasta escolhida passa pelo SAF.
- Não altere `.agents/` nem os gates; skills externas são apoio opcional.

## Git e entrega

- **Branch:** `etapa-03` conforme o fluxo.
- Siga `.agents/instrucoes/git-e-entrega.md` e o `AGENTS.md` para branch, PR, checks obrigatórios, integração, tags e issues; se eu indicar uma issue, leia-a e referencie-a em commits/PR/relatório (`Closes #N` ou `Refs #N`).

## Entrega

- Atualize `PROGRESS.md` e `docs/historico.md`.
- Entregue o relatório curto definido em `.agents/instrucoes/agentes-e-relatorios.md` (o que foi feito, status dos gates, verificação visual feita ou não feita e o motivo, decisões que pedem minha aprovação, hash do commit, pendências; sem listar arquivos).
