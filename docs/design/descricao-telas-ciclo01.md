# Descrição das telas — Retome (ciclo 01)

Contrato visual do ciclo 01 em modo evolução. Segue `docs/design/estilo-base.md` e `docs/design/estilo-base-ciclo01.md` para identidade, tokens, tipografia, grade, temas, componentes e acessibilidade; abaixo fica só o que é específico das telas. As 10 imagens (5 claras e 5 escuras derivadas dos HTMLs claros pela troca dos tokens e da tinta do Caco, sem mudar layout) estão em `docs/design/telas/` e os HTMLs adaptados em `docs/design/telas/html/`; as telas `01`, `05`, `06` e `07` não mudam de layout e as imagens antigas das telas que deixam de existir (`02`, `03` e `04`) foram removidas; na consolidação, o rótulo da seção em `06` foi ajustado de “Por atividade” para “Por passatempo” para refletir RF-10. Nos mockups, “Nome do app” e o ícone genérico substituem apps reais; “Meu livro”, “Meus exercícios” e “Meu livro.epub” são dados sintéticos.

## Modelo de passatempo e lista

- Vários passatempos por usuário; o mesmo app pode ter vários passatempos e nomes duplicados são permitidos; ordem de criação, sem reordenação nesta versão (premissa).
- Nome exibido: nome personalizado quando preenchido; senão, o nome do app. Com nome personalizado, o nome do app aparece como linha secundária. Nome do app e ícone são obtidos em runtime do app de destino; na V1 o ícone é sempre o do app, com fallback genérico (quadrado arredondado com glifo abstrato) quando indisponível.
- Nome personalizado: linha única, até 40 caracteres após remover espaços das pontas; vazio remove a personalização; sem bloqueio de duplicidade.
- Arquivo vinculado: no máximo um por passatempo; o Retome nunca copia, lê nem apaga o arquivo; a permissão persistente de leitura é liberada quando a URI não estiver mais referenciada por outro passatempo, nunca a permissão da pasta do CSV; CSV e Histórico não mudam de formato e sessões registradas mantêm os nomes gravados.
- Disponibilidade: derivada em runtime (app instalado/habilitado/com intent de abertura; arquivo acessível, com permissão e de tipo aceito), não persistida.
- Requisitos: RF-01, RF-02, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-02, RNF-07.

## 1. Início (alterada)

**Referências:** `08-inicio-lista-claro/escuro-360x800` (substitui a antiga tela de Início padrão, removida), `09-inicio-vazio-claro/escuro-360x800` (novo) e `10-inicio-bloqueado-claro/escuro-360x800` (substitui a antiga tela de Início bloqueado, removida). Sem imagem própria: aviso de notificações, carregando, erro de leitura das configurações e diálogos (seção 5).

**Estrutura e layout:** cabeçalho com símbolo pequeno do Caco + wordmark “Retome” e ação textual “Editar” à direita (rótulo “Editar passatempos”), visível quando há passatempos e a leitura terminou. Conteúdo rolável em coluna única: painel de alerta bloqueante de Acesso ao uso (se faltar a permissão); aviso inline de notificações (se Acesso ao uso concedido, notificações pendentes e houver ao menos um passatempo); rótulo “PASSATEMPOS”; lista de cartões de passatempo; cartão agrupado com “Histórico” (subtítulo “Sessões e totais”) e “Configurações” (subtítulo “Blocos, CSV e permissões”), como no estilo base. Saem o cartão de destaque, o rótulo “PASSATEMPO”, o chip “Blocos de N min” e o lápis de editar nome. Sem barra inferior de navegação.

