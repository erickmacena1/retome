# Scripts de design

Utilitários para organizar as telas exportadas do Google Stitch no Retome, sem dependências npm: usam apenas o Node.js e o Chrome/Chromium instalados na máquina. Eles automatizam os ajustes feitos nas telas do ciclo 01 e podem ser reaplicados em ciclos futuros.

## Requisitos

- **Node.js 22 ou superior** (o script usa `WebSocket` e `fetch` nativos do Node). Nesta máquina foi validado com Node.js v24.23.0.
- **Chrome ou Chromium** para renderizar e converter as imagens. O script procura, nesta ordem: `CHROME_BIN` (se definido), binários `google-chrome`, `google-chrome-stable`, `chromium`, `chromium-browser` e `chrome` no `PATH`, e caches do Playwright (`~/.cache/ms-playwright/chromium-*/`) e do Puppeteer (`~/.cache/puppeteer/chrome/linux-*/`). Se não encontrar, defina `CHROME_BIN=/caminho/do/chrome`.
- **Rede** durante a renderização: os HTMLs exportados pelo Stitch carregam o Tailwind pelo CDN e as fontes do Google; sem rede, a captura pode sair sem estilo ou com fonte de fallback.

Não há etapa de instalação (`npm install`) nem `node_modules` no repositório.

## 1. Adaptar um HTML exportado do Stitch

`adaptar-html-stitch.mjs` recebe o `code.html` claro exportado pelo Stitch e gera as versões adaptadas para `docs/design/telas/html/`:

- converte as imagens JPEG embutidas dentro de tags `<img>` (os placeholders de tinta do Caco com fundo bege) em PNGs com fundo transparente e tinta sólida;
- remove a classe `mix-blend-multiply` dessas imagens;
- usa o símbolo do cabeçalho em 256 px e as ilustrações do Caco em 512 px (configurável);
- cria a versão escura a partir da clara, trocando os tokens do mapa claro → escuro e a tinta do Caco para `#F5F2EB` (sem alterar layout nem componentes).

Uso típico:

```bash
./scripts/design/adaptar-html-stitch.mjs \
  --entrada docs/design/telas/ciclo-01-exportadas/stitch_retome_app_ui_design/08_in_cio_lista/code.html \
  --claro docs/design/telas/html/08-inicio-lista-claro-360x800.html \
  --escuro docs/design/telas/html/08-inicio-lista-escuro-360x800.html
```

Opções:

| Opção | Descrição |
| --- | --- |
| `--entrada <html>` | HTML claro exportado do Stitch (obrigatório). |
| `--claro <html>` e/ou `--escuro <html>` | Saídas desejadas; informe ao menos uma, normalmente as duas. |
| `--tokens <json>` | Mapa claro → escuro alternativo; padrão `scripts/design/tokens-papel-tinta.json`. |
| `--tinta-clara <#RRGGBB>` | Tinta do Caco no tema claro; padrão `#171717`. |
| `--tinta-escura <#RRGGBB>` | Tinta do Caco no tema escuro; padrão `#F5F2EB`. |
| `--tamanho-simbolo <px>` | Lado do PNG do símbolo do cabeçalho; padrão `256`. |
| `--tamanho-ilustracao <px>` | Lado do PNG das ilustrações do Caco; padrão `512`. |
| `--substituir "de=>para"` | Troca literal no HTML antes do processamento; pode repetir. Útil para corrigir classes ou textos pontuais que contrariem o contrato visual. |
| `-h`, `--ajuda` | Mostra a ajuda. |

Exemplo de correção pontual no ciclo 01 (ação “Desvincular” em `accent`, não em `danger`):

```bash
./scripts/design/adaptar-html-stitch.mjs \
  --entrada .../12_adicionar_passatempo_preenchido/code.html \
  --claro docs/design/telas/html/12-adicionar-passatempo-preenchido-claro-360x800.html \
  --escuro docs/design/telas/html/12-adicionar-passatempo-preenchido-escuro-360x800.html \
  --substituir "text-destructive transition-colors duration-state-change ease-state-change hover:bg-danger-surface focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-destructive=>text-info transition-colors duration-state-change ease-state-change hover:bg-info-surface focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-info"
```

Observações:

