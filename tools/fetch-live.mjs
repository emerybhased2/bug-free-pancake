#!/usr/bin/env node
// Crawl live https://mope.io and mirror its .html/.js/.css/images/audio/fonts into ./live/
// Usage: node tools/fetch-live.mjs [outDir=live] [origin=https://mope.io]
// Same-origin only. Follows refs found in HTML attributes, CSS url(...) and string literals in JS.
import { mkdir, writeFile } from 'node:fs/promises';
import { dirname, join, extname } from 'node:path';

const out = process.argv[2] || 'live';
const origin = new URL(process.argv[3] || 'https://mope.io');
const EXT = /\.(html?|js|mjs|css|json|png|jpe?g|gif|svg|webp|ico|mp3|ogg|wav|woff2?|ttf|otf|mp4|webm|txt|xml|webmanifest|map)$/i;
const seen = new Set(), queue = [new URL('/', origin).href], failed = [];

function refsFrom(text, base) {
  const found = new Set();
  const add = (s) => {
    if (!s || /^(data:|blob:|javascript:|mailto:|#)/i.test(s)) return;
    try {
      const u = new URL(s.replace(/\\\//g, '/'), base);
      u.hash = '';
      if (u.origin !== origin.origin) return;
      if (u.pathname === '/' || EXT.test(u.pathname)) found.add(u.href);
    } catch {}
  };
  for (const m of text.matchAll(/\b(?:src|href|data-src|poster)\s*=\s*["']([^"']+)["']/gi)) add(m[1]);
  for (const m of text.matchAll(/url\(\s*["']?([^"')]+)["']?\s*\)/gi)) add(m[1]);
  for (const m of text.matchAll(/@import\s+["']([^"']+)["']/gi)) add(m[1]);
  // string literals in JS that look like asset paths
  for (const m of text.matchAll(/["'`]((?:\.{0,2}\/)?[\w\-./@%]+\.(?:html?|js|css|json|png|jpe?g|gif|svg|webp|ico|mp3|ogg|wav|woff2?|ttf|mp4|webm))(?:\?[^"'`]*)?["'`]/gi)) add(m[1]);
  return found;
}

function localPath(u) {
  let p = decodeURIComponent(u.pathname);
  if (p.endsWith('/')) p += 'index.html';
  return join(out, p);
}

async function get(url) {
  const r = await fetch(url, { headers: { 'user-agent': 'Mozilla/5.0 (mope-mirror script)' }, redirect: 'follow' });
  if (!r.ok) throw new Error(`${r.status}`);
  return { buf: Buffer.from(await r.arrayBuffer()), type: r.headers.get('content-type') || '' };
}

while (queue.length) {
  const url = queue.shift();
  const key = url.split('?')[0];
  if (seen.has(key)) continue;
  seen.add(key);
  try {
    const { buf, type } = await get(url);
    const u = new URL(url);
    const file = localPath(u);
    await mkdir(dirname(file), { recursive: true });
    await writeFile(file, buf);
    console.log(`ok   ${String(buf.length).padStart(9)}  ${u.pathname}`);
    if (/text|javascript|json|css|xml/.test(type) || /\.(html?|js|css|json)$/i.test(u.pathname) || u.pathname === '/') {
      for (const r of refsFrom(buf.toString('utf8'), u)) if (!seen.has(r.split('?')[0])) queue.push(r);
    }
  } catch (e) {
    failed.push(`${url} (${e.message})`);
    console.log(`FAIL ${url} ${e.message}`);
  }
}
console.log(`\nDone: ${seen.size - failed.length} files -> ${out}/, ${failed.length} failed`);
if (failed.length) await writeFile(join(out, '_failed.txt'), failed.join('\n') + '\n');