**Estados e textos:**
- **Lista (08):** exemplos “Meu livro” / “Nome do app”, “Nome do app” e “Meus exercícios” / “Nome do app” com chip “Arquivo indisponível”; Acesso ao uso e notificações concedidos. Itens disponíveis têm `arrow_forward`; itens com problema têm chip de motivo + `chevron_right`. Tocar em item disponível inicia a sessão imediatamente, sem confirmação; tocar em item com problema abre “Passatempo indisponível” (seção 5).
- **Vazio (09):** sem passatempos; cabeçalho só com símbolo e “Retome” (sem “Editar”); sem rótulo, lista ou aviso. No centro, ilustração do Caco em tinta no mesmo tratamento do vazio do Histórico, título “Nenhum passatempo ainda”, corpo “Adicione um passatempo para iniciar uma sessão em dois toques.” e botão primário centralizado “Adicionar passatempo”. Abaixo, o cartão agrupado.
- **Bloqueado por Acesso ao uso (10):** no topo, painel de alerta bloqueante com chip “Acesso ao uso pendente” (tom de aviso, borda `warning`) ou “Acesso ao uso negado” (tom de erro, borda `danger`), corpo “Conceda o Acesso ao uso para iniciar a sessão. O Retome usa essa permissão para encerrar a sessão automaticamente quando você sai do passatempo.”, botão primário “Conceder acesso” e link “Entender as permissões”. Abaixo, rótulo “PASSATEMPOS” e os mesmos cartões sem setas, sem iniciar sessão e com o indicador de problema ainda visível. “Editar” permanece habilitado; o aviso de notificações não aparece.
- **Aviso de notificações (sem imagem):** aviso inline `warningTint`/`onWarningTint` acima do rótulo, ícone de sino desligado, texto “Notificações desativadas. O tempo decorrido e os avisos de bloco não serão exibidos.” e ação de texto “Ativar”; sem fechar e sem bloquear os cartões.
- **Carregando (sem imagem):** sem “Editar”, lista, rótulo, aviso ou cartão agrupado; spinner com legenda “Carregando passatempos...”.
- **Erro de leitura das configurações (sem imagem):** sem “Editar” nem lista; painel de erro com título “Não foi possível ler seus passatempos”, corpo “Não conseguimos abrir as configurações dos passatempos. Tente novamente.” e botão primário “Tentar novamente”; cartão agrupado permanece.

**Comportamentos e interações:** cartão disponível abre o app de destino (lançamento normal sem arquivo; `ACTION_VIEW` com URI, MIME, pacote e permissão de leitura com arquivo) e inicia a sessão; há apenas uma sessão ativa e não existe tela de sessão ativa. Se a abertura falhar em runtime, nenhuma sessão começa nem é registrada e aparece “Não foi possível abrir o passatempo” (seção 5). Indicadores e status de permissão são recalculados ao entrar/retomar a tela. “Editar” abre “Passatempos”; os cartões agrupados navegam para “Histórico” e “Configurações”. “Conceder acesso” abre a tela do sistema de Acesso ao uso; “Entender as permissões” abre as boas-vindas/permissões com seta de voltar e botão “Concluir” retornando à Início; “Ativar” abre a solicitação/configuração de notificações do Android. “Adicionar passatempo” no vazio abre o formulário em modo adicionar e retorna à Início atualizada. Tamanhos, foco, contraste e rótulos de acessibilidade seguem `estilo-base-ciclo01.md`.

**Requisitos atendidos:** RF-01, RF-02, RF-12, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-02, RNF-07.

## 2. Passatempos (nova)

**Referência:** `11-passatempos-lista-claro/escuro-360x800` (novo). Sem imagem própria: vazio, carregando e erro de leitura.

**Estrutura e layout:** top app bar com seta de voltar e título “Passatempos”; sem Caco. Lista vertical rolável de cartões de gestão de passatempo, com 12 dp entre eles, e rodapé fixo com botão primário “Adicionar passatempo” (52 dp), acima da área segura, com padding inferior na lista. Cada cartão traz a identificação do cartão de passatempo e as ações de texto “Editar” (`accent`) e “Remover” (`danger`), alinhadas à direita; o cartão não é acionável por inteiro.

**Estados e textos:**
- **Lista (11):** três exemplos: “Meu livro” / “Nome do app”; “Nome do app”; “Meus exercícios” / “Nome do app” com chip “Arquivo indisponível”; botão inferior mantido.
- **Vazio (sem imagem):** sem Caco; título “Nenhum passatempo configurado”, corpo “Adicione um passatempo para começar.” e botão inferior “Adicionar passatempo”; seta de voltar mantida.
- **Carregando (sem imagem):** spinner e legenda “Carregando passatempos...”; sem lista e sem botão inferior.
- **Erro (sem imagem):** painel com título “Não foi possível ler seus passatempos”, corpo “Não conseguimos abrir as configurações dos passatempos. Tente novamente.” e botão primário “Tentar novamente”; sem lista e sem botão inferior.

