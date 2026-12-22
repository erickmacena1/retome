# Briefing de design

- **Modo:** novo
- **Ciclo:** não se aplica

## Produto

Retome é um aplicativo Android pessoal que substitui o hábito inconsciente de abrir redes sociais por passatempos conscientes pré-selecionados, começando pelo ReadEra. A experiência deve levar à leitura em no máximo dois toques (abrir o Retome e tocar no passatempo), com sessões em blocos de tempo que dão sensação de início, meio e fim, registro automático do tempo em CSV e histórico de uso. Nome definitivo: Retome.

## Requisitos relevantes ao design

- **RF-01** — Ao abrir o Retome, a tela inicial exibe o passatempo disponível (ReadEra) em destaque, com acesso separado a Histórico e Configurações; um toque no passatempo abre o ReadEra e inicia a sessão, sem confirmação.
- **RF-03** — Durante a sessão ativa, exibir notificação persistente com o tempo decorrido, sem botões de ação nesta versão.
- **RF-04** — Exibir notificação inicial “Sessão de leitura iniciada” com som padrão do sistema e vibração leve.
- **RF-05** — Exibir avisos a cada bloco de N minutos concluídos (padrão 15; configurável entre 5 e 120), com som padrão do sistema.
- **RF-06** — Encerrar a sessão automaticamente quando o ReadEra deixa de estar em primeiro plano (tela inicial, outro app ou bloqueio de tela), registrando a duração real no CSV.
- **RF-07** — Ao encerrar, remover a notificação persistente e exibir “Leitura registrada: X min no ReadEra” com som padrão do sistema; usar minutos inteiros arredondados para baixo e “menos de 1 min” abaixo de 1 minuto.
- **RF-08** — Armazenar as sessões em um único `sessoes.csv` em pasta escolhida pelo seletor de pastas do Android ou, sem escolha, no armazenamento interno do app; ao trocar de pasta, copiar o arquivo atual e pedir decisão se já existir um arquivo no destino.
- **RF-09** — O botão “Exportar” na tela de histórico compartilha o `sessoes.csv` atual pela folha de compartilhamento do Android.
- **RF-10** — Exibir histórico com resumo por dia, semana e mês, total por atividade e lista de sessões, calculados a partir do CSV atual.
- **RF-11** — Em Configurações, permitir alterar o intervalo dos blocos e a pasta do CSV, além de mostrar o status da permissão de Acesso ao uso com atalho para concedê-la e o status da permissão de notificações.
- **RF-12** — Explicar e solicitar a permissão de Acesso ao uso antes de iniciar sessões; se não for concedida, avisar que o encerramento automático não funcionará e não iniciar a sessão enquanto ela não estiver concedida. Solicitar também a permissão de notificações quando necessário.
- **RF-13** — Permitir apenas uma sessão ativa por vez.
- **RNF-01** — Aplicativo nativo Android, alvo Android 16 no aparelho Samsung do usuário; interface em português do Brasil; uso pessoal em um único aparelho.
- **RNF-02** — Registrar apenas metadados de atividade; não ler nem armazenar conteúdo de livros, páginas ou do ReadEra; sem telemetria.
- **RNF-07** — Respeitar as diretrizes do Android para tamanho de alvos de toque, contraste e legibilidade.

## Usuários e jornadas

Usuário único: Erick, no seu celular Samsung com Android 16, em uso pessoal e em português do Brasil.

- **Iniciar leitura:** na tela inicial do Android, tocar no ícone do Retome; na tela inicial do app, tocar no passatempo ReadEra; o ReadEra abre e a sessão começa, sem confirmação.
- **Sessão ativa:** durante a leitura no ReadEra, o Retome permanece monitorando em segundo plano; o usuário vê a notificação persistente com o tempo decorrido e recebe avisos a cada bloco concluído.
- **Encerrar:** ao voltar à tela inicial, abrir outro app ou bloquear a tela, a sessão encerra automaticamente e uma notificação final informa o tempo registrado; ao reabrir o Retome, ele está pronto para uma nova sessão.
- **Consultar histórico:** abrir o Retome, acessar Histórico, alternar entre dia, semana e mês, ver o total por atividade e a lista de sessões e, se quiser, tocar em “Exportar” para abrir o compartilhamento do Android.
- **Configurar:** abrir o Retome, acessar Configurações, alterar o intervalo dos blocos, escolher a pasta do CSV e conferir ou conceder as permissões de Acesso ao uso e notificações.
- **Primeira execução:** entender por que o app precisa da permissão de Acesso ao uso e das notificações e ser encaminhado às telas do sistema; sem a permissão de Acesso ao uso, a sessão não inicia.

