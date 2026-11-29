import { CONFIG } from './config.js';
import { api } from './api.js';
import { session } from './session.js';

const root = document.querySelector('#app');
const dialog = document.querySelector('#dialog');
const ROUTES = ['cartelera', 'funciones', 'salas', 'compras', 'butacas'];
const CLASIFICACIONES = ['TODOS', '+7', '+12', '+15', '+18'];
const TIPOS = { DOS_D: '2D', TRES_D: '3D', IMAX: 'IMAX' };

const state = {
  auth: null, route: 'cartelera', authMode: 'login',
  generos: [], peliculas: [], salas: [], funciones: [], compras: [],
  genero: '', filtradas: null, busqueda: '', alcance: 'mias',
  seleccion: { funcion: null, sala: null, asientos: new Set() },
  loading: false, error: '',
};
let generation = 0;

const money = value => new Intl.NumberFormat(CONFIG.locale, { style: 'currency', currency: CONFIG.currency, maximumFractionDigits: 0 }).format(Number(value));
const esc = value => String(value ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[c]);
const isAdmin = () => state.auth?.role === 'ADMIN';
const fecha = value => new Intl.DateTimeFormat(CONFIG.locale, { weekday: 'short', day: 'numeric', month: 'short' }).format(new Date(value));
const hora = value => new Intl.DateTimeFormat(CONFIG.locale, { hour: 'numeric', minute: '2-digit' }).format(new Date(value));
const duracion = minutos => `${Math.floor(minutos / 60)} h ${String(minutos % 60).padStart(2, '0')} min`;
const tono = valor => (Number(valor) * 67) % 360;
const asientoKey = (fila, numero) => `${fila}-${numero}`;

const paths = {
  film: '<rect x="3" y="4" width="18" height="16" rx="2"/><path d="M7 4v16M17 4v16M3 9h4M3 15h4M17 9h4M17 15h4"/>',
  clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
  screen: '<rect x="2" y="4" width="20" height="13" rx="2"/><path d="M8 21h8M12 17v4"/>',
  ticket: '<path d="M3 8a2 2 0 0 0 0 4v4h18v-4a2 2 0 0 0 0-4V4H3Z" transform="translate(0 2)"/><path d="M14 6v12" stroke-dasharray="2 2"/>',
  plus: '<path d="M12 5v14M5 12h14"/>',
  close: '<path d="m6 6 12 12M6 18 18 6"/>',
  logout: '<path d="M9 3H4v18h5M9 12h12m-4-4 4 4-4 4"/>',
  search: '<circle cx="10.5" cy="10.5" r="6.5"/><path d="m16 16 5 5"/>',
  seat: '<path d="M6 11V6a2 2 0 0 1 2-2h8a2 2 0 0 1 2 2v5M4 11h16v5H4zM6 16v4M18 16v4"/>',
  back: '<path d="M15 6l-6 6 6 6"/>',
  refresh: '<path d="M20 7a9 9 0 1 0 1 9M20 3v5h-5"/>',
};
function icon(name) { return `<svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${paths[name]}</svg>`; }
function brand() { return `<span class="brand-mark">${icon('film')}</span><span class="brand-word">Cine<b>Campus</b></span>`; }
function notify(message, type = 'success') {
  const toast = document.createElement('div');
  toast.className = `toast ${type}`;
  toast.textContent = message;
  document.querySelector('#toasts').append(toast);
  setTimeout(() => toast.remove(), 6000);
}
function empty(title, body) { return `<div class="empty">${icon('film')}<h3>${esc(title)}</h3><p>${esc(body)}</p></div>`; }
function openDialog(content) {
  dialog.innerHTML = `<button class="icon-btn dialog-close" data-action="close-dialog" aria-label="Cerrar">${icon('close')}</button>${content}`;
  if (!dialog.open) dialog.showModal();
}
function closeDialog() { if (dialog.open) dialog.close(); }
dialog.addEventListener('click', event => { if (event.target === dialog) closeDialog(); });
function go(route) { if (location.hash.slice(1) === route) render(); else location.hash = route; }

