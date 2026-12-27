// Utilitários sem dependências externas para renderizar HTML e converter
// imagens embutidas usando o Chrome/Chromium instalado (modo headless + CDP).
// Requer Node.js 22+ (WebSocket global) e um Chrome/Chromium executável.

import { spawn } from 'node:child_process';
import { access, mkdtemp, readFile, readdir, rm, writeFile } from 'node:fs/promises';
import { constants as fsConstants } from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { pathToFileURL } from 'node:url';

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

async function isExecutable(file) {
  try {
    await access(file, fsConstants.X_OK);
    return true;
  } catch {
    return false;
  }
}

async function findInPlaywrightCache() {
  const cacheDir = path.join(os.homedir(), '.cache', 'ms-playwright');
  let entries = [];
  try {
    entries = await readdir(cacheDir);
  } catch {
    return null;
  }
  const dirs = entries
    .filter((name) => name.startsWith('chromium-'))
    .sort((a, b) => Number(b.split('-')[1]) - Number(a.split('-')[1]));
  for (const dir of dirs) {
    for (const rel of [
      ['chrome-linux64', 'chrome'],
      ['chrome-linux', 'chrome'],
    ]) {
      const candidate = path.join(cacheDir, dir, ...rel);
      if (await isExecutable(candidate)) return candidate;
    }
  }
  return null;
}

async function findInPuppeteerCache() {
  const cacheDir = path.join(os.homedir(), '.cache', 'puppeteer', 'chrome');
  let entries = [];
  try {
    entries = await readdir(cacheDir);
  } catch {
    return null;
  }
  const dirs = entries
    .filter((name) => name.startsWith('linux-'))
    .sort((a, b) => Number(b.split('-')[1]) - Number(a.split('-')[1]));
  for (const dir of dirs) {
    for (const rel of [
      ['chrome-linux64', 'chrome'],
      ['chrome-linux', 'chrome'],
    ]) {
      const candidate = path.join(cacheDir, dir, ...rel);
      if (await isExecutable(candidate)) return candidate;
    }
  }
  return null;
}

export async function findChrome() {
  if (process.env.CHROME_BIN) {
    if (await isExecutable(process.env.CHROME_BIN)) return process.env.CHROME_BIN;
    throw new Error(`CHROME_BIN não aponta para um executável: ${process.env.CHROME_BIN}`);
  }

  const names = ['google-chrome', 'google-chrome-stable', 'chromium', 'chromium-browser', 'chrome'];
  for (const name of names) {
    for (const dir of (process.env.PATH || '').split(path.delimiter)) {
      if (!dir) continue;
      const candidate = path.join(dir, name);
      if (await isExecutable(candidate)) return candidate;
    }
  }

  for (const finder of [findInPlaywrightCache, findInPuppeteerCache]) {
    const candidate = await finder();
    if (candidate) return candidate;
  }

  throw new Error(
    'Chrome/Chromium não encontrado. Instale o Chrome/Chromium ou defina CHROME_BIN=/caminho/do/chrome.',
  );
}

class CdpClient {
  constructor(ws) {
    this.ws = ws;
    this.nextId = 1;
    this.pending = new Map();
    this.waiters = new Set();

    ws.addEventListener('message', (event) => {
      const msg = JSON.parse(typeof event.data === 'string' ? event.data : event.data.toString());
      if (msg.id) {
        const pending = this.pending.get(msg.id);
        if (!pending) return;
        this.pending.delete(msg.id);
        if (msg.error) {
          pending.reject(new Error(`CDP ${pending.method}: ${msg.error.message}`));
        } else {
          pending.resolve(msg.result);
        }
        return;
      }
      if (msg.method) {
        for (const waiter of [...this.waiters]) {
          if (waiter.method === msg.method && waiter.sessionId === msg.sessionId) {
            clearTimeout(waiter.timer);
            this.waiters.delete(waiter);
            waiter.resolve(msg.params);
          }
        }
      }
    });

    ws.addEventListener('close', () => {
      for (const pending of this.pending.values()) {
        pending.reject(new Error(`CDP ${pending.method}: conexão encerrada`));
      }
      this.pending.clear();
      for (const waiter of this.waiters) {
        clearTimeout(waiter.timer);
        waiter.reject(new Error(`CDP aguardando evento ${waiter.method}: conexão encerrada`));
      }
      this.waiters.clear();
    });
  }

