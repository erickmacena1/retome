# Etapa 06 — Histórico, exportação e acabamento (Marco 02)

Esta é a Etapa 06. Execute somente esta etapa, em sessão nova. Leia, nesta ordem: `AGENTS.md`, `PROGRESS.md`, as instruções compartilhadas referenciadas no `AGENTS.md`, a seção "Etapa 06 — Histórico, exportação e acabamento (Marco 02)" de `docs/06-plano-de-etapas.md`, as seções "3. Histórico", "4. Configurações", "5. Notificações e telas do sistema (não desenhadas)", "Premissas de design", "Índice de imagens de telas" e "Cobertura, verificações e observações" de `docs/02-interfaces.md`, os componentes 1 a 4 e 6 e os fluxos 6 e 8 de `docs/03-arquitetura.md`, `docs/05-qualidade-e-testes.md` e o roteiro `docs/testes/marco-02.md`. Consulte só se precisar: `docs/01-especificacao.md` e `docs/04-tecnologias.md`.

Imagens de referência em `docs/design/telas/`: `05-historico-vazio-claro-360x800.png`, `05-historico-vazio-escuro-360x800.png`, `06-historico-dados-claro-360x800.png`, `06-historico-dados-escuro-360x800.png`; para o acabamento final, use também `01` a `07` em claro e escuro.

## Capacidades necessárias e pré-checagem

- Emulador Android API 36 com KVM, scripts `adb` em `scripts/android/`, `FileProvider` e folha de compartilhamento do sistema Android, e modelo com capacidade de ver imagens.
- O roteiro humano do Marco 02 será validado por Erick em aparelho Samsung real com ReadEra; o agente não substitui essa validação.
- Execute a pré-checagem de capacidades de `.agents/instrucoes/execucao-e-verificacao.md` antes de qualquer alteração.

## Objetivo

Implementar a tela de Histórico com períodos correntes Dia/Semana/Mês, exportação do CSV via folha de compartilhamento, e concluir o acabamento visual e de acessibilidade de todas as telas nas larguras de 360–430 dp e temas claro/escuro.

## Requisitos cobertos

- RF-09, RF-10, RF-08 (leitura), RF-11/RF-14 (exibição no histórico), RF-01 (navegação), RNF-01, RNF-02, RNF-03, RNF-07; regressão dos RF-01 a RF-16.

## Escopo

- Histórico lendo o CSV atual ao entrar/retomar, com estados carregando, vazio, erro de leitura e com dados; filtro segmentado Dia/Semana/Mês apenas do período corrente no fuso local (Dia = hoje, Semana = segunda a domingo corrente, Mês = mês corrente); alternar período não relê o CSV.
- Cartão de resumo com total e quantidade de sessões; seção “Por atividade” agrupada por `(aplicativo, atividade)` gravados em cada linha, com nome exibido e app secundário; lista de sessões agrupada por dia com horário local, nome exibido e duração; totais e durações em minutos inteiros arredondados para baixo; sessões < 60 s não aparecem; linhas inválidas ignoradas com aviso não bloqueante quando aplicável.
- “Exportar” visível e desabilitado em carregando/vazio/erro, habilitado só com dados; copiar o CSV atual para o cache do app e compartilhar via `FileProvider` + `Intent.ACTION_SEND` com permissão temporária de leitura; cancelar o compartilhamento não altera o CSV.
- Estados de erro com “Tentar novamente” e “Abrir Configurações”; estado vazio com Caco, texto e “Ir para o Início”; acessibilidade e responsividade finais das telas existentes (alvos de toque, contraste, escala de fonte, rótulos, redução de movimento) em 360–430 dp, tema claro/escuro.
- Testes unitários de períodos no fuso local, viradas de dia/semana/mês, filtragem, agrupamento por atividade, nomes antigos preservados, somas, arredondamento e formatação; testes do parser com linhas inválidas e < 60; testes Compose dos quatro estados, filtro, erro e Exportar; testes instrumentados de leitura, cópia para cache e compartilhamento via `FileProvider`; capturas de tela comparadas com as referências e o contrato textual.

## Fora de escopo

- Navegação para períodos passados, gráficos, sincronização/mesclagem de CSV, backend, internet, login ou leitura de conteúdo de qualquer app.
- Novos passatempos, alteração do schema do CSV, remoção/desativação de testes ou gates.

## Critérios de aceite e definição de pronto

- Histórico mostra carregando, vazio, erro e dados conforme `docs/02-interfaces.md`; “Exportar” só habilita com dados.
- Dia, Semana e Mês respeitam o calendário local e a virada de período; totais, quantidades, agrupamentos, nomes antigos, horários e durações conferem com as linhas do CSV do período.
- Exportar compartilha o mesmo conteúdo do `sessoes.csv` atual pela folha do Android, com permissão temporária de leitura e sem copiar dados para fora do cache do app; cancelar não altera o CSV.
- Revisão final de acessibilidade e responsividade em 360–430 dp e tema claro/escuro; nenhuma divergência não justificada em relação ao contrato textual e às referências visuais.
- Testes previstos na seção "Testes automatizados esperados" de `docs/06-plano-de-etapas.md` implementados e verdes; regressão dos fluxos principais de sessão e recuperação verificada.
- Gate rápido e gate completo verdes; verificação visual de todas as telas/estados aplicáveis; roteiro `docs/testes/marco-02.md` conferido/atualizado; validação humana aguardada.

## Método

Apresente um plano curto e aguarde meu OK. Escreva testes, implemente em commits pequenos, rode os quality gates e a verificação visual quando houver interface. Siga `.agents/instrucoes/execucao-e-verificacao.md`.

## Regras

- O texto de `docs/02-interfaces.md` é o contrato e as imagens são referência visual; se divergirem, pergunte antes de decidir.
- Não copie o CSV para lugar nenhum fora do cache do app; use `FileProvider` com permissão temporária de leitura.
- Logs e relatórios não devem conter nomes reais de atividade nem linhas reais do CSV; use dados sintéticos nas capturas e testes.
- Se for marco, o PR pode ficar verde, mas a integração aguarda minha validação do roteiro; não altere `docs/testes/marco-02.md` para remover ou enfraquecer verificações.

## Git e entrega

- **Branch:** `etapa-06` conforme o fluxo.
- Siga `.agents/instrucoes/git-e-entrega.md` e o `AGENTS.md` para branch, PR, checks obrigatórios, integração, tags e issues; se eu indicar uma issue, leia-a e referencie-a em commits/PR/relatório (`Closes #N` ou `Refs #N`).
- Se for marco: confira e atualize `docs/testes/marco-02.md` (sem remover verificações, registrando o commit a testar), informe no relatório o que mudou e pare para minha validação; o PR pode ficar verde, mas a integração aguarda meu "aprovado".
- Se for a última etapa/marco do ciclo: informe que o desenvolvimento terminou e que o próximo passo é invocar a skill `fechamento` em sessão nova.

## Entrega

- Atualize `PROGRESS.md` e `docs/historico.md`.
- Entregue o relatório curto definido em `.agents/instrucoes/agentes-e-relatorios.md` (o que foi feito, status dos gates, verificação visual feita ou não feita e o motivo, decisões que pedem minha aprovação, hash do commit, pendências; sem listar arquivos).