function poster(pelicula, size = '') {
  return `<div class="poster ${size}" style="--h:${tono(pelicula.id)}"><span class="poster-rating">${esc(pelicula.clasificacion)}</span><span class="poster-letter">${esc(pelicula.titulo.charAt(0).toUpperCase())}</span><span class="poster-title">${esc(pelicula.titulo)}</span></div>`;
}

function authView() {
  const register = state.authMode === 'register';
  root.innerHTML = `<div class="auth-layout">
    <section class="auth-hero">
      <a class="brand" href="#cartelera">${brand()}</a>
      <div class="auth-hero-copy">
        <span class="eyebrow">LUCES, CÁMARA, BUTACA</span>
        <h1>Tu próxima película<br>empieza aquí.</h1>
        <p>Mira la cartelera, elige tu función y escoge tus asientos en segundos.</p>
      </div>
      <div class="auth-seats" aria-hidden="true">${Array.from({ length: 40 }, (_, i) => `<span class="${[12, 13, 26, 27].includes(i) ? 'on' : ''}"></span>`).join('')}</div>
    </section>
    <main class="auth-panel">
      <div class="auth-card">
        <h2>${register ? 'Crea tu cuenta' : 'Bienvenido de vuelta'}</h2>
        <p class="muted">${register ? 'Regístrate para comprar tus boletos.' : 'Inicia sesión para continuar.'}</p>
        <div class="tabs">
          <button data-action="auth-mode" data-value="login" class="${!register ? 'active' : ''}">Iniciar sesión</button>
          <button data-action="auth-mode" data-value="register" class="${register ? 'active' : ''}">Crear cuenta</button>
        </div>
        <form id="auth-form">
          <div data-form-error></div>
          ${register ? '<label>Nombre<input name="nombre" autocomplete="name" maxlength="150" placeholder="¿Cómo te llamas?" required></label>' : ''}
          <label>Correo electrónico<input type="email" name="email" autocomplete="username" maxlength="254" placeholder="tu@correo.com" required></label>
          <label>Contraseña<input type="password" name="password" autocomplete="${register ? 'new-password' : 'current-password'}" minlength="${register ? 12 : 1}" maxlength="72" placeholder="${register ? 'Mínimo 12 caracteres' : 'Tu contraseña'}" required></label>
          <button class="button primary full" type="submit">${register ? 'Crear mi cuenta' : 'Entrar'}</button>
        </form>
        <p class="muted small">Tu sesión vive solo en esta pestaña. Si recargas, vuelve a iniciar sesión.</p>
      </div>
    </main>
  </div>`;
}

function navItem(route, label, symbol) {
  const active = state.route === route || (route === 'funciones' && state.route === 'butacas');
  return `<a href="#${route}" class="nav-item ${active ? 'active' : ''}">${icon(symbol)}<span>${label}</span></a>`;
}
function shell(content) {
  root.innerHTML = `<header class="topbar">
    <a class="brand" href="#cartelera">${brand()}</a>
    <nav aria-label="Navegación principal">
      ${navItem('cartelera', 'Cartelera', 'film')}
      ${navItem('funciones', 'Funciones', 'clock')}
      ${navItem('salas', 'Salas', 'screen')}
      ${navItem('compras', isAdmin() ? 'Compras' : 'Mis boletos', 'ticket')}
    </nav>
    <div class="user">
      <span class="role ${isAdmin() ? 'admin' : ''}">${isAdmin() ? 'ADMIN' : 'CLIENTE'}</span>
      <span class="user-email" title="${esc(state.auth.email)}">${esc(state.auth.email)}</span>
      <button class="icon-btn" data-action="logout" aria-label="Cerrar sesión">${icon('logout')}</button>
    </div>
  </header>
  <main id="main" class="page">${content}</main>`;
}
function heading(eyebrow, title, text, action = '') {
  return `<section class="page-heading"><div><span class="eyebrow">${eyebrow}</span><h1>${title}</h1><p class="muted">${text}</p></div>${action}</section>`;
}

