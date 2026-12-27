# Briefing de design

- **Modo:** evolução
- **Ciclo:** 01

## Produto

Retome é um aplicativo Android pessoal, offline e em pt-BR que ajuda a iniciar passatempos conscientes, registrar sessões em CSV e consultar o histórico. Nesta evolução, a tela inicial deixa de ter um único passatempo em destaque e passa a listar vários passatempos configurados pelo usuário. Cada passatempo associa um app de destino (por exemplo ReadEra, Firefox) a um nome opcional e, opcionalmente, a um arquivo de leitura. Na V1 o ícone de cada item é apenas o ícone do próprio app.

## Requisitos relevantes ao design

- **RF-01 (alteração)** — A Início passa a exibir a lista de passatempos configurados; tocar em um item executa o passatempo (abre o app ou o app com o arquivo vinculado) em no máximo dois toques a partir da tela inicial do Android, sem confirmação.
- **RF-02 (alteração)** — A execução abre o app de destino normalmente, com ou sem arquivo vinculado; app ausente, desativado ou falha de abertura devem ser tratados sem iniciar sessão.
- **RF-14 (alteração)** — Cada passatempo tem nome personalizado opcional (até 40 caracteres); sem nome definido, exibir o nome do app; selecionar/trocar arquivo preenche o nome pelo nome do arquivo sem extensão, mantendo-o editável; nome digitado manualmente no formulário atual não é sobrescrito; desvincular o arquivo volta ao nome do app.
- **RF-17** — Gerenciamento de passatempos: adicionar, editar e remover, incluindo seleção de app e arquivo vinculado opcional; mesmo app pode ter vários passatempos; lista com estado vazio.
- **RF-18** — Identidade, ícone (apenas o ícone do app na V1) e disponibilidade do passatempo: estados de app desinstalado/desativado, arquivo movido/apagado/sem permissão, tipo de arquivo não aceito, falha ao abrir e MIME desconhecido.
- **RF-19** — Arquivo vinculado opcional: escolher, trocar e desvincular; o seletor de arquivo é a tela do sistema Android e não é redesenhado; o Retome não copia nem lê o conteúdo do arquivo.
- **RF-12 (vigente)** — A permissão de Acesso ao uso continua obrigatória para iniciar sessão; notificações negadas não bloqueiam, mas têm aviso com ação.
- **RNF-01, RNF-02, RNF-07** — Android 16 em retrato, pt-BR, dados apenas locais, sem conteúdo de livros, acessibilidade, contraste e alvos de toque.

## Usuários e jornadas

Usuário único, em celular Samsung com Android 16, uso pessoal em pt-BR.

- **Adicionar passatempo:** abrir a Início sem passatempos, escolher adicionar, selecionar o app de destino, definir ou não um nome e, opcionalmente, escolher um arquivo de leitura; salvar.
- **Iniciar passatempo:** abrir o Retome e tocar no item da lista; o app de destino abre sozinho ou com o arquivo vinculado, e a sessão começa.
- **Editar passatempo:** tocar na ação de editar do item, alterar nome, app ou arquivo (ou desvincular o arquivo); salvar ou cancelar sem alterar.
- **Remover passatempo:** escolher remover, confirmar; o arquivo do usuário e o histórico de sessões não são apagados.
- **Resolver problema:** quando app ou arquivo fica indisponível, tocar no item não inicia sessão e o usuário recebe orientação para editar, trocar arquivo ou remover.

## Plataformas, tamanhos de tela, tema e restrições

- **Plataformas e tamanhos de tela:** Android, celular em modo retrato, larguras de 360 a 430 dp, base de referência 360 × 800 dp.
- **Tema:** claro e escuro, seguindo o tema do sistema.
- **Restrições técnicas e de acessibilidade que afetam o design:** interface em pt-BR; reaproveitar tokens, componentes recorrentes, tipografia e o personagem Caco de `docs/design/estilo-base.md` e `docs/02-interfaces.md`; o seletor de arquivos e as telas de permissão são do Android e não devem ser redesenhados; sem login, backend ou internet; os itens de lista precisam de alvos de toque confortáveis, rótulos de acessibilidade e status que não dependam só de cor.

## Telas, fluxos e estados

