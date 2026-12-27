# Etapa 04 — Telas de Início, Passatempos, formulário e escolher app

Esta é a Etapa 04 do Ciclo 01. Execute somente esta etapa, em sessão nova. Leia, nesta ordem: `AGENTS.md`, `PROGRESS.md`, as instruções compartilhadas referenciadas no `AGENTS.md`, a seção "Etapa 04 — Telas de Início, Passatempos, formulário e escolher app" de `docs/06-plano-de-etapas.md`, as seções "Modelo de passatempo, nome exibido e CSV", "2. Início", "3. Passatempos", "4. Adicionar e editar passatempo", "5. Escolher app", "8. Diálogos e estados sem imagem", "Premissas de design", "Componentes recorrentes", "Iconografia e personagem" e "Acessibilidade e contraste" de `docs/02-interfaces.md`, os componentes 1 e 2, o modelo de dados e os fluxos 1–3 de `docs/03-arquitetura.md`, `docs/05-qualidade-e-testes.md` e `docs/adr/006-passatempos-configurados.md`. Consulte só se precisar: `docs/01-especificacao.md`, `docs/04-tecnologias.md` e `docs/ddd.md`.

Imagens de referência em `docs/design/telas/`: `08-inicio-lista-claro-360x800.png`, `08-inicio-lista-escuro-360x800.png`, `09-inicio-vazio-claro-360x800.png`, `09-inicio-vazio-escuro-360x800.png`, `10-inicio-bloqueado-claro-360x800.png`, `10-inicio-bloqueado-escuro-360x800.png`, `11-passatempos-lista-claro-360x800.png`, `11-passatempos-lista-escuro-360x800.png`, `12-adicionar-passatempo-preenchido-claro-360x800.png` e `12-adicionar-passatempo-preenchido-escuro-360x800.png`. Estados sem imagem seguem o contrato textual.

## Capacidades necessárias e pré-checagem

- Emulador Android API 36 com KVM, DocumentsUI e fixture(s) instalados (`./scripts/android/instalar-fixture.sh`), scripts `adb` em `scripts/android/` (`pm-grant.sh`, `appops-set.sh`, `input.sh`, `screencap.sh`, `uiautomator-dump.sh`, `logcat.sh`) e modelo com capacidade de ver imagens.
- Execute a pré-checagem de capacidades de `.agents/instrucoes/execucao-e-verificacao.md` antes de qualquer alteração.

## Objetivo

Entregar a interface completa de lista e gerenciamento de passatempos sobre o domínio e as integrações da Etapa 03: Início nos estados lista, vazio, bloqueado por Acesso ao uso, carregando, erro de leitura das configurações e aviso de notificações; tela de Passatempos com lista/gerenciamento e estados; formulário de adicionar/editar com campo “Nome”, arquivo vinculado e validações; tela “Escolher app” e diálogos; seletor real de arquivo com permissão persistente de leitura. O toque em passatempo disponível e a abertura do app ficam para a Etapa 06; o Histórico fica como rota estrutural até a Etapa 05.

## Requisitos cobertos

- RF-01 (UI da lista, estados e navegação), RF-02 (catálogo/identidade), RF-12 (bloqueio e aviso), RF-14, RF-17, RF-18, RF-19 (UI/vínculo), RF-20 (exibição de migrado), RNF-01, RNF-02, RNF-07 e RNF-08.

## Escopo

- Início: cabeçalho com Caco + “Retome” e ação “Editar” (rótulo “Editar passatempos”) visível apenas com passatempos e leitura concluída; painel bloqueante de Acesso ao uso (pendente/negado) com “Conceder acesso” e “Entender as permissões”; aviso inline não dispensável de notificações com “Ativar”; rótulo “PASSATEMPOS”; cartões com ícone do app/fallback, nome exibido, nome do app secundário quando há nome personalizado, seta/chevron e chip de motivo; estados vazio (Caco, texto, “Adicionar passatempo”), carregando, erro de leitura com “Tentar novamente” e cartão agrupado “Histórico”/“Configurações”.
- Passatempos: top app bar com voltar e título “Passatempos”; cartões com “Editar”/“Remover”, estados vazio/carregando/erro e botão inferior “Adicionar passatempo”; remoção com confirmação “Remover passatempo?” preservando arquivo do usuário, CSV e histórico e liberando permissão de URI quando não houver outra referência.
- Formulário “Adicionar passatempo”/“Editar passatempo”: seções “Aplicativo” (obrigatório), “Nome” (opcional, apenas esse rótulo; contador N/40; trim; limite de 40 caracteres Unicode; vazio exibindo `appLabel`; duplicados permitidos), “Arquivo vinculado” (opcional; escolher/trocar/desvincular; nome em até duas linhas); ações “Cancelar”/“Salvar” na barra inferior; no modo editar, “Remover passatempo”; erros bloqueantes/avisos de arquivo conforme contrato; nome preenchido pelo arquivo sem sobrescrever digitação manual do formulário atual; reabrir/trocar atualizando o nome; desvincular limpando o nome personalizado; falha de gravação inline mantendo dados; diálogo “Descartar alterações?” ao voltar/cancelar com alterações; `Salvar` desabilitado sem app ou com erro bloqueante.
- “Escolher app”: lista de apps lançáveis instalados com rótulo/ícone, check no selecionado, estados carregando/vazio/erro e retorno imediato ao selecionar; voltar mantém o app atual.
- Diálogos e estados sem imagem de `docs/02-interfaces.md`: “Passatempo indisponível” (abre edição), “Remover passatempo?”, “Descartar alterações?” e demais validações/estados; acessibilidade, semântica, rótulos de ação e alvos de toque.
- Integrar `ACTION_OPEN_DOCUMENT` via Activity Result API, ler metadados e solicitar permissão persistente de leitura somente após arquivo válido; cancelar o seletor não altera o formulário; não copiar, ler nem apagar o arquivo.
- Não iniciar sessão nesta etapa: o toque em cartão disponível pode ficar sem efeito funcional ou indicar estado, mas não abre app de destino, não cria CSV e não cria sessão.