function peliculasVisibles() {
  const base = state.genero ? (state.filtradas || []) : state.peliculas;
  const q = state.busqueda.toLocaleLowerCase('es');
  return base.filter(p => `${p.titulo} ${p.nombreGenero}`.toLocaleLowerCase('es').includes(q));
}
function peliculaCard(p) {
  const count = state.funciones.filter(f => f.peliculaId === p.id).length;
  return `<article class="movie-card">
    <button class="movie-button" data-action="pelicula-detalle" data-id="${p.id}" aria-label="Ver ${esc(p.titulo)}">${poster(p)}</button>
    <div class="movie-info">
      <h3>${esc(p.titulo)}</h3>
      <p>${esc(p.nombreGenero)} · ${duracion(p.duracionMinutos)}</p>
      <span class="pill ${count ? 'ok' : ''}">${count ? `${count} ${count === 1 ? 'función' : 'funciones'}` : 'Sin funciones'}</span>
    </div>
  </article>`;
}
function carteleraView() {
  const destacada = state.peliculas.find(p => state.funciones.some(f => f.peliculaId === p.id)) || state.peliculas[0];
  const acciones = isAdmin() ? `<div class="actions"><button class="button ghost" data-action="nuevo-genero">${icon('plus')}Género</button><button class="button primary" data-action="nueva-pelicula">${icon('plus')}Película</button></div>` : '';
  const hero = destacada ? `<section class="hero" style="--h:${tono(destacada.id)}">
      <div class="hero-copy">
        <span class="eyebrow">EN CARTELERA</span>
        <h1>${esc(destacada.titulo)}</h1>
        <p>${esc(destacada.nombreGenero)} · ${duracion(destacada.duracionMinutos)} · ${esc(destacada.clasificacion)}</p>
        <button class="button primary" data-action="pelicula-detalle" data-id="${destacada.id}">${icon('ticket')}Ver funciones</button>
      </div>
      ${poster(destacada, 'large')}
    </section>` : '';
  const lista = peliculasVisibles();
  return `${hero}${heading('CARTELERA', 'Películas', 'Elige una película para ver sus funciones.', acciones)}
    <div class="toolbar">
      <label class="search">${icon('search')}<input id="buscar" placeholder="Buscar por título o género" value="${esc(state.busqueda)}" aria-label="Buscar películas"></label>
    </div>
    <div class="chips">
      <button class="chip ${!state.genero ? 'active' : ''}" data-action="filtrar-genero" data-id="">Todas <small>${state.peliculas.length}</small></button>
      ${state.generos.map(g => `<button class="chip ${state.genero === String(g.id) ? 'active' : ''}" data-action="filtrar-genero" data-id="${g.id}">${esc(g.nombre)}</button>`).join('')}
    </div>
    <div class="movie-grid" id="movie-grid">${lista.length ? lista.map(peliculaCard).join('') : empty('No hay películas para mostrar.', isAdmin() ? 'Crea un género y luego tu primera película.' : 'Pronto habrá estrenos aquí.')}</div>`;
}

function funcionRow(f) {
  const pelicula = state.peliculas.find(p => p.id === f.peliculaId);
  const sala = state.salas.find(s => s.id === f.salaId);
  return `<article class="function-row">
    ${pelicula ? poster(pelicula, 'small') : ''}
    <div class="function-main"><h3>${esc(f.tituloPelicula)}</h3><p>${esc(f.nombreSala)}${sala ? ` · <span class="tag">${TIPOS[sala.tipo] || esc(sala.tipo)}</span>` : ''}</p></div>
    <div class="function-when"><strong>${hora(f.fechaHora)}</strong><span>${fecha(f.fechaHora)}</span></div>
    <div class="function-price">${money(f.precio)}</div>
    <button class="button primary" data-action="elegir-asientos" data-id="${f.id}">${icon('seat')}Elegir asientos</button>
  </article>`;
}
function funcionesView() {
  const lista = [...state.funciones].sort((a, b) => new Date(a.fechaHora) - new Date(b.fechaHora));
  const accion = isAdmin() ? `<button class="button primary" data-action="nueva-funcion">${icon('plus')}Nueva función</button>` : '';
  return heading('PROGRAMACIÓN', 'Funciones', 'Todas las funciones programadas, de la más próxima a la más lejana.', accion)
    + `<div class="function-list">${lista.length ? lista.map(funcionRow).join('') : empty('Aún no hay funciones.', isAdmin() ? 'Crea una función eligiendo película, sala, fecha y precio.' : 'Vuelve pronto.')}</div>`;
}