  send(method, params = {}, sessionId) {
    const id = this.nextId++;
    return new Promise((resolve, reject) => {
      this.pending.set(id, { resolve, reject, method });
      const payload = { id, method, params };
      if (sessionId) payload.sessionId = sessionId;
      this.ws.send(JSON.stringify(payload));
    });
  }

  waitForEvent(method, sessionId, timeoutMs = 60000) {
    return new Promise((resolve, reject) => {
      const waiter = { method, sessionId, resolve, reject, timer: null };
      waiter.timer = setTimeout(() => {
        this.waiters.delete(waiter);
        reject(new Error(`Tempo esgotado aguardando evento CDP ${method}`));
      }, timeoutMs);
      this.waiters.add(waiter);
    });
  }
}

export async function launchBrowser() {
  const chrome = await findChrome();
  const userDataDir = await mkdtemp(path.join(os.tmpdir(), 'retome-design-chrome-'));
  const stderr = [];
  const child = spawn(
    chrome,
    [
      '--headless=new',
      '--no-sandbox',
      '--disable-gpu',
      '--disable-dev-shm-usage',
      '--hide-scrollbars',
      '--no-first-run',
      '--no-default-browser-check',
      '--disable-extensions',
      '--disable-sync',
      '--mute-audio',
      '--remote-debugging-port=0',
      `--user-data-dir=${userDataDir}`,
      'about:blank',
    ],
    { stdio: ['ignore', 'ignore', 'pipe'] },
  );
  child.stderr.on('data', (chunk) => {
    stderr.push(chunk.toString());
  });
  let spawnError = null;
  child.on('error', (error) => {
    spawnError = error;
  });

  let port = null;
  let wsPath = null;
  try {
    const portFile = path.join(userDataDir, 'DevToolsActivePort');
    for (let attempt = 0; attempt < 150; attempt++) {
      if (spawnError) throw spawnError;
      if (child.exitCode !== null) {
        throw new Error(
          `Chrome encerrou antes de iniciar (código ${child.exitCode}): ${stderr.join('').slice(-500)}`,
        );
      }
      try {
        const text = await readFile(portFile, 'utf8');
        const lines = text.trim().split('\n');
        if (lines.length >= 2 && lines[0] && lines[1]) {
          port = Number(lines[0].trim());
          wsPath = lines[1].trim();
          break;
        }
      } catch {
        // ainda iniciando
      }
      await sleep(100);
    }
    if (!port || !wsPath) {
      throw new Error(
        `Chrome não abriu a porta de depuração em 15 s: ${stderr.join('').slice(-500)}`,
      );
    }

    const ws = new WebSocket(`ws://127.0.0.1:${port}${wsPath}`);
    await new Promise((resolve, reject) => {
      ws.addEventListener('open', resolve, { once: true });
      ws.addEventListener('error', () => reject(new Error('Falha ao conectar ao CDP do Chrome')), {
        once: true,
      });
    });
    const client = new CdpClient(ws);
    const exitPromise = new Promise((resolve) => {
      if (child.exitCode !== null) resolve();
      else child.once('exit', resolve);
    });

    return {
      client,
      close: async () => {
        try {
          await client.send('Browser.close');
        } catch {
          // o processo pode encerrar antes de responder
        }
        try {
          ws.close();
        } catch {
          // ignorar
        }
        await Promise.race([exitPromise, sleep(3000)]);
        if (child.exitCode === null) child.kill('SIGKILL');
        await rm(userDataDir, { recursive: true, force: true });
      },
    };
  } catch (error) {
    if (child.exitCode === null) child.kill('SIGKILL');
    await rm(userDataDir, { recursive: true, force: true });
    throw error;
  }
}

export async function openPage(client) {
  const { targetId } = await client.send('Target.createTarget', { url: 'about:blank' });
  const { sessionId } = await client.send('Target.attachToTarget', { targetId, flatten: true });
  return {
    targetId,
    send: (method, params = {}) => client.send(method, params, sessionId),
    waitForEvent: (method, timeoutMs = 60000) =>
      client.waitForEvent(method, sessionId, timeoutMs),
    close: async () => {
      try {
        await client.send('Target.closeTarget', { targetId });
      } catch {
        // ignorar
      }
    },
  };
}

