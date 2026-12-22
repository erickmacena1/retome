# Prompt de marca — Retome

**Status:** arquivos finais gerados a partir da versão 1 do Recraft e salvos em `docs/design/icones/`; ver “Resultado entregue”.

## Escopo e direção

- **Entregável:** apenas o ícone do app Android (launcher adaptativo); sem logo com o nome “Retome”, conforme decisão do usuário.
- **Direção escolhida:** A — “Caco em tinta sobre papel”.
- **Conceito:** busto frontal do Caco (sagui-de-tufo-branco) em grafismo expressivo, com tufos grandes e arredondados, rosto calmo e acolhedor, ombros pequenos, traço grosso de espessura variável, massas de tinta preenchidas e vazados que mostram o papel; leitura forte em tamanho pequeno.
- **Cores:** papel `#F5F2EB` e tinta `#171717`, somente duas cores planas; sem branco puro, cinza, azul acinzentado, gradiente, sombra, textura, 3D ou moldura.
- **Referências:** `referencias/ficha.png` é a referência principal do personagem; `estilo-base.md` traz paleta, grafismo do Caco e acessibilidade; `telas/05-historico-vazio-claro-360x800.png` e `telas/02-inicio-padrao-claro-360x800.png` servem só como contexto de estilo e não devem ser anexadas ao prompt para não induzir uma maquete de tela.
- **Premissa de plataforma:** alvo Android 16 (RNF-01), que usa ícone adaptativo; não serão pedidos mipmaps legados para versões anteriores à API 26. O ícone adaptativo usa camadas de 108×108 dp, viewport seguro de 66×66 dp e 18 dp externos reservados a máscara e paralaxe.

## Como usar no Recraft

1. No Recraft Studio, criar um projeto novo e usar o painel Create; anexar `docs/design/referencias/ficha.png` como imagem de referência pelo `+` do painel de prompt.
2. Escolher proporção 1:1 e um modelo/estilo vetorial plano (por exemplo, variante Vector do Recraft V4/V4.1 ou, se disponível na conta, Vector/V2); se houver controle de nível artístico, usar baixo/Clean para manter o Caco de frente e centralizado; evitar estilos 3D, fotorrealistas ou com gradiente. O Recraft permite SVG, então o vetor é obrigatório; se a saída vier em raster, vetorizar no próprio Studio antes de salvar.
3. Colar o prompt principal em inglês e preencher o campo Negative prompt com a lista abaixo; o FAQ do Recraft recomenda evitar “no”/“don't” no prompt principal e listar o que não se quer no campo negativo.
4. Escolher o resultado mais fiel à ficha, com duas cores planas e o Caco dentro da área segura; exportar o master em SVG e em PNG 512×512 (se a exportação em PNG não oferecer 512 px, exportar em 1024 px e reduzir para 512×512).
5. Duplicar o master para a camada de frente: usar Remove background para retirar o papel e conferir que os vazados internos ficam transparentes; se a arte estiver em raster, vetorizar depois de remover o fundo (ordem recomendada pela FAQ). Exportar o SVG de frente em 108×108 (viewBox `0 0 108 108`, tratado como 108×108 dp na implementação).
6. Criar o fundo como retângulo sólido `#F5F2EB` em 108×108 (viewBox `0 0 108 108`) — um SVG simples de preenchimento, sem o Caco — e a camada monocromática a partir da frente: uma única cor `#171717`, fundo transparente, mesma silhueta e escala, com simplificação dos detalhes internos pequenos; exportar em SVG.
7. Salvar os cinco arquivos em `docs/design/icones/` com os nomes da tabela de arquivos e conferir o checklist de aceite antes de aprovar (já executado; ver “Resultado entregue”).

## Prompt principal (master colorido)

```text
Flat vector app icon for Android, square 1:1 composition. Solid warm paper background #F5F2EB, full bleed to every edge. Centered bold hand-drawn ink portrait of a white-tufted marmoset (sagui-de-tufo-branco) facing forward: head with iconic large round ear tufts, small shoulders, simple calm eyes and muzzle, friendly and serene. Thick expressive #171717 black ink contours with varied line weight, solid ink masses, carved negative spaces showing the paper. Minimal, iconic, editorial, graphic style matching the attached character reference. Strictly two flat colors: #171717 ink on #F5F2EB paper. Mascot centered inside the middle 56% of the canvas with generous padding, tufts and shoulders away from corners so the silhouette survives circular and squircle masks. Large shapes, crisp edges, readable at 16 px and 32 px.
```