function salasView() {
  const accion = isAdmin() ? `<button class="button primary" data-action="nueva-sala">${icon('plus')}Nueva sala</button>` : '';
  return heading('NUESTRAS SALAS', 'Salas', 'Conoce el tamaño y el formato de cada sala.', accion)
    + `<div class="room-grid">${state.salas.length ? state.salas.map(s => `<article class="room-card">
        <div class="room-top"><span class="tag big">${TIPOS[s.tipo] || esc(s.tipo)}</span><span class="muted">Sala #${s.id}</span></div>
        <h3>${esc(s.nombre)}</h3>
        <div class="room-mini" style="--cols:${Math.min(s.asientosPorFila, 20)}">${Array.from({ length: Math.min(s.filas, 10) * Math.min(s.asientosPorFila, 20) }, () => '<span></span>').join('')}</div>
        <div class="room-stats"><div><strong>${s.filas}</strong><span>filas</span></div><div><strong>${s.asientosPorFila}</strong><span>por fila</span></div><div><strong>${s.filas * s.asientosPorFila}</strong><span>asientos</span></div></div>
      </article>`).join('') : empty('Aún no hay salas.', isAdmin() ? 'Crea la primera sala.' : 'Vuelve pronto.')}</div>`;
}

function asientosMios() {
  const funcionId = state.seleccion.funcion?.id;
  const mios = new Set();
  state.compras.forEach(c => (c.boletos || []).forEach(b => { if (b.funcionId === funcionId) mios.add(asientoKey(b.fila, b.numero)); }));
  return mios;
}
function butacasView() {
  const { funcion, sala, asientos } = state.seleccion;
  if (!funcion || !sala) return empty('Elige una función primero.', 'Ve a Funciones y selecciona una.');
  const mios = asientosMios();
  const filas = Array.from({ length: sala.filas }, (_, i) => i + 1);
  const numeros = Array.from({ length: sala.asientosPorFila }, (_, i) => i + 1);
  const elegidos = [...asientos].sort((a, b) => { const [fa, na] = a.split('-').map(Number); const [fb, nb] = b.split('-').map(Number); return fa - fb || na - nb; });
  const subtotal = elegidos.length * Number(funcion.precio);
  return `<button class="text-button back" data-action="volver-funciones">${icon('back')}Volver a funciones</button>
    <section class="booking">
      <div class="booking-room">
        <div class="booking-head"><span class="eyebrow">${esc(sala.nombre)} · ${TIPOS[sala.tipo] || esc(sala.tipo)}</span><h1>${esc(funcion.tituloPelicula)}</h1><p class="muted">${fecha(funcion.fechaHora)} · ${hora(funcion.fechaHora)} · ${money(funcion.precio)} por boleto</p></div>
        <div class="screen">PANTALLA</div>
        <div class="seat-map" style="--cols:${sala.asientosPorFila}">
          ${filas.map(f => `<span class="row-label">${f}</span>${numeros.map(n => {
            const key = asientoKey(f, n);
            if (mios.has(key)) return `<button class="seat mine" disabled aria-label="Fila ${f}, asiento ${n}: ya es tuyo"></button>`;
            const on = asientos.has(key);
            return `<button class="seat ${on ? 'selected' : ''}" data-action="toggle-asiento" data-key="${key}" aria-pressed="${on}" aria-label="Fila ${f}, asiento ${n}"></button>`;
          }).join('')}<span class="row-label">${f}</span>`).join('')}
        </div>
        <div class="legend"><span><i class="seat"></i>Disponible</span><span><i class="seat selected"></i>Seleccionado</span><span><i class="seat mine"></i>Ya comprado por ti</span></div>
      </div>
      <aside class="booking-summary">
        <span class="eyebrow">TU SELECCIÓN</span>
        <h2>${elegidos.length ? `${elegidos.length} ${elegidos.length === 1 ? 'boleto' : 'boletos'}` : 'Elige tus asientos'}</h2>
        <div class="seat-tags">${elegidos.map(k => { const [f, n] = k.split('-'); return `<span>F${f} · A${n}</span>`; }).join('') || '<p class="muted">Toca un asiento del mapa para agregarlo.</p>'}</div>
        <div class="summary-line"><span>Subtotal estimado</span><strong>${money(subtotal)}</strong></div>
        <p class="muted small">El total final lo calcula el servidor. Si eres estudiante, ahí se aplica tu descuento.</p>
        <button class="button primary full" data-action="confirmar-compra" ${elegidos.length ? '' : 'disabled'}>${icon('ticket')}Comprar boletos</button>
        ${elegidos.length ? '<button class="text-button full" data-action="limpiar-asientos">Quitar selección</button>' : ''}
      </aside>
    </section>`;
}

