#!/usr/bin/env node
// Renderiza arquivos HTML em PNG de página inteira usando Chrome/Chromium
// headless via CDP, sem dependências npm. Requer Node.js 22+.

import { mkdir, readdir, stat } from 'node:fs/promises';
import path from 'node:path';
import { launchBrowser, openPage, renderizarHtml } from './chrome-cdp.mjs';

const AJUDA = `Uso:
  node scripts/design/renderizar-html.mjs [opções] <arquivo.html | diretório>...

Opções:
  --saida-dir <dir>   Diretório dos PNGs (padrão: mesmo diretório de cada HTML)
  --largura <px>      Largura da viewport em px (padrão: 390)
  --altura <px>       Altura inicial da viewport em px (padrão: 884)
  --espera-ms <ms>    Espera após carregar fontes antes da captura (padrão: 600)
  -h, --ajuda         Mostra esta ajuda

Cada arquivo.html vira arquivo.png no diretório de saída. Diretórios têm
apenas os HTMLs do primeiro nível processados em ordem alfabética.`;

function numero(valor, flag, minimo = 1) {
  const n = Number(valor);
  if (!Number.isFinite(n) || n < minimo) {
    throw new Error(`${flag} deve ser um número maior ou igual a ${minimo}.`);
  }
  return n;
}

function lerOpcoes(argv) {
  const opts = {
    entradas: [],
    saidaDir: null,
    largura: 390,
    altura: 884,
    esperaMs: 600,
  };
  const rest = [...argv];
  const valor = (flag) => {
    const v = rest.shift();
    if (!v || v.startsWith('--')) throw new Error(`Falta valor para ${flag}`);
    return v;
  };
  while (rest.length) {
    const arg = rest.shift();
    switch (arg) {
      case '-h':
      case '--ajuda':
      case '--help':
        console.log(AJUDA);
        process.exit(0);
        break;
      case '--saida-dir':
        opts.saidaDir = valor(arg);
        break;
      case '--largura':
        opts.largura = numero(valor(arg), arg);
        break;
      case '--altura':
        opts.altura = numero(valor(arg), arg);
        break;
      case '--espera-ms':
        opts.esperaMs = numero(valor(arg), arg, 0);
        break;
      default:
        if (arg.startsWith('--')) {
          throw new Error(`Opção desconhecida: ${arg}. Use --ajuda para ver as opções.`);
        }
        opts.entradas.push(arg);
    }
  }
  if (!opts.entradas.length) throw new Error('Informe ao menos um arquivo HTML ou diretório.');
  return opts;
}

async function listarHtmls(entradas) {
  const arquivos = [];
  for (const entrada of entradas) {
    const info = await stat(entrada);
    if (info.isDirectory()) {
      const nomes = (await readdir(entrada)).filter((n) => n.toLowerCase().endsWith('.html')).sort();
      for (const nome of nomes) arquivos.push(path.join(entrada, nome));
    } else {
      arquivos.push(entrada);
    }
  }
  return arquivos;
}

async function main() {
  const opts = lerOpcoes(process.argv.slice(2));
  const arquivos = await listarHtmls(opts.entradas);
  if (!arquivos.length) {
    console.log('Nenhum HTML encontrado.');
    return;
  }

  const browser = await launchBrowser();
  try {
    for (const arquivo of arquivos) {
      const page = await openPage(browser.client);
      try {
        const saidaDir = opts.saidaDir || path.dirname(arquivo);
        await mkdir(saidaDir, { recursive: true });
        const nomePng = path.basename(arquivo).replace(/\.html?$/i, '.png');
        const saida = path.join(saidaDir, nomePng);
        const dims = await renderizarHtml(page, arquivo, saida, {
          width: opts.largura,
          initialHeight: opts.altura,
          waitMs: opts.esperaMs,
        });
        console.log(`${saida} (${dims.width}x${dims.height})`);
      } finally {
        await page.close();
      }
    }
  } finally {
    await browser.close();
  }
}

main().catch((error) => {
  console.error(`Erro: ${error.message}`);
  process.exit(1);
});