### Negative prompt (usar no campo específico; também nas variações)

```text
text, letters, typography, words, border, frame, rounded corners, shadow, drop shadow, gradient, 3D, glossy, photorealism, texture, white fill, grey, extra colors, background scene, multiple characters, cropped head, fine hair strands
```

## Variações

### Variação 1 — Símbolo isolado para a camada de frente (fundo transparente)

Usar somente se a remoção de fundo do master não separar o Caco com limpeza; anexar o master escolhido como referência e usar o mesmo Negative prompt.

```text
Use the selected master icon as exact reference. Isolate only the white-tufted marmoset ink drawing: keep the exact same shape, proportions, scale and centered position, remove the paper background completely, leaving only solid #171717 ink shapes with crisp transparent negative spaces. Square 1:1 canvas, mascot inside the middle 56%, ready as an Android adaptive icon foreground layer. Flat single-color vector look: #171717 ink on transparent background.
```

### Variação 2 — Camada monocromática (alpha)

Usar somente se não for possível derivar a camada mono da frente por recoloração/fusão; anexar o master escolhido como referência e usar o mesmo Negative prompt.

```text
Use the selected master icon as exact reference. Create a single-color monochrome alpha silhouette of the same white-tufted marmoset emblem: exact same silhouette, proportions, scale and centered position inside the middle 56% of a square 108x108 dp Android adaptive icon layer. One flat #171717 color on a fully transparent background, interior details reduced to bold transparent cut-outs, crisp edges, simplified for 16 px legibility.
```

## Prompts de ajuste

Usar na mesma sessão, sem repetir as diretrizes gerais, sempre com o Negative prompt.

- **Mais legível a 16 px:**

```text
Keep the same composition and colors. Simplify the marmoset face and fur into fewer, larger ink shapes; remove fine interior lines; thicken the main outline; enlarge the ear tufts and eyes so the emblem stays readable at 16 px and 32 px. Keep the mascot inside the middle 56% safe area.
```

- **Enquadramento na área segura:**

```text
Keep the same style and colors. Scale the mascot down to fit comfortably inside the middle 56% of the square canvas, centered, with generous paper padding on all sides; keep the ear tufts and shoulders away from the edges and corners. Full-bleed paper background stays #F5F2EB.
```

- **Limpeza da camada monocromática:**

```text
Derive the monochrome layer from the approved foreground: merge all ink shapes into one solid #171717 color with transparent background and transparent cut-outs; keep the same silhouette and safe-zone scale. Remove tiny interior details that would close up at 16 px.
```

- **Correção exata de cor:**

```text
Recolor the ink to exactly #171717 and the paper background to exactly #F5F2EB; keep flat fills, crisp edges and the same silhouette. Use the Negative prompt list for anything unwanted.
```

## Requisitos técnicos

- **Canvas das camadas:** 108×108 dp (SVG com viewBox `0 0 108 108`; tratar 1 unidade como 1 dp na conversão para Android).
- **Área segura:** o viewport visível mascarado é de 66×66 dp; a maior dimensão do desenho deve ficar entre 48 e 66 dp, com alvo de 60 dp de largura (~56% do canvas) e altura proporcional (~43 dp), centralizado e com folga para máscaras circular e squircle.
- **Bordas externas:** 18 dp em cada lado reservados para máscara e paralaxe; sem detalhes importantes, texto ou moldura.
- **Fundo:** `#F5F2EB` sólido de borda a borda, sem cantos arredondados, borda ou sombra embutidos; o Android aplica a máscara.
- **Frente:** somente tinta `#171717` em áreas preenchidas e traço; vazados realmente transparentes; sem preenchimento branco.
- **Monocromática:** uma única cor/alpha sobre fundo transparente, para ser tingida pelo sistema; testar recoloração `#171717` sobre `#F5F2EB` (claro) e `#F5F2EB` sobre `#171717` (escuro).
- **Tamanhos pequenos:** validar a 48, 32 e 16 px; a 16 px devem restar a silhueta, os tufos e os olhos, sem fios finos ou textura.
- **Fundo claro e escuro:** o ícone colorido é uma peça de papel opaca e não depende do tema do launcher; a camada mono é validada nos dois fundos.

## Arquivos esperados

Os nomes seguem `marca-tipo-variante-tamanho`, com tipo (`icone`, `fundo`, `frente`), variante (`cor`, `mono`) e tamanho (`108dp`, `512`).

