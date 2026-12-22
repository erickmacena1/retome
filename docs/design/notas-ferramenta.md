# Notas de ferramenta — Retome

## Telas: Google Stitch

- **Ferramenta:** Google Stitch (Google Labs, `stitch.withgoogle.com`), projeto em modo App (mobile).
- **Data da consulta:** 22/12/2026.
- **Fontes consultadas:**
  - Google Blog — “Introducing ‘vibe design’ with Stitch” (17/03/2026): https://blog.google/innovation-and-ai/models-and-research/google-labs/stitch-ai-ui-design/
  - Stitch Docs — “Everything you need to know to design with Stitch”: https://stitch.withgoogle.com/docs/learn/overview/
  - Stitch Docs — “Effective Prompting”: https://stitch.withgoogle.com/docs/learn/prompting/
  - Stitch Docs — “Using Variations”: https://stitch.withgoogle.com/docs/learn/variants/
  - Stitch Docs — “Device Types”: https://stitch.withgoogle.com/docs/learn/device-types/
  - Stitch Docs — “How to download artifacts”: https://stitch.withgoogle.com/docs/sdk/download-artifacts/
  - Stitch Docs — “How to manage design systems”: https://stitch.withgoogle.com/docs/sdk/design-systems/
  - SiliconANGLE — “Google upgrades its Stitch AI interface development tool” (19/03/2026): https://siliconangle.com/2026/03/19/google-upgrades-stitch-ai-interface-development-tool/
  - Google AI Developers Forum — “Stitch Prompt Guide”: https://discuss.ai.google.dev/t/stitch-prompt-guide/83844
  - ITmedia — “Google、‘バイブデザイン’ツール ‘Stitch’ をβ公開” (19/03/2026): https://www.itmedia.co.jp/aiplus/article/2603/19/1260319084/

### Capacidades confirmadas

- Gera interfaces de app mobile a partir de prompts em linguagem natural e aceita imagens, texto e código como contexto no canvas; o projeto tem um design agent que acompanha o histórico do projeto.
- **Modo App/mobile:** a documentação de Device Types separa App e Web e orienta que o modo App favorece rolagem vertical, zonas de polegar e conteúdo empilhado.
- **Até 5 telas por geração:** o anúncio do Google de março de 2026, reportado pela SiliconANGLE e por outras fontes, informa que o Stitch passou a gerar até cinco telas de uma vez (a versão anterior gerava uma por vez). O número não aparece no corpo do blog oficial que consultei; tratei como capacidade confirmada por múltiplas fontes secundárias que citam o anúncio.
- **Boas práticas de prompt:** a documentação oficial recomenda começar simples, descrever a vibe com adjetivos, focar em uma tela/componente por vez e fazer uma ou duas mudanças por ajuste. O guia do fórum oficial reforça começar simples e complexificar iterando tela por tela.
- **Idioma da cópia:** a documentação oficial mostra que é possível trocar todo o texto do produto e dos botões por outro idioma com um prompt (`"Switch all product copy and button text to Spanish."`); os prompts deste projeto estão em inglês e pedem a cópia em português do Brasil.
- **Tema claro/escuro:** o recurso Edit Theme permite alterar a aparência Light ou Dark, cor de acento, raio dos componentes e fonte de uma tela.
- **Variações:** é possível gerar de 1 a 5 variações de uma tela por vez, com controle de criatividade (Refined ou Creative) e aspectos como cor, layout, imagens, fonte e texto.
- **Design system e consistência:** o Stitch trabalha com design systems por projeto, um arquivo `DESIGN.md` (exportável/importável) e mantém contexto entre mensagens na mesma sessão/projeto; o design agent acompanha a evolução do projeto.
- **Exportação:** a documentação oficial lista como artefatos baixáveis o HTML completo com Tailwind inline e a imagem de screenshot da tela (o exemplo do SDK salva `.jpeg`); a interface também permite copiar para o Figma, exportar para AI Studio/Antigravity, exportar `DESIGN.md` e usar MCP/SDK. A imprensa cita download de imagem em PNG.
- **Fluxos/protótipos:** é possível conectar telas no canvas e usar “Play” para pré-visualizar o fluxo.

### Limites e incertezas