## Fora de escopo

- Serviço de sessão, abertura do app de destino, notificações reais, CSV de sessões, checkpoint, pendências e recuperação (Etapas 05/06/07).
- Dados reais no Histórico, pasta do CSV e exportação (Etapa 05); edição de app/arquivo fora do formulário; busca/filtro/ordenação/reordenação/duplicação/edição em massa; ações de editar/remover ou indicador de arquivo no cartão da Início; ícones predefinidos ou imagem personalizada.
- Alterar o schema do CSV ou gravar configuração de passatempo no CSV/JSON de sessão; perfis, internet, telemetria ou permissões amplas.

## Compatibilidade (evolução)

- Consuma o domínio, repositório, migração e integrações da Etapa 03 sem duplicar regras de nome/MIME/permissões na UI; preserve as preferências e a migração de dados v1 existentes.
- Mantenha rotas e temas da Etapa 02, o título “Retome”, a suíte existente e o comportamento de Boas-vindas/Configurações; o cartão agrupado “Histórico” navega para a rota estrutural até a Etapa 05.
- O CSV e os arquivos de sessão não devem ser alterados por esta etapa; remover um passatempo não apaga arquivo, CSV nem histórico.

## Critérios de aceite e definição de pronto

- Início exibe lista, vazio, bloqueado, carregando, erro de leitura e aviso de notificações conforme contrato; “Editar” só aparece com lista não vazia e leitura concluída; sem Acesso ao uso os cartões não têm setas e não iniciam; cartão com problema mostra chip e abre “Passatempo indisponível” com “Editar”; cartões agrupados navegam para Histórico e Configurações; cartão disponível não inicia sessão nesta etapa.
- Passatempos lista cartões com “Editar”/“Remover” e estados; adição/edição preservam ordem e identidade; remoção exige confirmação e preserva arquivo/CSV/histórico.
- Formulário cobre app obrigatório, campo “Nome” com contador e limite após trim, fallback `appLabel`, arquivo com nome/“Trocar”/“Desvincular”, preenchimento pelo arquivo sem sobrescrever nome manual, reabertura/troca atualizando o nome, desvínculo limpando o nome, erros bloqueantes/avisos, falha de gravação inline mantendo dados, descarte e remoção no modo editar.
- “Escolher app” lista lançáveis com check, estados e ações acessíveis; seleção atualiza o formulário; nenhum arquivo do usuário é copiado, lido ou apagado; permissão persistente solicitada apenas para arquivo válido e liberação respeita referências e pasta do CSV.
- Testes de ViewModel com fakes, Compose dos estados/diálogos/semântica e instrumentados com fixture/DocumentsUI previstos na etapa passam; capturas em claro/escuro e 360–430 dp comparadas com `08`–`12` e o contrato textual; gates rápido e completo verdes.

## Método

Apresente um plano curto e aguarde meu OK. Escreva testes, implemente em commits pequenos, rode os quality gates e a verificação visual quando houver interface. Siga `.agents/instrucoes/execucao-e-verificacao.md`.

## Regras

- Use apenas o rótulo “Nome” no campo opcional do formulário e a seção “Por passatempo” onde ela existir; não use “atividade” como termo de interface.
- O texto de `docs/02-interfaces.md` é o contrato e as imagens são referência visual; se divergirem, pergunte antes de decidir.
- Use dados 100% sintéticos em testes, capturas e relatórios; nunca registre URI, nome de arquivo, `customName` ou nomes reais de apps em logs.
- Mantenha acessibilidade, alvos de toque, contraste, foco e semântica conforme `docs/02-interfaces.md`; não altere `.agents/` nem os gates.
- Gates, proibições, política de Git e relatório seguem as instruções compartilhadas referenciadas pelo `AGENTS.md`.

## Git e entrega

- **Branch:** `etapa-04` conforme o fluxo.
- Siga `.agents/instrucoes/git-e-entrega.md` e o `AGENTS.md` para branch, PR (para `ciclo-01` quando o fluxo de PR estiver ativo), checks obrigatórios, integração, tags e issues; se eu indicar uma issue, leia-a e referencie-a em commits/PR/relatório (`Closes #N` ou `Refs #N`).

## Entrega

- Atualize `PROGRESS.md` e `docs/historico.md`.
- Entregue o relatório curto definido em `.agents/instrucoes/agentes-e-relatorios.md` (o que foi feito, status dos gates, verificação visual feita ou não feita e o motivo, decisões que pedem minha aprovação, hash do commit, pendências; sem listar arquivos).