| Arquivo | Formato | Conteúdo e uso |
|---|---|---|
| `marca-icone-cor-108dp.svg` | SVG vetorial, viewBox `0 0 108 108` | Master colorido completo (fundo papel + Caco); referência para exportar o PNG e derivar as camadas; não é uma camada adaptativa por si só. |
| `marca-icone-cor-512.png` | PNG 512×512 px, sRGB, opaco, sem cantos arredondados | Ícone colorido em alta resolução (referência Play Store/prévia), exportado do master. |
| `marca-fundo-cor-108dp.svg` | SVG, viewBox `0 0 108 108` | Camada de fundo: retângulo `#F5F2EB` de borda a borda. |
| `marca-frente-cor-108dp.svg` | SVG, viewBox `0 0 108 108`, fundo transparente | Camada de frente: Caco em `#171717`, vazados transparentes, dentro da área segura. |
| `marca-icone-mono-108dp.svg` | SVG, viewBox `0 0 108 108`, fundo transparente | Camada monocromática/alpha (silhueta simplificada), mesma posição e escala; para ícones temáticos do Android 13+ e teste claro/escuro. |

Não há XML Android nem mipmaps legados nesta entrega; a montagem de `res/mipmap-anydpi-v26` e dos `VectorDrawable` é etapa de implementação.

## Checklist de aceite

- [ ] Caco reconhecível como o sagui-de-tufo-branco da ficha, de frente, calmo e acolhedor, com tufos grandes e traço grosso expressivo.
- [ ] Somente duas cores planas (`#171717` e `#F5F2EB`); sem branco, cinza, azul, gradiente, sombra, textura, 3D ou moldura.
- [ ] Sem texto, letras, tipografia, fundo de cena, objetos extras ou mais de um personagem.
- [ ] Caco com 60 dp de largura e altura proporcional (~43 dp), centralizado no canvas de 108 dp; passa por máscara circular e squircle sem cortar tufos ou rosto.
- [ ] Legível a 16 e 32 px (e 48 px), com silhueta forte e sem fios finos.
- [ ] Frente com transparência real nos vazados e sem retângulo de papel residual.
- [ ] Monocromática em alpha, uma cor, mesma silhueta e escala; funciona em fundo claro e escuro.
- [ ] Cinco arquivos com os nomes e formatos acima em `docs/design/icones/`; PNG 512 opaco; SVGs 108 com viewBox `0 0 108 108`.

## Resultado entregue

- A versão 1 gerada no Recraft (busto frontal, fiel à ficha) foi usada como base e ajustada por vetorização em duas cores planas: `#F5F2EB` no papel e `#171717` na tinta, sem cinzas nem gradientes.
- O desenho final ocupa 60 × 43 dp, centralizado em um canvas de 108 × 108 dp (viewBox `0 0 108 108`), dentro do viewport seguro de 66 × 66 dp; foi reduzido a um único caminho composto com `fill-rule="evenodd"`, o que garante os vazados transparentes na camada de frente.
- Os cinco arquivos finais estão em `docs/design/icones/`: `marca-icone-cor-108dp.svg` (47,5 KB), `marca-icone-cor-512.png` (512 × 512, opaco), `marca-fundo-cor-108dp.svg`, `marca-frente-cor-108dp.svg` e `marca-icone-mono-108dp.svg`; a versão 2 (corpo inteiro) foi descartada por não corresponder à versão 1 e perder legibilidade em 16/32 px.

## Premissas e pendências

- **Premissa:** o app é pessoal no Android 16 (RNF-01), então o ícone adaptativo cobre o launcher e não são necessários ícones legados.
- **Premissa:** a direção A usa o papel como fundo do próprio ícone colorido; o tema escuro do sistema não altera o ícone colorido, e a adaptação temática fica por conta da camada monocromática.
- **Pendência de implementação:** converter os SVGs em `VectorDrawable`/recursos Android e montar `ic_launcher.xml` com `<background>`, `<foreground>` e `<monochrome>`; nenhum arquivo de código do app foi criado aqui.

## Ideias fora de escopo

- Logo com o nome “Retome” e tipografia de marca (fora por decisão do usuário).
- Mipmaps legados para versões anteriores à API 26 e formatos para outras plataformas (iOS, PWA, desktop) — o briefing é Android pessoal no Android 16.
- Animação/paralaxe própria do ícone e ícones temáticos além da camada `monochrome` padrão.
- Arte vetorial final do Caco nas ilustrações das telas (já registrada em `descricao-telas.md`).