- **Tamanho exato da tela:** a documentação não confirma controle exato de 360 × 800 dp nem de proporção; o modo App gera um enquadramento de celular. **Contorno:** os prompts pedem 360 × 800 dp e o contrato em `descricao-telas.md` fixa as dimensões, margens e adaptação de 360 a 430 dp; as imagens exportadas são referência visual, não medidas de implementação.
- **Tema escuro derivado fora do Stitch (decisão de escopo):** o Edit Theme troca a aparência Light/Dark, mas não está documentado que mantém as duas versões simultaneamente como telas distintas. **Contorno:** por decisão do usuário, os prompts geraram apenas as 7 telas de referência no tema claro; o tema escuro não foi gerado no Stitch e foi derivado dos HTMLs exportados, em cópias com os tokens escuros de `estilo-base.md` e a tinta clara do Caco, sem mudar layout nem componentes. A troca de tokens cobriu cores, superfícies, bordas, chips e estados; o HTML do Stitch traz Tailwind inline, o que viabilizou a adaptação.
- **Limite de tamanho do prompt:** não há limite oficial documentado. Relatos de usuários no fórum oficial indicam que prompts acima de aproximadamente 5.000 caracteres podem omitir componentes. **Contorno:** o Prompt 1 tem 4.902 caracteres (incluindo o bloco de diretrizes gerais) e o Prompt 2 tem 2.024 caracteres; cada prompt define no máximo 5 telas e os ajustes têm menos de 500 caracteres.
- **Limites de geração/créditos:** fontes secundárias divergem sobre cotas mensais ou diárias e o Google não publica um valor fixo estável. **Contorno:** o plano usa 2 gerações de tela (5 + 2 telas, somente tema claro) mais ajustes pontuais; se a cota do dia terminar, concluir no dia seguinte ou priorizar os ajustes.
- **Fidelidade ao Caco:** o Stitch aceita imagem de referência como contexto, mas não há garantia de reproduzir a ficha V2 do Caco com fidelidade nem de manter exatamente as áreas transparentes e o traço artesanal. **Contorno:** os prompts descrevem o Caco e permitem um placeholder discreto em tinta, fácil de remover, nas ilustrações de boas-vindas e do vazio do Histórico; as ilustrações finais do Caco nessas posições ficam adiadas para produção posterior e entram em “Ideias fora de escopo” na entrega.
- **Formato da imagem exportada:** a documentação não confirmava se o download pela interface é PNG ou JPEG; na prática, as telas foram exportadas em PNG 390 × 884 px (Configurações, 390 × 1041 px) e HTML. **Contorno:** as imagens finais mantêm o recorte exportado como referência visual (o nome do arquivo segue a base 360 × 800 dp do contrato) e os HTMLs adaptados ficam em `docs/design/telas/html/`.
- **Idioma da interface do Stitch:** a interface do produto é em inglês; os prompts foram escritos em inglês e a cópia da interface é especificada em pt-BR. Não há impacto no design.
- **Telas do sistema Android:** seletor de pastas, folha de compartilhamento, configurações de permissão e notificações são exibidos pelo Android e não são desenhados no Stitch, conforme o briefing. Não é uma limitação que bloqueie o escopo.

### Contorno adotado para a divisão dos prompts

- A capacidade confirmada de até 5 telas por geração, o limite empírico de tamanho de prompt e a decisão de economizar telas justificam dividir as 7 telas de referência (somente tema claro) em 2 prompts sequenciais de 5 e 2 telas, na mesma sessão/projeto.
- O Prompt 1 contém o bloco de diretrizes gerais copiado literalmente de `estilo-base.md` e as 5 primeiras telas; o Prompt 2 apenas informa que continua no mesmo projeto e define as 2 telas restantes, sem repetir o bloco.
- Os prompts não fixam nenhuma marca de app: onde o nome do app aparece em tempo de execução, usam o placeholder literal “Nome do app” e ícone genérico.
- As 7 telas claras foram geradas no Stitch e exportadas em imagem e HTML; as 14 imagens finais (claras e escuras) estão em `docs/design/telas/` e os HTMLs adaptados em `docs/design/telas/html/`.
- **Adaptação dos HTMLs:** o Caco gerado pelo Stitch estava embutido como JPEG com fundo bege; foi convertido em PNG com transparência (tinta `#171717` no claro e `#F5F2EB` no escuro), removendo o quadrado e o `mix-blend-multiply`. O tema escuro aplicou os tokens de `estilo-base.md` e ajustou o scrim do diálogo e o botão desabilitado; o restante do layout e da cópia foi preservado.
- A pesquisa da ferramenta de marca (Recraft) e as notas correspondentes serão registradas neste arquivo antes da escrita do prompt da Etapa B, quando houver marca.