function compraDetalle(c) {
  return `<span class="eyebrow">COMPRA #${esc(c.id)}</span><h2>${esc(c.cliente)}</h2>
    <div class="tickets">${(c.boletos || []).map(b => `<div class="ticket">
      <div><strong>${esc(b.tituloPelicula)}</strong><span>${esc(b.nombreSala)} · ${fecha(b.fechaHora)} · ${hora(b.fechaHora)}</span></div>
      <div class="ticket-seat"><span>Fila ${b.fila}</span><b>Asiento ${b.numero}</b></div>
      <div class="ticket-price">${money(b.precioUnitario)}</div>
    </div>`).join('')}</div>
    <div class="totals"><div><span>Subtotal</span><strong>${money(c.subtotal)}</strong></div><div><span>Descuento</span><strong>− ${money(c.descuento)}</strong></div><div class="grand"><span>Total</span><strong>${money(c.total)}</strong></div></div>
    <button class="button ghost full" data-action="close-dialog">Cerrar</button>`;
}
function comprasView() {
  const todas = isAdmin() && state.alcance === 'todas';
  const lista = [...state.compras].sort((a, b) => b.id - a.id);
  const segmented = isAdmin() ? `<div class="segmented"><button data-action="alcance" data-value="todas" class="${state.alcance === 'todas' ? 'active' : ''}">Todas</button><button data-action="alcance" data-value="mias" class="${state.alcance === 'mias' ? 'active' : ''}">Solo mías</button></div>` : '';
  return heading('TUS ENTRADAS', todas ? 'Todas las compras' : 'Mis boletos', 'Consulta cada compra con sus asientos y totales.', segmented)
    + `<form id="buscar-compra" class="lookup"><label>Buscar compra por ID<input name="id" type="number" min="1" step="1" required placeholder="Ej. 3"></label><button class="button ghost" type="submit">${icon('search')}Buscar</button></form>`
    + (lista.length ? `<div class="table-wrap"><table><thead><tr><th>Compra</th>${todas ? '<th>Cliente</th>' : ''}<th>Película</th><th>Boletos</th><th>Descuento</th><th>Total</th><th></th></tr></thead><tbody>${lista.map(c => `<tr>
        <td><b>#${c.id}</b></td>${todas ? `<td>${esc(c.cliente)}</td>` : ''}
        <td>${esc([...new Set((c.boletos || []).map(b => b.tituloPelicula))].join(', '))}</td>
        <td>${(c.boletos || []).length}</td><td>${money(c.descuento)}</td><td class="strong">${money(c.total)}</td>
        <td><button class="text-button" data-action="compra-detalle" data-id="${c.id}">Ver</button></td></tr>`).join('')}</tbody></table></div>`
      : empty('Aún no hay compras.', 'Elige una función y compra tus primeros boletos.'));
}

function render() {
  if (!state.auth) return authView();
  if (state.loading) return shell('<div class="loading"><span></span><p class="muted">Cargando la cartelera…</p></div>');
  if (state.error) return shell(`${heading('ALGO SALIÓ MAL', 'No pudimos cargar los datos.', esc(state.error))}<button class="button primary" data-action="reload">${icon('refresh')}Reintentar</button>`);
  const views = { cartelera: carteleraView, funciones: funcionesView, salas: salasView, compras: comprasView, butacas: butacasView };
  shell((views[state.route] || carteleraView)());
}

