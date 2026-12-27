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
- **Adaptação dos HTMLs:** o Caco gerado pelo Stitch estava embutido como JPEG com fundo bege; foi convertido em PNG com transparência (tinta `#171717` no claro e `#F5F2EB` no escuro), removendo o quadrado e o `mix-blend-multiply`. O tema escuro aplicou os tokens de `estilo-base.md` e ajustou o scrim do diálogo e o botão desabilitado; o restante do layout e da cópia foi preservado. A partir do ciclo 01, essa adaptação e a renderização dos PNGs são feitas pelos scripts versionados em `scripts/design/` (`adaptar-html-stitch.mjs` e `renderizar-html.mjs`), documentados em `scripts/design/README.md`.

## Marca: Recraft

- **Ferramenta:** Recraft Studio (web, `recraft.ai`) e documentação da API Recraft para modelos e limites.
- **Data da consulta:** 22/12/2026.
- **Fontes consultadas:**
  - Recraft Docs — Quick start: https://www.recraft.ai/docs/recraft-studio/quick-start
  - Recraft Docs — FAQ: https://www.recraft.ai/docs/support-and-faq/FAQ
  - Recraft Docs — Prompt engineering guide — Logos and icons: https://www.recraft.ai/docs/prompt-engineering-guide/visual-formats/logos-and-icons
  - Recraft Docs — About importing: https://www.recraft.ai/docs/recraft-studio/importing/about-importing
  - Recraft Docs — Recraft V4: https://www.recraft.ai/docs/api-reference/models/recraft-v4
  - Recraft Docs — Recraft V4.1: https://www.recraft.ai/docs/api-reference/models/recraft-v4-1
  - Recraft Docs — Recraft V2: https://www.recraft.ai/docs/recraft-models/recraft-V2
  - Recraft Docs — API appendix (limites, tamanhos e prompt): https://www.recraft.ai/docs/api-reference/appendix
  - Recraft — Icons: https://www.recraft.ai/generate/icons
  - Android Developers — Adaptive icons: https://developer.android.com/develop/ui/views/launch/icon_design_adaptive

### Capacidades confirmadas

- **Geração e edição:** o Recraft Studio gera imagens raster e vetoriais a partir de prompt em linguagem natural; o painel Create permite escolher modelo, estilo, proporção e quantidade de imagens. Imagens importadas podem ser anexadas como referência pelo `+` do painel de prompt, usadas para criar estilo personalizado, ter o fundo removido, serem vetorizadas (PNG para SVG), editadas por prompt/borracha e ampliadas.
- **Vetores e exportação:** há modelos com variantes vetoriais (V4/V4.1 Vector, V4.1 Pro Vector, V2/V3 Vector) que geram SVG editável; a exportação do Studio aceita PNG, JPG, PDF e TIFF para raster e SVG, PDF e Lottie para vetor. A FAQ cita limite de 5.800 px de largura/altura, 16 MP e 48 MB para raster, e 48 MB para SVG.
- **Transparência e preparo:** a FAQ recomenda remover o fundo antes de vetorizar, para evitar que o fundo vire formas vetoriais; o Studio tem remoção de fundo, vetorização e edição por áreas. Esse é o caminho para separar o Caco do papel e gerar a camada de frente transparente.
- **Estilo e consistência:** o Studio aceita imagens de referência e estilos personalizados; a FAQ recomenda baixar o nível artístico (por exemplo, Clean) para composições de frente e centralizadas; o guia de logos e ícones recomenda formas simples, geometria clara, paleta contida e pouco detalhe.
- **Prompt:** a FAQ informa que o modelo entende melhor inglês e também compreende português e outras línguas; recomenda evitar “no”/“don't” no prompt principal e usar o campo Negative prompt para o que não se quer. Pela página de limites da API, prompts aceitam até 10.000 caracteres nos modelos V4/V4.1 (incluindo variantes Pro e Vector) e 1.000 caracteres em V2/V3; a API limita a 100 imagens/min e 5 requisições/s por usuário.
- **Créditos:** o plano Free tem créditos diários limitados e planos pagos têm mais créditos; cada geração ou edição consome créditos. O valor diário do plano Free não é documentado de forma estável.
- **Fluxo Android:** o ícone adaptativo usa camadas de 108×108 dp (fundo, frente e, opcionalmente, monocromática), viewport visível mascarado de 66×66 dp e 18 dp externos reservados para máscara e paralaxe; o logo deve ter entre 48×48 dp e 66×66 dp. A camada `monochrome` habilita ícones temáticos no Android 13+ (API 33); a partir do Android 16 QPR 2 o sistema também tematiza ícones sem essa camada. Os arquivos finais ficam em `docs/design/icones/` no padrão `marca-tipo-variante-tamanho`.

