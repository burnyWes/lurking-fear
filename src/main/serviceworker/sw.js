const CACHE = 'lurking-fear-precache';
const PRECACHE = @PRECACHE@;

const scope = new URL(self.registration.scope);
const startPageUrl = new URL('index.html', scope).href;
const revisionKeyByUrl = new Map(
  PRECACHE.map((entry) => [
    new URL(entry.path, scope).href,
    new URL(`${entry.path}?rev=${entry.revision}`, scope).href,
  ]),
);

self.addEventListener('install', (event) => {
  event.waitUntil(storeMissingRevisions());
});

self.addEventListener('activate', (event) => {
  event.waitUntil(deleteOutdatedRevisions().then(() => self.clients.claim()));
});

self.addEventListener('message', (event) => {
  if (event.data && event.data.type === 'SKIP_WAITING') {
    self.skipWaiting();
  }
});

self.addEventListener('fetch', (event) => {
  const key = revisionKeyFor(event.request);
  if (key) {
    event.respondWith(respondFromPrecache(event.request, key));
  }
});

async function storeMissingRevisions() {
  const cache = await caches.open(CACHE);
  await Promise.all(
    Array.from(revisionKeyByUrl, async ([url, key]) => {
      if (await cache.match(key)) {
        return;
      }
      const response = await fetch(new Request(url, { cache: 'reload' }));
      if (!response.ok) {
        throw new Error(`${url}: ${response.status}`);
      }
      await cache.put(key, response);
    }),
  );
}

async function deleteOutdatedRevisions() {
  const cache = await caches.open(CACHE);
  const currentKeys = new Set(revisionKeyByUrl.values());
  const storedRequests = await cache.keys();
  await Promise.all(
    storedRequests
      .filter((request) => !currentKeys.has(request.url))
      .map((request) => cache.delete(request)),
  );
}

function revisionKeyFor(request) {
  if (request.method !== 'GET') {
    return undefined;
  }
  if (request.mode === 'navigate') {
    return revisionKeyByUrl.get(startPageUrl);
  }
  const url = new URL(request.url);
  url.search = '';
  url.hash = '';
  return revisionKeyByUrl.get(url.href);
}

async function respondFromPrecache(request, key) {
  const cache = await caches.open(CACHE);
  const stored = await cache.match(key);
  if (!stored) {
    return fetch(request);
  }
  const range = request.headers.get('Range');
  return range ? partialResponse(stored, range) : stored;
}

// Safari streams <audio> in byte ranges and refuses a complete 200 answer from a
// service worker: https://developer.chrome.com/docs/workbox/serving-cached-audio-and-video
async function partialResponse(stored, rangeHeader) {
  const body = await stored.blob();
  const range = parseRange(rangeHeader, body.size);
  if (!range) {
    return new Response(null, {
      status: 416,
      statusText: 'Range Not Satisfiable',
      headers: { 'Content-Range': `bytes */${body.size}` },
    });
  }
  const part = body.slice(range.start, range.end + 1);
  const headers = new Headers({
    'Accept-Ranges': 'bytes',
    'Content-Range': `bytes ${range.start}-${range.end}/${body.size}`,
    'Content-Length': String(part.size),
  });
  const contentType = stored.headers.get('Content-Type');
  if (contentType) {
    headers.set('Content-Type', contentType);
  }
  return new Response(part, { status: 206, statusText: 'Partial Content', headers });
}

function parseRange(header, size) {
  const match = /^bytes=(\d*)-(\d*)$/.exec(header.trim());
  if (!match || (match[1] === '' && match[2] === '')) {
    return undefined;
  }
  const lastByte = size - 1;
  const start = match[1] === '' ? Math.max(size - Number(match[2]), 0) : Number(match[1]);
  const end = match[1] === '' || match[2] === '' ? lastByte : Math.min(Number(match[2]), lastByte);
  return start <= end ? { start, end } : undefined;
}