export async function evaluate(page, expression) {
  const result = await page.send('Runtime.evaluate', {
    expression,
    awaitPromise: true,
    returnByValue: true,
  });
  if (result.exceptionDetails) {
    const detail =
      result.exceptionDetails.exception?.description ||
      result.exceptionDetails.text ||
      'erro desconhecido';
    throw new Error(`Erro ao executar JavaScript na página: ${detail}`);
  }
  return result.result?.value;
}

export function validarHex(hex, nome) {
  if (!/^#[0-9a-fA-F]{6}$/.test(hex)) {
    throw new Error(`${nome} deve ser uma cor hexadecimal #RRGGBB; recebido: ${hex}`);
  }
  return hex.toUpperCase();
}

// Converte um JPEG embutido (placeholder do Caco com fundo bege) em PNG com
// transparência e tinta sólida. A intensidade da tinta vira canal alfa pela
// luminância, preservando o traço; o resultado é reduzido para sizePx.
export async function converterJpegParaTinta(page, jpegBuffer, sizePx, inkHex) {
  const ink = validarHex(inkHex, 'tinta');
  const dataUrl = `data:image/jpeg;base64,${jpegBuffer.toString('base64')}`;
  const expression = `(async () => {
    const img = new Image();
    img.src = ${JSON.stringify(dataUrl)};
    await img.decode();
    const width = img.naturalWidth;
    const height = img.naturalHeight;
    const original = document.createElement('canvas');
    original.width = width;
    original.height = height;
    const ctx = original.getContext('2d', { willReadFrequently: true });
    ctx.drawImage(img, 0, 0);
    const imageData = ctx.getImageData(0, 0, width, height);
    const pixels = imageData.data;
    const r = parseInt(${JSON.stringify(ink.slice(1, 3))}, 16);
    const g = parseInt(${JSON.stringify(ink.slice(3, 5))}, 16);
    const b = parseInt(${JSON.stringify(ink.slice(5, 7))}, 16);
    for (let i = 0; i < pixels.length; i += 4) {
      const lum = 0.299 * pixels[i] + 0.587 * pixels[i + 1] + 0.114 * pixels[i + 2];
      const alpha = Math.round(Math.max(0, Math.min(255, (215 - lum) * 1.4)));
      pixels[i] = r;
      pixels[i + 1] = g;
      pixels[i + 2] = b;
      pixels[i + 3] = alpha;
    }
    ctx.putImageData(imageData, 0, 0);
    const resized = document.createElement('canvas');
    resized.width = ${sizePx};
    resized.height = ${sizePx};
    const out = resized.getContext('2d');
    out.imageSmoothingEnabled = true;
    out.imageSmoothingQuality = 'high';
    out.drawImage(original, 0, 0, width, height, 0, 0, ${sizePx}, ${sizePx});
    return resized.toDataURL('image/png');
  })()`;
  const out = await evaluate(page, expression);
  if (typeof out !== 'string' || !out.startsWith('data:image/png;base64,')) {
    throw new Error('Conversão da imagem não retornou um PNG válido');
  }
  return out;
}

export async function renderizarHtml(page, inputPath, outputPath, options = {}) {
  const width = options.width ?? 390;
  const initialHeight = options.initialHeight ?? 884;
  const waitMs = options.waitMs ?? 600;
  const url = pathToFileURL(path.resolve(inputPath)).href;

  await page.send('Page.enable');
  await page.send('Runtime.enable');
  await page.send('Emulation.setDeviceMetricsOverride', {
    width,
    height: initialHeight,
    deviceScaleFactor: 1,
    mobile: false,
  });

  const loaded = page.waitForEvent('Page.loadEventFired', 60000);
  await page.send('Page.navigate', { url });
  await loaded;

  const dims = await evaluate(
    page,
    `(async () => {
      await document.fonts.ready;
      await new Promise((resolve) => setTimeout(resolve, ${waitMs}));
      return {
        width: document.documentElement.scrollWidth,
        height: document.documentElement.scrollHeight,
      };
    })()`,
  );
  if (!dims || !dims.height) throw new Error(`Não foi possível medir a página ${inputPath}`);

  const shot = await page.send('Page.captureScreenshot', {
    format: 'png',
    fromSurface: true,
    captureBeyondViewport: true,
    clip: { x: 0, y: 0, width, height: dims.height, scale: 1 },
  });
  await writeFile(outputPath, Buffer.from(shot.data, 'base64'));
  return { width, height: dims.height };
}