## Plataformas, tamanhos de tela, tema e restrições

- **Plataformas e tamanhos de tela:** celular Android em modo retrato; larguras de 360 a 430 dp, com base de referência de 360 × 800 dp; app pessoal no aparelho Samsung Android 16 do usuário.
- **Tema:** claro e escuro, seguindo o tema do sistema.
- **Restrições técnicas e de acessibilidade que afetam o design:** interface em português do Brasil; alvos de toque confortáveis, contraste e legibilidade conforme diretrizes do Android; sem login, sem backend e sem internet; o seletor de pastas e a folha de compartilhamento são telas do sistema Android e não devem ser redesenhados; as notificações são exibidas pelo sistema Android; a notificação persistente não tem botões nesta versão.

## Telas, fluxos e estados

- **Telas/fluxos esperados:** tela inicial (destaque para o passatempo ReadEra e acesso a Histórico e Configurações); tela de Histórico (período dia/semana/mês, total por atividade, lista de sessões e botão “Exportar”); tela de Configurações (intervalo dos blocos, pasta do CSV, status das permissões); fluxo de primeira execução/permissões (explicação e encaminhamento para a permissão de Acesso ao uso e de notificações). A notificação persistente e os avisos de bloco são exibidos pelo sistema; o Retome não tem uma tela própria de sessão ativa.
- **Estados:** vazio no Histórico quando não há sessões; com dados em cada período; carregando ao ler o CSV; erro de leitura ou escrita do CSV; pasta não escolhida (usando armazenamento interno); permissão de Acesso ao uso pendente, negada ou concedida; permissão de notificações pendente ou negada; estados de tema claro e escuro para todas as telas.

## Ferramentas

- **Ferramenta para as telas:** Google Stitch
- **Ferramenta para a marca:** Recraft

## Marca

- **Precisa de ícone/marca?** Sim — ícone do aplicativo Android (launcher/adaptativo). A Etapa B decide com o usuário se também haverá logo com o nome. Os arquivos finais devem ser guardados em `docs/design/icones/` no formato `marca-tipo-variante-tamanho`.

## Preferências e referências (opcional)

- `docs/design/referencias/Guia de referência.md` — identidade visual compartilhada e personagem Caco (sagui-de-tufo-branco), com direção de ilustração “Grafismo expressivo”, versão principal monocromática com preenchimentos e traços pretos e áreas internas/externas transparentes, paleta de referência flexível e orientações de adaptação por projeto. O guia não é um manual rígido e pode ser adaptado ao Retome.
- `docs/design/referencias/ficha.png` — ficha visual V2 do Caco, referência principal para o personagem. Pode precisar de tratamento de transparência nas áreas brancas internas antes de ser usada.
- Essas referências são ponto de partida e podem ser adaptadas para a aplicação; o personagem pode aparecer onde fizer sentido para a experiência, conforme julgamento do designer.

## Já decidido e que não deve mudar (se houver)

- Nome definitivo: Retome.
- No MVP existe apenas o passatempo ReadEra; a estrutura pode prever outros apps no futuro, mas eles não entram nas telas desta versão.
- Início da leitura em no máximo dois toques, sem confirmação nem escolha de duração a cada sessão.
- Apenas uma sessão ativa por vez; não há tela de sessão ativa no app.
- A notificação persistente mostra apenas o tempo decorrido, sem botões de pausar, retomar ou finalizar nesta versão.
- Sons padrão do sistema; vibração leve apenas na notificação inicial.
- O CSV é o próprio armazenamento das sessões, com caminho configurável; o botão “Exportar” compartilha o mesmo arquivo.
- O app não bloqueia nem limita redes sociais; não tem login, backend ou internet.
- Fontes, paleta, componentes e demais decisões visuais devem ser propostas pelo designer na Etapa A.
