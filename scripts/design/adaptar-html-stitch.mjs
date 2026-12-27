#!/usr/bin/env node
// Adapta um HTML exportado do Google Stitch:
// - converte imagens JPEG embutidas (placeholders do Caco com fundo bege) em
//   PNGs transparentes com tinta sólida, removendo mix-blend-multiply;
// - gera uma cópia com o mapa de tokens claro -> escuro aplicado.
// Sem dependências npm: usa Node 22+ e Chrome/Chromium via CDP.

import { mkdir, readFile, writeFile } from 'node:fs/promises';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import {
  converterJpegParaTinta,
  evaluate,
  launchBrowser,
  openPage,
  validarHex,
} from './chrome-cdp.mjs';

const TOKENS_PADRAO = path.join(
  path.dirname(fileURLToPath(import.meta.url)),
  'tokens-papel-tinta.json',
);

const AJUDA = `Uso:
  node scripts/design/adaptar-html-stitch.mjs --entrada <html> [--claro <html>] [--escuro <html>] [opções]

Obrigatório:
  --entrada <arquivo>       HTML exportado do Stitch (tema claro, com imagens embutidas)
  --claro <arquivo>         HTML de saída no tema claro (imagens convertidas para PNG)
  --escuro <arquivo>        HTML de saída no tema escuro (tokens trocados + Caco em tinta clara)
                            Informe ao menos um dos dois; o normal é informar ambos.

Opções:
  --tokens <arquivo>        JSON com { "mapa": { "#CLARO": "#ESCURO" } } (padrão: tokens-papel-tinta.json)
  --tinta-clara <#RRGGBB>   Cor da tinta do Caco no claro (padrão: #171717)
  --tinta-escura <#RRGGBB>  Cor da tinta do Caco no escuro (padrão: #F5F2EB)
  --tamanho-simbolo <px>    Lado do PNG para o símbolo do cabeçalho (padrão: 256)
  --tamanho-ilustracao <px> Lado do PNG para ilustrações do Caco (padrão: 512)
  --substituir <de=>para>   Troca literal no HTML antes de processar (repetível)
  -h, --ajuda               Mostra esta ajuda

As imagens JPEG dentro de tags <img> são tratadas como placeholders de tinta
do Caco; não use este script para fotos ou ilustrações coloridas.`;

function lerOpcoes(argv) {
  const opts = {
    entrada: null,
    claro: null,
    escuro: null,
    tokens: TOKENS_PADRAO,
    tintaClara: '#171717',
    tintaEscura: '#F5F2EB',
    tamanhoSimbolo: 256,
    tamanhoIlustracao: 512,
    substituicoes: [],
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
      case '--entrada':
        opts.entrada = valor(arg);
        break;
      case '--claro':
        opts.claro = valor(arg);
        break;
      case '--escuro':
        opts.escuro = valor(arg);
        break;
      case '--tokens':
        opts.tokens = valor(arg);
        break;
      case '--tinta-clara':
        opts.tintaClara = validarHex(valor(arg), '--tinta-clara');
        break;
      case '--tinta-escura':
        opts.tintaEscura = validarHex(valor(arg), '--tinta-escura');
        break;
      case '--tamanho-simbolo':
        opts.tamanhoSimbolo = Number(valor(arg));
        break;
      case '--tamanho-ilustracao':
        opts.tamanhoIlustracao = Number(valor(arg));
        break;
      case '--substituir':
        opts.substituicoes.push(valor(arg));
        break;
      default:
        throw new Error(`Opção desconhecida: ${arg}. Use --ajuda para ver as opções.`);
    }
  }

  if (!opts.entrada) throw new Error('Informe --entrada <html>.');
  if (!opts.claro && !opts.escuro) throw new Error('Informe --claro e/ou --escuro.');
  for (const [nome, n] of [
    ['--tamanho-simbolo', opts.tamanhoSimbolo],
    ['--tamanho-ilustracao', opts.tamanhoIlustracao],
  ]) {
    if (!Number.isInteger(n) || n < 1 || n > 1024) {
      throw new Error(`${nome} deve ser um inteiro entre 1 e 1024.`);
    }
  }
  for (const patch of opts.substituicoes) {
    const sep = patch.indexOf('=>');
    if (sep <= 0) throw new Error(`--substituir deve ter o formato "de=>para": ${patch}`);
  }
  return opts;
}