**Comportamentos e interações:** “Editar” abre “Editar passatempo” com origem “Passatempos”; “Remover” abre “Remover passatempo?” (seção 5) e, confirmado, remove o cartão e permanece em “Passatempos” atualizada (vazio se era o último), sem apagar arquivo, CSV ou histórico e liberando a permissão persistente da URI quando não houver outra referência. “Adicionar passatempo” abre o formulário em modo adicionar e retorna para “Passatempos” atualizada; a seta de voltar retorna à Início atualizada. Lista rolável e legível por leitor de tela; rótulos “Editar [nome exibido]” e “Remover [nome exibido]”.

**Requisitos atendidos:** RF-01, RF-17, RF-18, RF-19, RNF-01, RNF-07.

## 3. Adicionar/editar passatempo (novo)

**Referência:** `12-adicionar-passatempo-preenchido-claro/escuro-360x800` (novo, modo adicionar preenchido). Sem imagem própria: modo editar, formulário vazio, validações de arquivo e app/arquivo indisponível.

**Estrutura e layout:** top app bar com seta de voltar e título “Adicionar passatempo” ou “Editar passatempo”; sem Caco. Conteúdo rolável com seções “Aplicativo” (etiqueta “OBRIGATÓRIO”), “Nome” e “Arquivo vinculado” (etiquetas “OPCIONAL”), usando os componentes de formulário e arquivo de `estilo-base-ciclo01.md`. Barra inferior fixa com “Cancelar” (secundário) e “Salvar” (primário), lado a lado, 52 dp, acima da área segura e do teclado. No modo editar, ação de texto “Remover passatempo” com ícone de lixeira em `danger` ao fim do conteúdo rolável. Sem teclado nos mockups.

**Campos e estados:**
- **Aplicativo:** cartão de seleção; vazio com ícone genérico, “Escolher app” e apoio “Escolha um app para continuar.”; selecionado com ícone e nome do app; tocar abre “Escolher app” (seção 4) e permite trocar. No modo editar com app indisponível, o nome continua visível e surge apoio em `dangerTint`/`onDangerTint`: título “App indisponível” e corpo “O app deste passatempo não está instalado, está desativado ou não pode ser aberto. Escolha outro app ou remova o passatempo.”; o campo continua tocável.
- **Nome:** campo de texto de linha única; apoio “Se ficar em branco, mostramos o nome do app.” à esquerda e contador “N/40” à direita; limite de 40 caracteres após remover espaços das pontas; vazio volta ao nome do app.
- **Arquivo vinculado — sem arquivo:** cartão com ícone de clipe, “Nenhum arquivo vinculado” e ação “Escolher arquivo”; tocar abre o seletor de arquivos do Android (`ACTION_OPEN_DOCUMENT`, tela do sistema não redesenhada); cancelar não altera o formulário.
- **Arquivo vinculado — selecionado:** nome do arquivo (ex.: “Meu livro.epub”) em até duas linhas e ações “Trocar” e “Desvincular”. Ao selecionar/trocar, preencher “Nome” com o nome do arquivo sem a extensão final (ex.: “Meu livro”), sem sobrescrever texto digitado manualmente no formulário atual; a origem do nome não é persistida, então trocar o arquivo em uma edição posterior também atualiza o nome. “Desvincular” limpa o nome personalizado e volta ao nome do app.
- **Erros e avisos de arquivo:** tipo não aceito — erro `dangerTint` “Tipo de arquivo não aceito” / “O app escolhido não abre este tipo de arquivo. Troque o arquivo ou desvincule para salvar.” (não salva vínculo; bloqueia “Salvar”); tipo desconhecido — aviso `warningTint` “Tipo de arquivo desconhecido” / “Não foi possível identificar o tipo deste arquivo. Você pode salvar, mas o app escolhido pode não abri-lo.” (permite salvar); provedor sem permissão persistente — erro “Sem permissão para o arquivo” / “Não foi possível manter o acesso a este arquivo. Escolha outro arquivo.” (não salva vínculo; bloqueia “Salvar”); no modo editar com arquivo indisponível — erro “Arquivo indisponível” / “O arquivo vinculado foi movido, apagado ou está sem permissão de leitura. Troque o arquivo ou desvincule.” (o vínculo inválido não é mantido ao salvar).