async function loadData() {
  const current = ++generation;
  state.loading = true; state.error = ''; render();
  try {
    const [generos, peliculas, salas, funciones, compras] = await Promise.all([
      api.generos.list(), api.peliculas.list(), api.salas.list(), api.funciones.list(),
      isAdmin() && state.alcance === 'todas' ? api.compras.list() : api.compras.mias(),
    ]);
    if (current !== generation || !state.auth) return;
    Object.assign(state, { generos, peliculas, salas, funciones, compras, loading: false, genero: '', filtradas: null });
    render();
  } catch (error) {
    if (current !== generation || !state.auth) return;
    state.loading = false; state.error = error.message; render();
  }
}

session.onChange(reason => {
  ++generation;
  Object.assign(state, { auth: null, generos: [], peliculas: [], salas: [], funciones: [], compras: [], loading: false, error: '' });
  state.seleccion = { funcion: null, sala: null, asientos: new Set() };
  closeDialog(); render();
  if (reason === 'expired') notify('Tu sesión terminó. Inicia sesión otra vez.', 'error');
});

async function peliculaDetalle(id) {
  const [p, funciones] = await Promise.all([api.peliculas.get(id), api.funciones.byPelicula(id)]);
  const lista = [...funciones].sort((a, b) => new Date(a.fechaHora) - new Date(b.fechaHora));
  openDialog(`<div class="detail-head">${poster(p, 'medium')}<div><span class="eyebrow">${esc(p.nombreGenero)}</span><h2>${esc(p.titulo)}</h2><p class="muted">${duracion(p.duracionMinutos)} · Clasificación ${esc(p.clasificacion)}</p></div></div>
    <h3 class="sub">Funciones disponibles</h3>
    <div class="mini-functions">${lista.map(f => `<button class="mini-function" data-action="elegir-asientos" data-id="${f.id}"><strong>${hora(f.fechaHora)}</strong><span>${fecha(f.fechaHora)}</span><small>${esc(f.nombreSala)} · ${money(f.precio)}</small></button>`).join('') || '<p class="muted">Esta película todavía no tiene funciones.</p>'}</div>`);
}
async function elegirAsientos(id) {
  const funcion = await api.funciones.get(id);
  const sala = await api.salas.get(funcion.salaId);
  state.seleccion = { funcion, sala, asientos: new Set() };
  closeDialog(); go('butacas');
}

function generoForm() {
  openDialog(`<span class="eyebrow">ADMINISTRACIÓN</span><h2>Nuevo género</h2><form id="genero-form"><div data-form-error></div><label>Nombre<input name="nombre" maxlength="100" required placeholder="Ej. Ciencia ficción"></label><button class="button primary full" type="submit">Crear género</button></form>`);
}
function peliculaForm() {
  if (!state.generos.length) return notify('Crea primero un género.', 'error');
  openDialog(`<span class="eyebrow">ADMINISTRACIÓN</span><h2>Nueva película</h2><form id="pelicula-form"><div data-form-error></div>
    <label>Título<input name="titulo" maxlength="150" required placeholder="Título de la película"></label>
    <div class="form-row"><label>Duración (minutos)<input name="duracionMinutos" type="number" min="1" max="600" required placeholder="120"></label>
    <label>Clasificación<select name="clasificacion" required>${CLASIFICACIONES.map(c => `<option>${c}</option>`).join('')}</select></label></div>
    <label>Género<select name="generoId" required><option value="">Selecciona un género</option>${state.generos.map(g => `<option value="${g.id}">${esc(g.nombre)}</option>`).join('')}</select></label>
    <button class="button primary full" type="submit">Crear película</button></form>`);
}
function salaForm() {
  openDialog(`<span class="eyebrow">ADMINISTRACIÓN</span><h2>Nueva sala</h2><form id="sala-form"><div data-form-error></div>
    <label>Nombre<input name="nombre" maxlength="50" required placeholder="Ej. Sala 1"></label>
    <div class="form-row"><label>Filas<input name="filas" type="number" min="1" max="50" required placeholder="8"></label>
    <label>Asientos por fila<input name="asientosPorFila" type="number" min="1" max="50" required placeholder="10"></label></div>
    <label>Tipo<select name="tipo" required>${Object.entries(TIPOS).map(([v, l]) => `<option value="${v}">${l}</option>`).join('')}</select></label>
    <button class="button primary full" type="submit">Crear sala</button></form>`);
}
function funcionForm() {
  if (!state.peliculas.length || !state.salas.length) return notify('Necesitas al menos una película y una sala.', 'error');
  openDialog(`<span class="eyebrow">ADMINISTRACIÓN</span><h2>Nueva función</h2><form id="funcion-form"><div data-form-error></div>
    <label>Película<select name="peliculaId" required><option value="">Selecciona una película</option>${state.peliculas.map(p => `<option value="${p.id}">${esc(p.titulo)}</option>`).join('')}</select></label>
    <label>Sala<select name="salaId" required><option value="">Selecciona una sala</option>${state.salas.map(s => `<option value="${s.id}">${esc(s.nombre)} (${TIPOS[s.tipo] || esc(s.tipo)})</option>`).join('')}</select></label>
    <div class="form-row"><label>Fecha y hora<input name="fechaHora" type="datetime-local" required></label>
    <label>Precio (${CONFIG.currency})<input name="precio" type="number" min="1" step="1" required placeholder="15000"></label></div>
    <button class="button primary full" type="submit">Crear función</button></form>`);
}