- O script trata **todo JPEG dentro de `<img>` como placeholder de tinta do Caco**; não use para fotos ou ilustrações coloridas.
- A conversão de tinta usa a luminância do JPEG: `alpha = clamp((215 - luminância) × 1.4, 0, 255)`. O fundo bege claro fica transparente e o traço escuro vira tinta sólida na cor escolhida.
- O `--substituir` falha com erro se o trecho informado não existir no HTML, para evitar que uma correção passe despercebida.
- O script avisa se sobrar algum `mix-blend-multiply` ou JPEG embutido não convertido no HTML final.

## 2. Renderizar HTMLs em PNG

`renderizar-html.mjs` abre cada HTML no Chrome/Chromium headless na viewport de 390 × 884 px (largura do recorte exportado do Stitch), espera as fontes carregarem, aguarda 600 ms e captura a página inteira — inclusive telas mais altas, como a `10-inicio-bloqueado`, que gera 390 × 931 px.

Uso típico para uma tela:

```bash
./scripts/design/renderizar-html.mjs --saida-dir docs/design/telas \
  docs/design/telas/html/08-inicio-lista-claro-360x800.html \
  docs/design/telas/html/08-inicio-lista-escuro-360x800.html
```

Também é possível passar um diretório (apenas os `.html` do primeiro nível, em ordem alfabética) ou usar glob do shell:

```bash
./scripts/design/renderizar-html.mjs --saida-dir docs/design/telas \
  docs/design/telas/html/09-inicio-vazio-*.html \
  docs/design/telas/html/10-inicio-bloqueado-*.html \
  docs/design/telas/html/11-passatempos-lista-*.html \
  docs/design/telas/html/12-adicionar-passatempo-preenchido-*.html
```

Opções:

| Opção | Descrição |
| --- | --- |
| `--saida-dir <dir>` | Diretório dos PNGs; padrão é o mesmo diretório do HTML. |
| `--largura <px>` | Largura da viewport; padrão `390`. |
| `--altura <px>` | Altura inicial da viewport; padrão `884`. |
| `--espera-ms <ms>` | Espera após `document.fonts.ready` antes de capturar; padrão `600`. |
| `-h`, `--ajuda` | Mostra a ajuda. |

Cada `nome.html` gera `nome.png` no diretório de saída. O nome do arquivo final deve seguir o padrão do projeto (`NN-tela-estado-tema-360x800.png`), então renomeie ou nomeie o HTML de entrada já no padrão final antes de renderizar.

## Mapa de tokens

`tokens-papel-tinta.json` guarda o mapa claro → escuro do tema Papel e Tinta usado no ciclo 01. O formato é:

```json
{
  "descricao": "texto livre",
  "mapa": {
    "#F5F2EB": "#171717",
    "#FFFDF9": "#232220"
  }
}
```

As substituições de hex são feitas em uma única passada, sem diferenciar maiúsculas/minúsculas, para evitar que uma cor clara e uma escura troquem entre si indevidamente. Para um ciclo com paleta nova, crie outro JSON ou edite uma cópia e passe `--tokens <arquivo>`; para mudar a tinta do Caco, use `--tinta-clara`/`--tinta-escura` sem editar o script.

## Fluxo recomendado para novas exportações

1. Exporte as telas do Stitch (HTML + PNG) para uma pasta temporária fora dos arquivos versionados; o pacote bruto não precisa ficar no repositório.
2. Para cada tela nova ou alterada, rode `adaptar-html-stitch.mjs` gerando os HTMLs claro e escuro em `docs/design/telas/html/` com o nome final.
3. Rode `renderizar-html.mjs` apontando para `--saida-dir docs/design/telas` para gerar os PNGs claro e escuro.
4. Confira visualmente os PNGs (tinta do Caco, textos, estados e contraste) e compare com o contrato em `docs/design/estilo-base-ciclo01.md` e `docs/design/descricao-telas-ciclo01.md`; para ciclos futuros, use os documentos do ciclo correspondente.
5. Atualize a tabela de imagens de referência e as notas de ferramenta do ciclo; não versione os arquivos brutos de exportação.

## Verificação feita no ciclo 01

Os dois scripts foram executados novamente sobre amostras reconstruídas a partir das exportações do ciclo 01: o HTML claro da tela `12` reproduziu exatamente o arquivo versionado, e as capturas de `08`, `09` e `12` nos dois temas ficaram visualmente equivalentes às imagens versionadas (diferença de antialiasing na borda da ilustração do Caco, sem alteração perceptível). O renderizador também reproduziu pixel a pixel a captura da tela `08`.