**Validação, salvar e remover:** “Salvar” fica desabilitado sem app ou com erro bloqueante de arquivo (tipo não aceito ou provedor sem permissão persistente); não bloqueia por nome vazio, duplicado ou tipo desconhecido. Ao salvar, aplica o nome sem espaços nas pontas, persiste o passatempo e o vínculo válido, solicita a permissão persistente de leitura quando houver arquivo (sem copiar nem ler o conteúdo e sem afetar a pasta do CSV) e retorna à origem atualizada: Início (vazio ou diálogo de indisponibilidade) ou Passatempos (“Editar”/“Adicionar passatempo”). No modo editar, “Remover passatempo” abre “Remover passatempo?” e, confirmado, remove e retorna à origem atualizada, preservando arquivo, CSV e histórico. Voltar ou “Cancelar” com alterações não salvas abre “Descartar alterações?”; sem alterações, volta direto.

**Requisitos atendidos:** RF-01, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-02, RNF-07.

## 4. Escolher app (nova, sem imagem gerada)

**Estrutura e layout:** top app bar com seta de voltar e título “Escolher app”; sem Caco. Lista vertical rolável de apps lançáveis instalados, em linhas de “Escolher app” definidas em `estilo-base-ciclo01.md`, com check no app selecionado (sem seta). Sem busca nesta versão.

**Estados e textos:** carregando com spinner e “Carregando apps...”; vazio com “Nenhum app disponível” / “Não encontramos apps que possam ser abertos pelo Retome.”; erro em painel `dangerTint` com “Não foi possível listar os apps” / “Não conseguimos ler os apps instalados. Tente novamente.” e botão “Tentar novamente”.

**Comportamentos e interações:** só apps lançáveis instalados; tocar seleciona e retorna imediatamente ao formulário com nome e pacote do app; tocar no já selecionado apenas retorna; voltar sem escolher mantém o app atual; o item atual anuncia “Selecionado”.

**Requisitos atendidos:** RF-02, RF-17, RF-18, RNF-01, RNF-07.

## 5. Diálogos e estados sem imagem

Diálogos seguem o componente Dialog do estilo base; a ação destrutiva é preenchida em `danger`/`onDanger`.

- **Passatempo indisponível:** título “Passatempo indisponível”; corpo conforme o motivo: app — “O app deste passatempo não está instalado, está desativado ou não pode ser aberto.”; arquivo — “O arquivo vinculado foi movido, apagado ou está sem permissão de leitura.”; tipo — “O app escolhido não aceita o tipo deste arquivo.”; ações “Cancelar” (texto) e “Editar” (primário). Abre ao tocar em cartão com problema na Início; “Editar” abre “Editar passatempo” com origem na Início; “Cancelar” fecha sem sessão.
- **Não foi possível abrir o passatempo:** título “Não foi possível abrir o passatempo”; corpo “O app ou o arquivo não pôde ser aberto. Verifique o passatempo ou tente novamente.”; ações “Cancelar” e “Editar”. Abre em falha de abertura em runtime; nenhuma sessão começa ou é registrada; a disponibilidade é recalculada ao fechar.
- **Remover passatempo?:** título “Remover passatempo?”; corpo “O passatempo será removido da lista. O arquivo do usuário, o CSV e o histórico de sessões não serão apagados.”; ações “Cancelar” e “Remover” (destrutivo). Confirma a remoção descrita em “Passatempos”/formulário; cancelar mantém tudo.
- **Descartar alterações?:** título “Descartar alterações?”; corpo “As alterações não salvas serão perdidas.”; ações “Continuar editando” e “Descartar” (destrutivo). “Descartar” volta à origem sem salvar.
- **Demais estados sem imagem:** validações e permissões do formulário (seção 3), aviso de notificações e bloqueio/erro da Início (seção 1) e estados de “Escolher app” (seção 4), sempre com ícone + texto, sem depender só de cor.

**Requisitos atendidos:** RF-02, RF-12, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-02, RNF-07.