document.addEventListener('click', async event => {
  const button = event.target.closest('[data-action]');
  if (!button || button.disabled) return;
  const { action, id } = button.dataset;
  try {
    if (action === 'auth-mode') { state.authMode = button.dataset.value; authView(); }
    else if (action === 'logout') { session.end(); notify('Sesión cerrada.'); }
    else if (action === 'close-dialog') closeDialog();
    else if (action === 'reload') await loadData();
    else if (action === 'nuevo-genero') generoForm();
    else if (action === 'nueva-pelicula') peliculaForm();
    else if (action === 'nueva-sala') salaForm();
    else if (action === 'nueva-funcion') funcionForm();
    else if (action === 'pelicula-detalle') { button.disabled = true; await peliculaDetalle(id); }
    else if (action === 'elegir-asientos') { button.disabled = true; await elegirAsientos(id); }
    else if (action === 'volver-funciones') go('funciones');
    else if (action === 'filtrar-genero') {
      button.disabled = true;
      state.filtradas = id ? await api.peliculas.byGenero(id) : null;
      state.genero = String(id || '');
      render();
    }
    else if (action === 'toggle-asiento') {
      const set = state.seleccion.asientos;
      if (set.has(button.dataset.key)) set.delete(button.dataset.key);
      else if (set.size >= 20) throw new Error('Puedes comprar hasta 20 boletos por compra.');
      else set.add(button.dataset.key);
      render();
    }
    else if (action === 'limpiar-asientos') { state.seleccion.asientos.clear(); render(); }
    else if (action === 'confirmar-compra') {
      const n = state.seleccion.asientos.size;
      openDialog(`<span class="eyebrow">CONFIRMA TU COMPRA</span><h2>¿Compramos ${n} ${n === 1 ? 'boleto' : 'boletos'}?</h2><p class="muted">${esc(state.seleccion.funcion.tituloPelicula)} · ${fecha(state.seleccion.funcion.fechaHora)} · ${hora(state.seleccion.funcion.fechaHora)}</p><form id="compra-form"><div data-form-error></div><button class="button primary full" type="submit">${icon('ticket')}Confirmar compra</button></form><button class="button ghost full" data-action="close-dialog">Seguir eligiendo</button>`);
    }
    else if (action === 'alcance') { state.alcance = button.dataset.value; await loadData(); }
    else if (action === 'compra-detalle') { button.disabled = true; openDialog(compraDetalle(await api.compras.get(id))); }
  } catch (error) { notify(error.message, 'error'); }
  finally { if (button.isConnected) button.disabled = action === 'confirmar-compra' ? !state.seleccion.asientos.size : false; }
});

document.addEventListener('input', event => {
  if (event.target.id === 'buscar') {
    state.busqueda = event.target.value;
    const lista = peliculasVisibles();
    document.querySelector('#movie-grid').innerHTML = lista.length ? lista.map(peliculaCard).join('') : empty('Sin coincidencias.', 'Prueba con otra búsqueda.');
  }
});

