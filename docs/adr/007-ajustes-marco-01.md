# 007 — Ajustes do Marco 01 em passatempos, aparência e interface

- **Data:** 2026-12-31
- **Status:** Vigente

## Contexto

A validação humana do Marco 01 (issue #11) registrou ajustes de usabilidade e de interface: ampliar o limite do nome personalizado de 40 para 60 caracteres; permitir escolher a aparência entre Sistema, Claro e Escuro nas Configurações; abrir o Histórico no período Dia; abrir a edição de um passatempo pelo toque longo no cartão da Início; centralizar verticalmente a lista de passatempos com o cartão agrupado no rodapé; corrigir o flicker ao abrir Configurações e garantir a vibração leve da notificação inicial. Também foi solicitado fechar o app de destino após a notificação final, mas o Android 16 atual bloqueia apps comuns de encerrar processos de outros apps.

## Decisão

- Substituir o limite de 40 caracteres do ADR 006 por 60 caracteres Unicode após remover espaços das pontas em `PastimeRules`, mantendo o contador “N/60” e as demais regras de nome do ADR 006. Não há migração de dados: nomes já salvos com até 40 caracteres continuam válidos.
- Guardar a preferência de aparência em uma chave nova do DataStore Preferences (`aparencia`) com os valores `sistema` (padrão), `claro` e `escuro`; a escolha é aplicada imediatamente em todo o app, persiste entre aberturas e fica nas Configurações na seção “APARÊNCIA” com o controle segmentado “Sistema | Claro | Escuro”. O padrão continua seguindo o tema do Android e não há dependência nova.
- Na Início, o toque longo em qualquer cartão de passatempo (disponível, indisponível ou bloqueado) abre “Editar passatempo” daquele item sem iniciar sessão, expondo a ação de acessibilidade “Editar [nome exibido]”; os botões “Editar”/“Remover” em Passatempos permanecem. A lista de cartões fica centralizada verticalmente no espaço disponível quando cabe na tela e alinha pelo topo quando rola; o cartão agrupado com Histórico e Configurações fica alinhado ao rodapé acima da área segura.
- O Histórico abre com o período Dia selecionado por padrão, mantendo a alternância Dia/Semana/Mês em memória sobre o CSV lido.
- Corrigir o flicker ao abrir Configurações e a vibração leve/som padrão da notificação inicial como correções dentro dos requisitos existentes, sem novo requisito de comportamento de notificação.
- Não fechar o app de destino após a notificação final: o Android 14+ não disponibiliza `killBackgroundProcesses` para outros pacotes a apps comuns, e acessibilidade, device owner ou root estão fora do escopo e de RNF-06. A limitação fica aceita e a pesquisa de registro automático ao abrir o app-alvo (referência “Where is my time”) vai para `docs/ideias.md`.
- As demais decisões do ADR 006 permanecem válidas e são confirmadas: CSV `aplicativo,atividade,inicio,fim,duracao_segundos` sem `PastimeId`/URI/nome de arquivo; passatempos em chave JSON versionada no DataStore Preferences na ordem de criação; arquivo vinculado por SAF de leitura com permissão persistente, sem copiar nem ler conteúdo; reconciliação de permissões persistentes sem afetar a pasta do CSV; disponibilidade derivada em runtime; migração idempotente da v1 preservando preferências; erro de leitura de JSON sem sobrescrita silenciosa; `<queries>` restrito a `MAIN`/`LAUNCHER` e `VIEW` de `content`; dependências fixadas do ciclo 01.
- Não haverá nova rodada de design nesta mudança: as imagens `07`, `08`, `10` e `12` permanecem como referências anteriores e vale o contrato textual de `docs/02-interfaces.md`.

## Alternativas avaliadas

- **Manter 40 caracteres ou reduzir para 20:** rejeitado; o limite de 40 dificultava nomes descritivos e o usuário pediu 60. Nomes longos de arquivo também passam a caber melhor no campo “Nome”.
- **Tema apenas seguindo o sistema:** rejeitado para esta versão; o usuário quer alternar Claro/Escuro para validar e usar o app. **Switch “Modo escuro” sem “Sistema”:** rejeitado porque perderia o padrão de acompanhar o Android; o controle segmentado com três opções preserva ambos.
- **Toque longo só em cartões indisponíveis ou ação de editar apenas em Passatempos:** rejeitado; o toque longo em qualquer cartão da Início dá acesso direto à edição sem iniciar sessão e sem alterar o toque simples.
- **Manter a lista alinhada ao topo:** rejeitado; com poucos passatempos a lista fica centralizada verticalmente e o cartão agrupado permanece no rodapé, com rolagem a partir do topo quando necessário.
- **Fechar o app-alvo via `killBackgroundProcesses`, acessibilidade, device owner ou root:** rejeitado ou indisponível no Android 16; `killBackgroundProcesses` não atinge outros pacotes para apps comuns e as demais opções violam RNF-06 e as proibições do projeto.
- **Iniciar/retomar sessão automaticamente ao abrir o app-alvo:** adiado como ideia de evolução (`docs/ideias.md`) para pesquisar o modelo do “Where is my time”; mudaria o fluxo de início pelo Retome e exigiria monitoramento persistente.
- **Executar nova rodada de design para atualizar as imagens:** adiado por decisão do usuário; o contrato textual prevalece e as imagens continuam como referência histórica desses pontos.

## Consequências

- Testes, roteiro `docs/testes/marco-01.md` e contrato de interfaces passam a usar 60 caracteres e “N/60”; os testes existentes de 40 são ajustados ao requisito novo.
- A tela de Configurações ganha a seção “APARÊNCIA”; a preferência tem valor padrão `sistema`, preservando o comportamento atual para quem não escolher nada.
- A Início ganha o gesto de toque longo com ação de acessibilidade, centralização vertical e cartão agrupado no rodapé; a verificação visual deve considerar a divergência textual em relação às imagens antigas.
- O Histórico continua sem persistir o período selecionado: cada abertura inicia em Dia.
- Fechar o app-alvo após a notificação final permanece fora do alcance de um app comum no Android 16; a limitação e a pesquisa de outro modelo ficam registradas em `docs/ideias.md`.