## Imagens de referência do ciclo 01

| Tela/estado | Arquivos claro e escuro (em `docs/design/telas/`) | Relação com o ciclo anterior | Requisitos atendidos |
|---|---|---|---|
| Início — lista | `08-inicio-lista-claro-360x800.png` e `08-inicio-lista-escuro-360x800.png` | substituem a antiga tela de Início padrão (removida) | RF-01, RF-02, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-07 |
| Início — vazio | `09-inicio-vazio-claro-360x800.png` e `09-inicio-vazio-escuro-360x800.png` | novos | RF-01, RF-17, RNF-01, RNF-07 |
| Início — bloqueado | `10-inicio-bloqueado-claro-360x800.png` e `10-inicio-bloqueado-escuro-360x800.png` | substituem a antiga tela de Início bloqueado (removida) | RF-01, RF-12, RF-17, RF-18, RNF-01, RNF-07 |
| Passatempos — lista | `11-passatempos-lista-claro-360x800.png` e `11-passatempos-lista-escuro-360x800.png` | novos | RF-01, RF-17, RF-18, RF-19, RNF-01, RNF-07 |
| Adicionar passatempo — preenchido | `12-adicionar-passatempo-preenchido-claro-360x800.png` e `12-adicionar-passatempo-preenchido-escuro-360x800.png` | novos | RF-01, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-07 |

As antigas imagens de Início padrão, Início bloqueado e Início — editar nome foram removidas de `docs/design/telas/` e `docs/design/telas/html/`. As versões escuras são derivadas dos HTMLs claros; os estados sem imagem própria (vazio/carregando/erro de Passatempos, “Editar passatempo”, “Escolher app”, diálogos, aviso de notificações, carregando/erro da Início e validações de arquivo) são definidos só em texto e por tokens.

## Lacunas nos requisitos

> Todas as suposições abaixo foram incorporadas ao contrato em `docs/02-interfaces.md` v1.2 (2026-12-27); este registro permanece como origem do design.

- **Ordem dos passatempos:** não definida; o design assume ordem de criação, sem reordenação.
- **Erro de abertura em runtime:** mensagem e fluxo não definidos; o design assume o diálogo “Não foi possível abrir o passatempo” com “Cancelar” e “Editar”, sem sessão nem registro.
- **Salvar com erro bloqueante de arquivo:** em vez de salvar o passatempo sem o vínculo, o design assume manter “Salvar” desabilitado até trocar ou desvincular o arquivo; confirmar.
- **Textos de estados não previstos:** mensagens de vazio, carregando, erro de leitura das configurações, rótulos de problema, painel de bloqueio, validações e diálogos foram propostos pelo design.
- **Visibilidade de “Editar” na Início:** assumida só com passatempos e leitura concluída (oculta em vazio, carregando e erro).
- **Boas-vindas abertas pela Início:** assumido que ganham seta de voltar e botão “Concluir” retornando à Início quando abertas por “Entender as permissões”.
- **Falha ao salvar a configuração do passatempo:** comportamento não definido nem desenhado neste ciclo.
- **Nomes longos de app/arquivo:** assumido até duas linhas com reticências se excederem, mantendo o nome completo em acessibilidade.
- **Interação entre nome e arquivo:** assumido preencher o nome com o nome do arquivo sem a extensão final ao selecionar/trocar (sem sobrescrever edição manual do formulário atual) e limpar o nome personalizado ao desvincular.
- **Busca em “Escolher app”:** sem requisito; a tela é apenas uma lista rolável de apps lançáveis.

## Ideias fora de escopo

- Ícones predefinidos e imagem personalizada por passatempo (V2), adiados no briefing.
- Busca, filtro, ordenação, reordenação, duplicação ou edição em massa de passatempos.
- Ações de editar/remover ou menu de contexto no cartão da Início.
- Indicador do arquivo vinculado no cartão da Início.
- Imagens de referência no Stitch para “Escolher app”, “Editar passatempo”, diálogos, aviso de notificações, carregamento/erro e validações neste ciclo.
- Backup, importação/exportação da configuração de passatempos ou sincronização entre aparelhos.
- Widget, atalho direto para um passatempo ou ações na notificação persistente.
