import { CONFIG } from './config.js';
import { session } from './session.js';

export class ApiError extends Error {
  constructor(message, status = 0) { super(message); this.name = 'ApiError'; this.status = status; }
}

export async function request(path, { method = 'GET', body, authenticated = true } = {}) {
  const auth = session.get();
  const headers = { Accept: 'application/json, application/problem+json' };
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (authenticated && auth?.token) headers.Authorization = `Bearer ${auth.token}`;
  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), CONFIG.timeoutMs);
  try {
    const response = await fetch(`${CONFIG.apiBaseUrl.replace(/\/$/, '')}${path}`, {
      method, headers, signal: controller.signal,
      credentials: 'omit',
      cache: 'no-store',
      ...(body !== undefined ? { body: JSON.stringify(body) } : {}),
    });
    const raw = await response.text();
    let payload;
    try { payload = raw ? JSON.parse(raw) : null; } catch { payload = null; }
    if (!response.ok) {
      if (response.status === 401 && authenticated) session.end('expired');
      const fallback = {
        400: 'Revisa los datos enviados.',
        401: authenticated ? 'Tu sesión venció. Inicia sesión nuevamente.' : 'Correo o contraseña incorrectos.',
        403: 'Tu cuenta no tiene permiso para esta operación.',
        404: 'No encontramos lo que buscabas.',
        500: 'El servidor no pudo completar la operación. Inténtalo más tarde.',
      };
      throw new ApiError(response.status >= 500 ? fallback[500] : (payload?.detail || fallback[response.status] || 'No fue posible completar la operación.'), response.status);
    }
    return payload;
  } catch (error) {
    if (error instanceof ApiError) throw error;
    if (error.name === 'AbortError') throw new ApiError('La API tardó demasiado en responder. Vuelve a intentarlo.');
    throw new ApiError('No se pudo conectar con la API. Comprueba que esté encendida y que CORS permita este origen.');
  } finally { clearTimeout(timeout); }
}

function id(value) {
  const text = String(value);
  if (!/^[1-9]\d*$/.test(text)) throw new ApiError('El identificador debe ser un entero positivo.', 400);
  return encodeURIComponent(text);
}

export const api = {
  auth: {
    register: data => request('/api/auth/registro', { method: 'POST', body: data, authenticated: false }),
    login: data => request('/api/auth/login', { method: 'POST', body: data, authenticated: false }),
  },
  generos: {
    list: () => request('/api/generos'),
    get: value => request(`/api/generos/${id(value)}`),
    create: data => request('/api/generos', { method: 'POST', body: data }),
  },
  peliculas: {
    list: () => request('/api/peliculas'),
    get: value => request(`/api/peliculas/${id(value)}`),
    byGenero: value => request(`/api/peliculas/genero/${id(value)}`),
    create: data => request('/api/peliculas', { method: 'POST', body: data }),
  },
  salas: {
    list: () => request('/api/salas'),
    get: value => request(`/api/salas/${id(value)}`),
    create: data => request('/api/salas', { method: 'POST', body: data }),
  },
  funciones: {
    list: () => request('/api/funciones'),
    get: value => request(`/api/funciones/${id(value)}`),
    byPelicula: value => request(`/api/funciones/pelicula/${id(value)}`),
    create: data => request('/api/funciones', { method: 'POST', body: data }),
  },
  compras: {
    list: () => request('/api/compras'),
    mias: () => request('/api/compras/mias'),
    get: value => request(`/api/compras/${id(value)}`),
    create: boletos => request('/api/compras', { method: 'POST', body: { boletos } }),
  },
};
