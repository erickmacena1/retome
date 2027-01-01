# Etapa 06a — Ajustes do Marco 01 (issue #11)

> Ajuste derivado de `docs/prompts/etapa-06.md` após a reprovação do Marco 01 na validação humana (issue #11). Roda em sessão nova, na mesma branch `etapa-06`, sem alterar o plano de etapas.

Execute somente este ajuste, em sessão nova. Leia, nesta ordem: `AGENTS.md`, `PROGRESS.md`, as instruções compartilhadas referenciadas no `AGENTS.md`, a issue #11 do GitHub (`gh api repos/{owner}/{repo}/issues/11` e comentários, pois `gh issue view` falha pela depreciação de Projects classic), `docs/prompts/etapa-06.md`, `docs/01-especificacao.md` (RF-01, RF-04, RF-10, RF-11, RF-14, RNF-01 e RNF-07), `docs/02-interfaces.md` (Tema, cartões de passatempo e Início, seção 4 — Nome, seção 6 — Histórico, seção 7 — Configurações/APARÊNCIA e premissas de design), `docs/03-arquitetura.md` (apresentação, regras do passatempo, histórico, preferências e fluxos), `docs/adr/007-ajustes-marco-01.md`, `docs/05-qualidade-e-testes.md` (deltas do ajuste do Marco 01) e `docs/testes/marco-01.md`. Consulte só se precisar: `docs/01-especificacao.md` completa, `docs/04-tecnologias.md` e `docs/ddd.md`.

Imagens `07`, `08`, `10` e `12` em `docs/design/telas/` são referências anteriores aos ajustes; para “APARÊNCIA”, centralização vertical/cartão no rodapé, contador “N/60” e toque longo, vale o contrato textual de `docs/02-interfaces.md`. Não há nova rodada de design.

## Capacidades necessárias e pré-checagem

- Emulador Android API 36 com KVM, fixture(s) instalados (`./scripts/android/instalar-fixture.sh`), scripts `adb` em `scripts/android/` (`appops-set.sh`, `pm-grant.sh`, `input.sh`, `screencap.sh`, `uiautomator-dump.sh`, `logcat.sh`), `dumpsys notification`/`cmd package` e capturas sequenciais ou `adb shell screenrecord` para conferir o flicker.
- O roteiro humano do Marco 01 será revalidado por Erick em aparelho Samsung real com ReadEra e arquivos sintéticos EPUB/MOBI/PDF; o agente não substitui essa validação.
- Execute a pré-checagem de capacidades de `.agents/instrucoes/execucao-e-verificacao.md` antes de qualquer alteração.

## Objetivo

Aplicar os ajustes aprovados no Marco 01 (issue #11) sem quebrar o que já funciona:

- **Configurações sem flicker:** eliminar a transição/flicker ao abrir Configurações; se a causa for animação, removê-la ou estabilizá-la, respeitando a opção de reduzir movimento.
- **Vibração da notificação inicial:** corrigir o canal/notificação para a notificação “Sessão iniciada” usar som padrão do sistema e vibração leve, sem alterar as demais notificações; validar no emulador o canal e a notificação e registrar que a prova física de vibração depende do aparelho real.
- **Aparência:** persistir em `aparencia` (`sistema` padrão, `claro` ou `escuro`) no DataStore Preferences; adicionar a seção “APARÊNCIA” em Configurações com o controle segmentado “Sistema | Claro | Escuro”; aplicar a escolha imediatamente em todo o app, inclusive ao retomar, e manter “Sistema” como padrão seguindo o Android.
- **Histórico:** abrir a tela com “Dia” selecionado por padrão em cada entrada, mantendo a alternância Dia/Semana/Mês em memória e o restante do comportamento.
- **Nome do passatempo:** ampliar o limite de 40 para 60 caracteres Unicode após trim, atualizar o contador para “N/60”, validação, testes e roteiro; nomes já salvos não precisam de migração.
- **Toque longo na Início:** o toque longo em qualquer cartão de passatempo (disponível, indisponível ou bloqueado) abre “Editar passatempo” daquele item sem iniciar sessão; expor a ação de acessibilidade “Editar [nome exibido]”. Os botões “Editar”/“Remover” da tela “Passatempos” permanecem iguais.
- **Centralização da Início:** quando a lista de cartões couber, centralizá-la verticalmente no espaço disponível entre cabeçalho/avisos e o cartão agrupado; o cartão com “Histórico” e “Configurações” fica alinhado ao rodapé acima da área segura; quando a lista rolar, alinhar pelo topo. Aplicar aos estados conforme o contrato (lista, bloqueado, vazio, carregando e erro quando aplicável).
- **Roteiro e regressão:** atualizar `docs/testes/marco-01.md` com as novas verificações (flicker, vibração, aparência, toque longo, centralização, N/60, Histórico abrindo em Dia), sem remover ou enfraquecer verificações existentes, registrando o novo commit/build a testar; manter a regressão das Etapas 02–06.

## Requisitos cobertos

- RF-01 (toque longo abre edição na Início; lista e estados), RF-04 (vibração leve e som padrão na inicial), RF-10 (Histórico abre em Dia), RF-11 (aparência Sistema/Claro/Escuro em Configurações), RF-14 (nome até 60 caracteres), RNF-01, RNF-07 e RNF-08 (gates e testes).

## Fora de escopo

- Fechar o app de destino após a notificação final: o Android 14+ não permite a apps comuns encerrar processos de outros apps, e acessibilidade, device owner, root ou `KILL_BACKGROUND_PROCESSES` ficam fora do escopo (RNF-06); não implementar. A limitação e a ideia de pesquisar o “Where is my time” ficaram registradas em `docs/ideias.md`.
- Impedir que a notificação persistente seja dispensada pelo Android (A4): deixar como está, sem ação.
- Busca/índice no “Escolher app”, popup de tempo decorrido e tela inicial mais limpa (ideias B1/B4/B5): estão em `docs/ideias.md` e não entram agora.
- Nova rodada de design ou edição das imagens/HTML em `docs/design/`; o contrato textual vale para os pontos ajustados.
- Alterar schema do CSV, o modelo/JSON de passatempos, permissões, dependências ou `docs/06-plano-de-etapas.md`; alterar textos/fluxos de permissões, gerenciamento e configuração além do descrito; remover ou enfraquecer testes/gates.

## Compatibilidade (evolução)

- Preserve as preferências existentes (intervalo, pasta do CSV, boas-vindas e passatempos), as permissões de arquivo/pasta, o CSV `aplicativo,atividade,inicio,fim,duracao_segundos`, a migração e os fluxos das Etapas 02–06.
- O valor padrão `sistema` da aparência mantém o comportamento atual para quem não escolher nada; nomes com até 40 caracteres continuam válidos no novo limite de 60.
- Testes existentes só mudam onde o requisito mudou (limite 60, contador N/60, Histórico iniciando em Dia e novos comportamentos), com justificativa no relatório e sem enfraquecer cobertura.

## Critérios de aceite e definição de pronto

- Configurações abre sem flicker perceptível; seção “APARÊNCIA” aplica Claro/Escuro/Sistema imediatamente, persiste ao reabrir o app e restaura o padrão de seguir o sistema em “Sistema”.
- A notificação inicial usa som padrão e vibração leve configurada no canal/notificação, sem alterar som/vibração de bloco e final; a verificação no aparelho real fica registrada no roteiro.
- Histórico abre com “Dia” selecionado em cada entrada; Dia/Semana/Mês continuam filtrando os dados em memória.
- O campo “Nome” aceita até 60 caracteres Unicode após trim, mostra contador “N/60” e valida o excesso sem salvar; o preenchimento pelo nome do arquivo e o desmarcar/desvincular mantêm o comportamento atual.
- Toque longo em cartão da Início disponível, indisponível e bloqueado abre “Editar passatempo” do item sem iniciar sessão, com ação de acessibilidade “Editar [nome exibido]”; toque simples e ações de Passatempos permanecem iguais.
- A lista da Início fica centralizada verticalmente quando cabe, o cartão agrupado fica no rodapé e a rolagem alinha pelo topo quando necessário; verificação visual em claro/escuro e 360–430 dp registrada, considerando as imagens antigas como referência histórica.
- Testes unitários, instrumentados e Compose novos/ajustados verdes, cobrindo aparência, vibração/canal, flicker/transição, Histórico em Dia, limite 60/N/60, toque longo/acessibilidade e centralização; regressão das etapas anteriores.
- Gate rápido e gate completo verdes; `docs/testes/marco-01.md` atualizado com o novo commit/build a testar e sem verificações removidas; validação humana aguardada antes da integração.

## Método

Apresente um plano curto e aguarde meu OK. Escreva testes, implemente em commits pequenos, rode os quality gates e a verificação visual (há interface). Siga `.agents/instrucoes/execucao-e-verificacao.md`.

## Regras

- Não saia do escopo; pergunte em caso de dúvida.
- Nunca registre URI, nome de arquivo, `customName` ou linhas reais do CSV em logs, relatórios, testes ou capturas; use dados sintéticos.
- Não adicione dependências nem permissões; não use serviço de acessibilidade, internet, telemetria nem `killBackgroundProcesses` para outros apps.
- Não edite `.agents/`, `docs/06-plano-de-etapas.md` nem `docs/design/telas|html|icones`; os documentos vivos já foram atualizados com os ajustes (RF-01, RF-04, RF-10, RF-11, RF-14, interfaces v1.3, arquitetura v1.4, ADR 007, qualidade v1.4, ideias). Se encontrar divergência entre documento e código, pergunte antes de decidir.
- Se mudar algo já documentado, edite a linha original do documento; não acrescente nota ao lado. Não altere `docs/testes/marco-01.md` para remover ou enfraquecer verificações.
- Gates, proibições, política de Git e relatório seguem as instruções compartilhadas referenciadas pelo `AGENTS.md`.

## Git e entrega

- **Branch:** `etapa-06` (mesma branch da etapa; o PR existente para `ciclo-01` pode ser atualizado). Não integre nem faça merge em `ciclo-01` antes do meu “aprovado”; não faça push em `main`.
- Siga `.agents/instrucoes/git-e-entrega.md` e o `AGENTS.md` para branch, PR (para `ciclo-01`), checks obrigatórios, integração, tags e issues; referencie a issue #11 em commits, PR e relatório (`Refs #11`).
- **É ajuste do Marco 01 (marco reprovado):** atualize `docs/testes/marco-01.md` com o commit/build a testar, informe no relatório o que mudou e pare para minha validação; o PR pode ficar verde, mas a integração aguarda meu “aprovado”.

## Entrega

- Atualize `PROGRESS.md` e `docs/historico.md`.
- Entregue o relatório curto definido em `.agents/instrucoes/agentes-e-relatorios.md` (o que foi feito, status dos gates, verificação visual feita ou não feita e o motivo, decisões que pedem minha aprovação, hash do commit, pendências, e o que mudou no roteiro `docs/testes/marco-01.md` com o commit/build a testar).