async function carregarTokens(arquivo) {
  const json = JSON.parse(await readFile(arquivo, 'utf8'));
  const raw = json.mapa || json;
  if (!raw || typeof raw !== 'object' || Array.isArray(raw)) {
    throw new Error('O arquivo de tokens deve conter um objeto {"#CLARO": "#ESCURO"} ou {"mapa": {...}}.');
  }
  const mapa = new Map();
  for (const [claro, escuro] of Object.entries(raw)) {
    if (!/^#[0-9a-fA-F]{6}$/.test(claro) || !/^#[0-9a-fA-F]{6}$/.test(escuro)) {
      throw new Error(`Token inválido no mapa: ${claro} -> ${escuro}`);
    }
    mapa.set(claro.toUpperCase(), escuro.toUpperCase());
  }
  if (!mapa.size) throw new Error('O arquivo de tokens está vazio.');
  return mapa;
}

function removerBlend(tag) {
  return tag.replace(/\bclass="([^"]*)"/, (_match, classes) => {
    const limpas = classes
      .split(/\s+/)
      .filter((c) => c && c !== 'mix-blend-multiply')
      .join(' ');
    return limpas ? `class="${limpas}"` : 'class=""';
  });
}

function tamanhoDaImagem(tag, opts) {
  const alt = tag.match(/\balt="([^"]*)"/)?.[1] || '';
  if (/s[íi]mbolo/i.test(alt)) return opts.tamanhoSimbolo;
  const classes = tag.match(/\bclass="([^"]*)"/)?.[1] || '';
  const largura = classes.match(/\bw-(\d+)\b/);
  if (largura && Number(largura[1]) <= 12) return opts.tamanhoSimbolo;
  return opts.tamanhoIlustracao;
}

function aplicarTokens(html, mapa) {
  return html.replace(/#[0-9a-fA-F]{6}/g, (hex) => mapa.get(hex.toUpperCase()) || hex);
}

async function main() {
  const opts = lerOpcoes(process.argv.slice(2));
  let html = await readFile(opts.entrada, 'utf8');

  for (const patch of opts.substituicoes) {
    const sep = patch.indexOf('=>');
    const de = patch.slice(0, sep);
    const para = patch.slice(sep + 2);
    if (!html.includes(de)) {
      throw new Error(`--substituir não encontrou o trecho: ${de}`);
    }
    html = html.split(de).join(para);
  }

  const tokens = opts.escuro ? await carregarTokens(opts.tokens) : null;
  const browser = await launchBrowser();
  let convertidas = 0;
  let substituicoes = [];
  try {
    const page = await openPage(browser.client);
    try {
      const tags = html.match(/<img\b[^>]*>/g) || [];
      for (const tag of tags) {
        const match = tag.match(/src="(data:image\/(?:jpeg|jpg);base64,([^"]+))"/i);
        if (!match) continue;
        const jpeg = Buffer.from(match[2], 'base64');
        const tamanho = tamanhoDaImagem(tag, opts);
        const uriClara = await converterJpegParaTinta(page, jpeg, tamanho, opts.tintaClara);
        const uriEscura = opts.escuro
          ? await converterJpegParaTinta(page, jpeg, tamanho, opts.tintaEscura)
          : null;
        const novaTag = removerBlend(tag.replace(match[1], uriClara));
        substituicoes.push({ tag, novaTag, uriClara, uriEscura });
        convertidas++;
      }
    } finally {
      await page.close();
    }
  } finally {
    await browser.close();
  }

  for (const sub of substituicoes) {
    html = html.split(sub.tag).join(sub.novaTag);
  }

  if (/mix-blend-multiply/.test(html)) {
    console.warn('Aviso: ainda há mix-blend-multiply no HTML fora das imagens convertidas.');
  }
  const jpegsRestantes = (html.match(/data:image\/(?:jpeg|jpg);base64,/gi) || []).length;
  if (jpegsRestantes) {
    console.warn(`Aviso: ${jpegsRestantes} imagem(ns) JPEG embutida(s) não convertida(s).`);
  }

  if (opts.claro) {
    await mkdir(path.dirname(path.resolve(opts.claro)), { recursive: true });
    await writeFile(opts.claro, html, 'utf8');
  }
  if (opts.escuro) {
    let escuro = html;
    for (const sub of substituicoes) {
      if (!sub.uriEscura) continue;
      escuro = escuro.split(sub.uriClara).join(sub.uriEscura);
    }
    escuro = aplicarTokens(escuro, tokens);
    await mkdir(path.dirname(path.resolve(opts.escuro)), { recursive: true });
    await writeFile(opts.escuro, escuro, 'utf8');
  }

  console.log(
    `HTML adaptado: ${convertidas} imagem(ns) convertida(s)` +
      `${opts.claro ? `; claro: ${opts.claro}` : ''}` +
      `${opts.escuro ? `; escuro: ${opts.escuro}` : ''}.`,
  );
}

main().catch((error) => {
  console.error(`Erro: ${error.message}`);
  process.exit(1);
});
