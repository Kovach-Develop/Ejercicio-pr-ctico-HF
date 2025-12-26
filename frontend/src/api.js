// api.js
const BASE = ""; // deja "" si usas proxy (dev) o nginx (docker) y llamas a /api

async function readBodySafely(res) {
  try {
    return await res.text();
  } catch {
    return "";
  }
}

async function parseError(res) {
  const text = await readBodySafely(res);

  // intenta JSON primero
  try {
    const j = JSON.parse(text);
    // tus errores Spring suelen venir con "message"
    return j?.message || j?.error || j?.detail || text || `HTTP ${res.status}`;
  } catch {
    return text || `HTTP ${res.status}`;
  }
}

function isJsonResponse(res) {
  const ct = res.headers.get("content-type") || "";
  return ct.includes("application/json");
}

export async function apiGet(path) {
  const res = await fetch(BASE + path, {
    method: "GET",
    headers: { Accept: "application/json" },
  });

  if (!res.ok) throw new Error(await parseError(res));

  if (res.status === 204) return null;
  if (isJsonResponse(res)) return res.json();
  return res.text();
}

export async function apiSend(path, method, body) {
  const init = {
    method,
    headers: {
      Accept: "application/json",
    },
  };

  // Solo agrega JSON headers/body si hay body
  if (body !== undefined) {
    init.headers["Content-Type"] = "application/json";
    init.body = JSON.stringify(body);
  }

  const res = await fetch(BASE + path, init);

  if (!res.ok) throw new Error(await parseError(res));

  if (res.status === 204) return null;
  if (isJsonResponse(res)) return res.json();
  return res.text();
}

/**
 * Helpers opcionales (útiles para el front)
 * - Evita NaN/null al enviar números
 */
export function toNumberSafe(v) {
  if (v === null || v === undefined) return null;
  const s = String(v).trim().replace(",", "."); // soporta coma decimal
  if (s === "") return null;
  const n = Number(s);
  return Number.isFinite(n) ? n : null;
}