- **Lista inicial (Início):** lista de passatempos configurados, cada item com ícone do app e nome exibido; manter o acesso a Histórico e Configurações e uma ação clara para adicionar passatempo; estado vazio quando não há passatempo; considerar carregamento e erro de leitura das configurações e o aviso/bloqueio de permissão de Acesso ao uso já existente.
- **Item da lista:** ícone do app (V1) com fallback quando indisponível; nome exibido; nome do app como secundário quando há nome personalizado; indicador discreto de problema quando o app estiver desinstalado/desativado, o arquivo vinculado indisponível/sem permissão ou o tipo não aceito; ações separadas de editar e remover.
- **Adicionar/editar passatempo:** seleção obrigatória do app de destino; campo de nome opcional com limite de 40 caracteres e texto de apoio de que, em branco, o nome do app será exibido; seção de arquivo vinculado opcional com estados sem arquivo, arquivo selecionado (nome do arquivo, trocar, desvincular); salvar e cancelar; na edição, remover com confirmação; prever comportamento de alterações não salvas ao voltar.
- **Seleção de app:** lista de apps instalados com ícone e nome, seleção única, possibilitando trocar o app escolhido; estados de carregamento, vazio e erro; não permitir salvar sem app selecionado.
- **Seleção de arquivo:** o seletor é do sistema; após a escolha, mostrar o nome do arquivo e os estados de validação (tipo não aceito pelo app escolhido, MIME desconhecido com aviso, provedor sem permissão persistente, cancelamento sem alterar o formulário).
- **Estados de erro e indisponibilidade:** app desinstalado/desativado; arquivo movido, apagado ou sem permissão; tipo de arquivo não aceito; falha ao abrir o app/arquivo; falta de Acesso ao uso; erro de leitura das configurações; confirmação de remoção explicando que arquivo e histórico são preservados. Usar os padrões de erro inline/painel e o tom de voz já definidos, sem depender só de cor.

## Modo evolução

- **Telas atuais afetadas:** `docs/design/telas/02-inicio-padrao-claro-360x800.png` e `02-inicio-padrao-escuro-360x800.png`; `03-inicio-bloqueado-claro-360x800.png` e `03-inicio-bloqueado-escuro-360x800.png`; `04-inicio-editar-nome-claro-360x800.png` e `04-inicio-editar-nome-escuro-360x800.png`; seção “2. Início” de `docs/02-interfaces.md`.
- **Identidade visual que deve ser mantida:** direção “Papel e tinta”, tokens e tipografia de `docs/design/estilo-base.md`, componentes recorrentes de `docs/02-interfaces.md`, personagem Caco e ícone adaptativo atual. As telas de Histórico, Configurações, boas-vindas/permissões e notificações não mudam nesta evolução.

## Ferramentas

- **Ferramenta para as telas:** Google Stitch, reaproveitando o projeto já existente. O designer deve entregar um **prompt de ajustes** para ser usado na mesma sessão de criação, sem recriar as telas do zero.
- **Ferramenta para a marca:** não se aplica.

## Marca

- **Precisa de ícone/marca?** Não. Manter a marca e o ícone adaptativo atuais.

## Preferências e referências

- `docs/design/estilo-base.md` e `docs/02-interfaces.md` são as referências de tokens, componentes e tom de voz.
- `docs/design/referencias/Guia de referência.md` e `docs/design/referencias/ficha.png` permanecem como referência visual do Caco.
- O contrato textual e as imagens atuais das telas afetadas estão em `docs/design/telas/` e `docs/02-interfaces.md`.

## Já decidido e que não deve mudar

- A V1 usa apenas o ícone do próprio app em cada item; ícones predefinidos e imagem personalizada ficam para evolução futura.
- A lista inicial substitui o cartão de destaque único; continuam existindo acesso a Histórico e Configurações e o bloqueio por falta de Acesso ao uso.
- O mesmo app pode ter vários passatempos; nomes duplicados são permitidos.
- Sem nome personalizado, exibir o nome do app; com nome personalizado, o nome do app pode aparecer como informação secundária.
- Selecionar ou trocar arquivo preenche o nome com o nome do arquivo sem extensão; nome digitado manualmente no formulário atual não é sobrescrito; desvincular arquivo limpa o nome e volta ao nome do app.
- Só há um arquivo vinculado por passatempo; o arquivo do usuário e o histórico nunca são apagados ao desvincular ou remover um passatempo.
- O CSV e o Histórico não mudam de formato nesta evolução; o arquivo vinculado não é copiado nem lido pelo Retome.
- Não redesenhar telas do sistema (seletor de arquivos, permissões, notificações).
- Não criar novas telas de marca nem alterar o ícone do app.