document.addEventListener('submit', async event => {
  const form = event.target;
  const forms = ['auth-form', 'genero-form', 'pelicula-form', 'sala-form', 'funcion-form', 'compra-form', 'buscar-compra'];
  if (!forms.includes(form.id)) return;
  event.preventDefault();
  if (!form.reportValidity()) return;
  const submit = form.querySelector('[type="submit"]');
  if (submit?.disabled) return;
  const errorTarget = form.querySelector('[data-form-error]');
  if (errorTarget) { errorTarget.textContent = ''; errorTarget.className = ''; }
  const original = submit?.innerHTML;
  if (submit) { submit.disabled = true; submit.textContent = 'Procesando…'; }
  const data = Object.fromEntries(new FormData(form));
  try {
    if (form.id === 'auth-form') {
      if (state.authMode === 'register') {
        await api.auth.register({ nombre: data.nombre.trim(), email: data.email.trim(), password: data.password });
        state.authMode = 'login'; authView();
        document.querySelector('[name="email"]').value = data.email.trim();
        notify('Cuenta creada. Ahora inicia sesión.');
      } else {
        const response = await api.auth.login({ email: data.email.trim(), password: data.password });
        session.start(response, data.email.trim());
        state.auth = session.get();
        state.alcance = isAdmin() ? 'todas' : 'mias';
        location.hash = 'cartelera'; state.route = 'cartelera';
        await loadData();
      }
    } else if (form.id === 'genero-form') {
      await api.generos.create({ nombre: data.nombre.trim() });
      closeDialog(); await loadData(); notify('Género creado.');
    } else if (form.id === 'pelicula-form') {
      await api.peliculas.create({ titulo: data.titulo.trim(), duracionMinutos: Number(data.duracionMinutos), clasificacion: data.clasificacion, generoId: Number(data.generoId) });
      closeDialog(); await loadData(); notify('Película creada.');
    } else if (form.id === 'sala-form') {
      await api.salas.create({ nombre: data.nombre.trim(), filas: Number(data.filas), asientosPorFila: Number(data.asientosPorFila), tipo: data.tipo });
      closeDialog(); await loadData(); notify('Sala creada.');
    } else if (form.id === 'funcion-form') {
      await api.funciones.create({ peliculaId: Number(data.peliculaId), salaId: Number(data.salaId), fechaHora: data.fechaHora.length === 16 ? `${data.fechaHora}:00` : data.fechaHora, precio: Number(data.precio) });
      closeDialog(); await loadData(); notify('Función creada.');
    } else if (form.id === 'compra-form') {
      const funcionId = state.seleccion.funcion.id;
      const boletos = [...state.seleccion.asientos].map(key => { const [fila, numero] = key.split('-').map(Number); return { funcionId, fila, numero }; });
      const compra = await api.compras.create(boletos);
      state.seleccion.asientos.clear();
      closeDialog();
      const compras = isAdmin() && state.alcance === 'todas' ? await api.compras.list() : await api.compras.mias();
      state.compras = compras; render();
      openDialog(compraDetalle(compra));
      notify('¡Compra realizada! Disfruta la función.');
    } else if (form.id === 'buscar-compra') {
      openDialog(compraDetalle(await api.compras.get(data.id)));
      form.reset();
    }
  } catch (error) {
    if (errorTarget?.isConnected) { errorTarget.className = 'error-box'; errorTarget.textContent = error.message; }
    else notify(error.message, 'error');
  } finally {
    if (submit?.isConnected) { submit.disabled = false; submit.innerHTML = original; }
  }
});

window.addEventListener('hashchange', () => {
  const route = location.hash.slice(1);
  state.route = ROUTES.includes(route) ? route : 'cartelera';
  if (state.route === 'butacas' && !state.seleccion.funcion) state.route = 'funciones';
  render();
  window.scrollTo(0, 0);
});

const inicial = location.hash.slice(1);
state.route = ROUTES.includes(inicial) && inicial !== 'butacas' ? inicial : 'cartelera';
render();
