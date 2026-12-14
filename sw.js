// Modo Héroe · service worker
const VERSION = 'mh-v10';
const SHELL = ['./', './index.html', './manifest.webmanifest', './icons/icon-192.png', './icons/icon-512.png', './icons/badge-96.png', './icons/apple-touch-icon.png'];

self.addEventListener('install', e => {
  e.waitUntil(caches.open(VERSION).then(c => c.addAll(SHELL)).then(() => self.skipWaiting()));
});

self.addEventListener('activate', e => {
  e.waitUntil(caches.keys().then(keys => Promise.all(keys.filter(k => k !== VERSION && k !== 'mh-state' && k !== 'mh-fonts').map(k => caches.delete(k)))).then(() => self.clients.claim()));
});

self.addEventListener('fetch', e => {
  const url = new URL(e.request.url);
  if (e.request.method !== 'GET') return;
  // Fuentes de Google: primero caché, para que funcione sin conexión
  if (url.host === 'fonts.googleapis.com' || url.host === 'fonts.gstatic.com') {
    e.respondWith(caches.open('mh-fonts').then(async c => {
      const hit = await c.match(e.request);
      if (hit) return hit;
      const res = await fetch(e.request);
      if (res.ok || res.type === 'opaque') c.put(e.request, res.clone());
      return res;
    }));
    return;
  }
  if (url.origin !== location.origin) return;
  // App: red primero (para recibir actualizaciones), caché si no hay conexión
  e.respondWith(fetch(e.request).then(res => {
    if (res.ok) { const copy = res.clone(); caches.open(VERSION).then(c => c.put(e.request, copy)); }
    return res;
  }).catch(() => caches.match(e.request).then(r => r || caches.match('./index.html'))));
});

// Al tocar una notificación, abre o enfoca la app
self.addEventListener('notificationclick', e => {
  e.notification.close();
  const target = new URL((e.notification.data && e.notification.data.url) || './', self.registration.scope).href;
  e.waitUntil(self.clients.matchAll({ type: 'window', includeUncontrolled: true }).then(list => {
    for (const c of list) { if ('focus' in c) return c.focus(); }
    return self.clients.openWindow(target);
  }));
});

// Sincronización periódica (Chrome Android con la app instalada): recordatorio aunque la app esté cerrada
const pad = n => String(n).padStart(2, '0');
const dk = d => d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate());
async function checkReminders() {
  const c = await caches.open('mh-state');
  const r = await c.match(new URL('mh-state.json', self.registration.scope).href);
  if (!r) return;
  const s = await r.json();
  if (!s.on) return;
  const now = new Date(), t = dk(now), m = now.getHours() * 60 + now.getMinutes();
  const sent = s.notified || {};
  const jobs = [];
  for (const a of s.acts || []) {
    if (!a.time || a.last === t || (a.dow.length && !a.dow.includes(now.getDay()))) continue;
    const [h, mm] = a.time.split(':').map(Number), tm = h * 60 + mm;
    if (m >= tm && m <= tm + 180 && !sent[t + ':act:' + a.id]) {
      sent[t + ':act:' + a.id] = 1;
      jobs.push(['act:' + a.id, 'Pendiente: ' + a.name, 'Aún estás a tiempo de hacerlo hoy.']);
    }
  }
  const [sh, sm] = (s.streakTime || '21:00').split(':').map(Number);
  if (s.streak > 0 && !(s.active || []).includes(t) && m >= sh * 60 + sm && !sent[t + ':streak']) {
    sent[t + ':streak'] = 1;
    jobs.push(['streak', 'Tu racha de ' + s.streak + ' días está en peligro', 'Haz algo pequeño hoy. Una misión de 5 minutos basta.']);
  }
  s.notified = sent;
  await c.put(new URL('mh-state.json', self.registration.scope).href, new Response(JSON.stringify(s), { headers: { 'Content-Type': 'application/json' } }));
  for (const [tag, title, body] of jobs) {
    await self.registration.showNotification(title, { body, tag, icon: 'icons/icon-192.png', badge: 'icons/badge-96.png', data: { url: './' } });
  }
}
self.addEventListener('periodicsync', e => { if (e.tag === 'mh-reminder') e.waitUntil(checkReminders()); });
self.addEventListener('message', e => { if (e.data === 'check') e.waitUntil(checkReminders()); });