### Limites e incertezas

- **Limite de prompt na interface web:** a documentação pública de limites é da API; o limite do campo de texto do Studio web não é documentado. **Contorno:** o prompt principal tem 826 caracteres, o Negative prompt 234, as variações 458 e 437 e os ajustes entre 185 e 286; todos ficam abaixo de 1.000 caracteres (seguros para V2/V3 e bem distantes do limite de 10.000 dos modelos V4/V4.1).
- **Disponibilidade de modelos e estilos:** o Recraft atualiza modelos e a oferta varia por plano e momento; a interface pode usar nomes diferentes de V2/V3/V4/V4.1 ou de estilos. **Contorno:** o prompt é agnóstico de modelo; usar qualquer modelo/estilo vetorial plano disponível e, se só houver saída raster, remover o fundo antes de vetorizar. Como o Recraft oferece SVG, a versão vetorial é exigida.
- **Camadas Android não são geradas nativamente:** o Recraft exporta arte/SVG, não monta `ic_launcher.xml` nem separa camadas adaptativas automaticamente. **Contorno:** gerar um master colorido, derivar a frente por remoção de fundo + vetorização, criar o fundo como retângulo sólido `#F5F2EB` e a mono como silhueta de uma cor a partir da frente; a montagem dos recursos Android fica para a implementação.
- **Fidelidade de cor, traço e exportação (resultado observado em 22/12/2026):** as duas versões geradas no Recraft saíram em SVG 1024×1024 com 851 e 714 caminhos e 19 e 43 gradientes lineares, apesar do pedido de duas cores planas; a versão 1 tinha fundo `#FFFFFF`, tinta `#060605` com cinzas, ocupava 68,2% da largura e cortava 7,9% da tinta na máscara circular; a versão 2 tinha fundo transparente e área segura correta, mas era outro Caco (corpo inteiro, três quartos, cauda), incompatível com o master e pouco legível em 16/32 px. **Contorno:** por decisão do usuário, a versão 1 foi mantida como base e limpa para um SVG plano de duas cores (`#171717` e `#F5F2EB`), sem gradientes, com um único caminho composto (`fill-rule="evenodd"`), reescalado para 60 × 43 dp no centro do canvas de 108 dp e exportado também em PNG 512; a versão 2 foi descartada.
- **Transparência interna:** a remoção de fundo pode deixar papel nos vazados ou sujar as bordas, e a vetorização de raster pode gerar muitos pontos. **Contorno:** conferir transparência real dos vazados e usar um caminho composto com `fill-rule="evenodd"` (os vazados ficam transparentes na camada de frente); a camada mono reutiliza a mesma silhueta de uma cor.
- **Consistência entre gerações:** novas gerações não garantem a mesma silhueta nem o mesmo enquadramento. **Contorno:** usar um único master aprovado como referência e derivar as camadas dele; só gerar variação isolada se a remoção de fundo falhar.
- **Créditos:** o plano Free pode esgotar durante iterações. **Contorno:** gerar poucas opções por rodada e reaproveitar o master; se os créditos acabarem, concluir no ciclo diário seguinte.
- **Ícones legados e XML:** o briefing fixa Android 16 (RNF-01), compatível com ícone adaptativo; não foram pedidos mipmaps legados nem código Android nesta etapa. **Contorno:** entregar o master 512 PNG e as camadas 108dp em SVG; se a implementação adotar minSdk anterior à API 26, gerar mipmaps a partir do master.

### Contorno adotado para o ícone

- A pesquisa confirma que o Recraft gera vetor SVG, aceita referência e permite remover fundo e vetorizar; portanto a entrega usa um único prompt principal em inglês (com Negative prompt separado), variações curtas para frente e mono e prompts de ajuste.
- A direção A (Caco em tinta sobre papel) foi entregue como master colorido em 108×108 dp (viewBox `0 0 108 108`), com o Caco de 60 × 43 dp centralizado (56% de largura), e derivada nas cinco peças: master vetorial 108dp, PNG 512, fundo 108dp, frente transparente 108dp e monocromática 108dp.
- O logo com o nome “Retome” fica fora por decisão do usuário; formatos para outras plataformas (iOS, PWA, desktop) não se aplicam ao briefing Android pessoal.
- Os arquivos finais estão em `docs/design/icones/`; o checklist de aceite e o resultado estão em `prompt-marca.md`.
