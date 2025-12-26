import React, { useEffect, useMemo, useState } from "react";
import { apiGet, apiSend } from "./api.js";

/**
 * App.jsx (moderno tipo dashboard)
 * - Layout: Topbar glass + Sidebar
 * - Cards, tables, badges, estados loading
 * - Fix: usa p.category (no categorys)
 * - Create/Update: números safe (evita NaN/null)
 */

export default function App() {
  const [tab, setTab] = useState("products");

  return (
    <div style={ui.page}>
      <TopBar tab={tab} setTab={setTab} />

      <div style={ui.shell}>
        <SideBar tab={tab} setTab={setTab} />

        <main style={ui.content}>
          <div style={ui.contentInner}>
            {tab === "products" && <Products />}
            {tab === "categories" && <Categories />}
            {tab === "audit" && <Audit />}
          </div>

          <footer style={ui.footer}>
            <span style={{ opacity: 0.75 }}>
              Tip: si estás en Docker/proxy, el front debe llamar a <code>/api</code> (same origin).
            </span>
          </footer>
        </main>
      </div>
    </div>
  );
}

function TopBar({ tab, setTab }) {
  return (
    <header style={ui.topbar}>
      <div style={ui.topbarInner}>
        <div style={{ display: "flex", alignItems: "center", gap: 12 }}>
          <div style={ui.logo}>
            <span style={{ fontSize: 16 }}>🛍️</span>
          </div>
          <div>
            <div style={{ fontWeight: 800, letterSpacing: 0.2 }}>Store Dashboard</div>
            <div style={{ fontSize: 12, opacity: 0.75 }}>Productos • Categorías • Auditoría</div>
          </div>
        </div>

        {/* Tabs compactos arriba (mobile friendly) */}
        <div style={ui.topTabs}>
          <TopTab active={tab === "products"} onClick={() => setTab("products")}>
            Productos
          </TopTab>
          <TopTab active={tab === "categories"} onClick={() => setTab("categories")}>
            Categorías
          </TopTab>
          <TopTab active={tab === "audit"} onClick={() => setTab("audit")}>
            Auditoría
          </TopTab>
        </div>
      </div>
    </header>
  );
}

function TopTab({ active, children, ...props }) {
  return (
    <button
      {...props}
      style={{
        ...ui.topTab,
        background: active ? "rgba(255,255,255,0.12)" : "transparent",
        borderColor: active ? "rgba(255,255,255,0.20)" : "transparent",
      }}
    >
      {children}
    </button>
  );
}

function SideBar({ tab, setTab }) {
  return (
    <aside style={ui.sidebar}>
      <div style={ui.sidebarCard}>
        <div style={ui.sidebarTitle}>Navegación</div>

        <NavItem active={tab === "products"} onClick={() => setTab("products")} icon="📦">
          Productos
        </NavItem>
        <NavItem active={tab === "categories"} onClick={() => setTab("categories")} icon="🏷️">
          Categorías
        </NavItem>
        <NavItem active={tab === "audit"} onClick={() => setTab("audit")} icon="🧾">
          Auditoría
        </NavItem>

        <div style={ui.sidebarDivider} />

        <div style={{ fontSize: 12, opacity: 0.7, lineHeight: 1.35 }}>
          UI moderna sin librerías.
          <br />
          Si algo falla, revisa <code>api.js</code> (JSON + headers).
        </div>
      </div>
    </aside>
  );
}

function NavItem({ active, icon, children, ...props }) {
  return (
    <button
      {...props}
      style={{
        ...ui.navItem,
        ...(active ? ui.navItemActive : null),
      }}
    >
      <span style={{ width: 20, textAlign: "center" }}>{icon}</span>
      <span style={{ fontWeight: 650 }}>{children}</span>
      {active && <span style={ui.pill}>Activo</span>}
    </button>
  );
}

function Categories() {
  const [items, setItems] = useState([]);
  const [name, setName] = useState("");
  const [err, setErr] = useState("");
  const [loading, setLoading] = useState(false);

  async function load() {
    setErr("");
    setLoading(true);
    try {
      const data = await apiGet("/api/categories");
      setItems(Array.isArray(data) ? data : []);
    } catch (e) {
      setErr(String(e.message || e));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function create() {
    setErr("");
    const n = name.trim();
    if (!n) return;

    setLoading(true);
    try {
      await apiSend("/api/categories", "POST", { name: n });
      setName("");
      await load();
    } catch (e) {
      setErr(String(e.message || e));
    } finally {
      setLoading(false);
    }
  }

  async function remove(id) {
    setErr("");
    setLoading(true);
    try {
      await apiSend(`/api/categories/${id}`, "DELETE");
      await load();
    } catch (e) {
      setErr(String(e.message || e));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div style={ui.stack}>
      <div style={ui.pageTitleRow}>
        <div>
          <div style={ui.h1}>Categorías</div>
          <div style={ui.sub}>Crea, lista y elimina categorías.</div>
        </div>
        <button onClick={load} style={ui.btnGhost} disabled={loading}>
          {loading ? "Cargando…" : "Refrescar"}
        </button>
      </div>

      <div style={ui.grid2}>
        <div style={ui.card}>
          <div style={ui.cardHeader}>
            <div style={ui.cardTitle}>Crear categoría</div>
            <span style={ui.badge}>POST /api/categories</span>
          </div>

          {err && <ErrorBox text={err} />}

          <div style={ui.formRow}>
            <input
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="Nombre (ej: Electrónica)"
              style={ui.input}
            />
            <button onClick={create} style={ui.btnPrimary} disabled={!name.trim() || loading}>
              Crear
            </button>
          </div>
        </div>

        <div style={ui.card}>
          <div style={ui.cardHeader}>
            <div style={ui.cardTitle}>Listado</div>
            <span style={ui.badge}>{items.length} total</span>
          </div>

          <Table
            columns={["ID", "Nombre", "Acción"]}
            rows={items.map((c) => [
              c.id,
              c.name,
              <button key="del" onClick={() => remove(c.id)} style={ui.btnDanger} disabled={loading}>
                Eliminar
              </button>,
            ])}
            emptyText="Sin categorías"
          />

          <div style={ui.note}>
            El backend debe impedir eliminar una categoría si tiene productos.
          </div>
        </div>
      </div>
    </div>
  );
}

function Products() {
  const [items, setItems] = useState([]);
  const [categories, setCategories] = useState([]);

  const [q, setQ] = useState("");
  const [categoryId, setCategoryId] = useState("");
  const [min, setMin] = useState("");
  const [max, setMax] = useState("");

  const [sortField, setSortField] = useState("id");
  const [sortDir, setSortDir] = useState("asc");

  const [form, setForm] = useState({ title: "", description: "", price: "", stock: "", categoryId: "" });
  const [selected, setSelected] = useState(null);

  const [err, setErr] = useState("");
  const [loading, setLoading] = useState(false);

  function toNumberSafe(v) {
    if (v === null || v === undefined) return null;
    const s = String(v).trim().replace(",", ".");
    if (s === "") return null;
    const n = Number(s);
    return Number.isFinite(n) ? n : null;
  }

  async function loadCategories() {
    try {
      const data = await apiGet("/api/categories");
      setCategories(Array.isArray(data) ? data : []);
    } catch {}
  }

  async function loadProducts() {
    setErr("");
    setLoading(true);
    try {
      let data = null;

      if (q.trim()) {
        data = await apiGet(`/api/products/search?q=${encodeURIComponent(q.trim())}`);
      } else if (categoryId) {
        // si tu endpoint real es distinto, ajusta aquí
        data = await apiGet(`/api/products/categorys/${categoryId}`);
      } else if (min !== "" || max !== "") {
        const qs = new URLSearchParams();
        if (min !== "") qs.set("min", min);
        if (max !== "") qs.set("max", max);
        data = await apiGet(`/api/products/price-range?${qs.toString()}`);
      } else {
        data = await apiGet(`/api/products?sort=${encodeURIComponent(sortField)}&dir=${encodeURIComponent(sortDir)}`);
      }

      const list = Array.isArray(data) ? data : data?.content ?? [];
      setItems(list);
    } catch (e) {
      setErr(String(e.message || e));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadCategories();
    loadProducts();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  async function create() {
    setErr("");
    const payload = {
      title: form.title?.trim(),
      description: form.description?.trim() || null,
      price: toNumberSafe(form.price),
      stock: toNumberSafe(form.stock),
      categoryId: toNumberSafe(form.categoryId || categoryId),
    };

    if (!payload.title || payload.price === null || payload.stock === null || payload.categoryId === null) {
      setErr("Completa título, precio, stock y categoría.");
      return;
    }

    setLoading(true);
    try {
      await apiSend("/api/products", "POST", payload);
      setForm({ title: "", description: "", price: "", stock: "", categoryId: "" });
      await loadProducts();
    } catch (e) {
      setErr(String(e.message || e));
    } finally {
      setLoading(false);
    }
  }

  async function update() {
    if (!selected?.id) return;
    setErr("");

    const payload = {
      title: (selected.title ?? "").trim(),
      description: selected.description ?? "",
      price: toNumberSafe(selected.price),
      stock: toNumberSafe(selected.stock),
      categoryId: toNumberSafe(selected.category?.id ?? selected.categoryId),
    };

    // Si tu backend update exige @NotNull, esto debe venir completo.
    if (!payload.title || payload.price === null || payload.stock === null || payload.categoryId === null) {
      setErr("Para PUT: título/precio/stock/categoría no pueden ser vacíos.");
      return;
    }

    setLoading(true);
    try {
      await apiSend(`/api/products/${selected.id}`, "PUT", payload);
      setSelected(null);
      await loadProducts();
    } catch (e) {
      setErr(String(e.message || e));
    } finally {
      setLoading(false);
    }
  }

  async function softDelete(id) {
    setErr("");
    setLoading(true);
    try {
      await apiSend(`/api/products/${id}`, "DELETE");
      await loadProducts();
    } catch (e) {
      setErr(String(e.message || e));
    } finally {
      setLoading(false);
    }
  }

  async function patchStock(id, newStock) {
    setErr("");
    setLoading(true);
    try {
      await apiSend(`/api/products/${id}/stock`, "PATCH", { stock: Number(newStock) });
      await loadProducts();
    } catch (e) {
      setErr(String(e.message || e));
    } finally {
      setLoading(false);
    }
  }

  const categoryOptions = useMemo(() => [{ id: "", name: "Todas" }, ...categories], [categories]);

  return (
    <div style={ui.stack}>
      <div style={ui.pageTitleRow}>
        <div>
          <div style={ui.h1}>Productos</div>
          <div style={ui.sub}>Gestión de catálogo: crear, editar, stock y filtros.</div>
        </div>
        <div style={{ display: "flex", gap: 10, alignItems: "center" }}>
          {loading && <span style={ui.badge}>Cargando…</span>}
          <button onClick={loadProducts} style={ui.btnGhost} disabled={loading}>
            Refrescar
          </button>
        </div>
      </div>

      <div style={ui.grid2}>
        <div style={ui.card}>
          <div style={ui.cardHeader}>
            <div style={ui.cardTitle}>Listado y filtros</div>
            <span style={ui.badge}>{items.length} items</span>
          </div>

          <div style={ui.filters}>
            <input value={q} onChange={(e) => setQ(e.target.value)} placeholder="Buscar por título…" style={ui.input} />
            <select value={categoryId} onChange={(e) => setCategoryId(e.target.value)} style={ui.input}>
              {categoryOptions.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>

            <input value={min} onChange={(e) => setMin(e.target.value)} placeholder="Min $" style={ui.inputSmall} />
            <input value={max} onChange={(e) => setMax(e.target.value)} placeholder="Max $" style={ui.inputSmall} />

            <select value={sortField} onChange={(e) => setSortField(e.target.value)} style={ui.input}>
              <option value="id">Ordenar: ID</option>
              <option value="price">Ordenar: Precio</option>
              <option value="stock">Ordenar: Stock</option>
            </select>
            <select value={sortDir} onChange={(e) => setSortDir(e.target.value)} style={ui.input}>
              <option value="asc">Asc</option>
              <option value="desc">Desc</option>
            </select>

            <button onClick={loadProducts} style={ui.btnPrimary} disabled={loading}>
              Aplicar
            </button>
            <button
              onClick={() => {
                setQ("");
                setCategoryId("");
                setMin("");
                setMax("");
              }}
              style={ui.btnGhost}
              disabled={loading}
            >
              Limpiar
            </button>
          </div>

          {err && <ErrorBox text={err} />}

          <Table
            columns={["ID", "Título", "Precio", "Stock", "Categoría", "Acción"]}
            rows={items.map((p) => [
              p.id,
              <button key="edit" onClick={() => setSelected(p)} style={ui.linkBtn}>
                {p.title}
              </button>,
              <span style={{ fontVariantNumeric: "tabular-nums" }}>{p.price}</span>,
              <div key="stock" style={{ display: "flex", gap: 8, alignItems: "center" }}>
                <span style={{ fontVariantNumeric: "tabular-nums" }}>{p.stock}</span>
                <button onClick={() => patchStock(p.id, (Number(p.stock) || 0) + 1)} style={ui.btnMini} disabled={loading}>
                  +1
                </button>
                <button
                  onClick={() => patchStock(p.id, Math.max(0, (Number(p.stock) || 0) - 1))}
                  style={ui.btnMini}
                  disabled={loading}
                >
                  -1
                </button>
              </div>,
              <span key="cat" style={ui.pillSoft}>
                {p.category?.name ?? "-"}
              </span>,
              <button key="del" onClick={() => softDelete(p.id)} style={ui.btnDanger} disabled={loading}>
                Eliminar
              </button>,
            ])}
            emptyText="Sin productos"
          />

          <div style={ui.note}>
            Tip: si tu backend devuelve paginación, se soporta <code>{"{content: [...]}"}</code>.
          </div>
        </div>

        <div style={ui.card}>
          <div style={ui.cardHeader}>
            <div style={ui.cardTitle}>Crear producto</div>
            <span style={ui.badge}>POST /api/products</span>
          </div>

          {err && <div style={{ marginBottom: 10 }} />}

          <div style={{ display: "grid", gap: 10 }}>
            <input
              value={form.title}
              onChange={(e) => setForm({ ...form, title: e.target.value })}
              placeholder="Título"
              style={ui.input}
            />
            <input
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
              placeholder="Descripción (opcional)"
              style={ui.input}
            />

            <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 10 }}>
              <input
                value={form.price}
                onChange={(e) => setForm({ ...form, price: e.target.value })}
                placeholder="Precio (ej: 19990)"
                style={ui.input}
                inputMode="decimal"
              />
              <input
                value={form.stock}
                onChange={(e) => setForm({ ...form, stock: e.target.value })}
                placeholder="Stock (ej: 10)"
                style={ui.input}
                inputMode="numeric"
              />
            </div>

            <select
              value={form.categoryId}
              onChange={(e) => setForm({ ...form, categoryId: e.target.value })}
              style={ui.input}
            >
              <option value="">Selecciona categoría</option>
              {categories.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>

            <button
              onClick={create}
              style={ui.btnPrimary}
              disabled={
                loading ||
                !form.title.trim() ||
                String(form.price).trim() === "" ||
                String(form.stock).trim() === "" ||
                !form.categoryId
              }
            >
              Guardar
            </button>
          </div>

          {selected && (
            <>
              <div style={ui.hr} />

              <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", gap: 12 }}>
                <div>
                  <div style={{ fontWeight: 800 }}>Editar producto #{selected.id}</div>
                  <div style={ui.subSmall}>Esto hace PUT completo (según tu backend actual).</div>
                </div>
                <button onClick={() => setSelected(null)} style={ui.btnGhost} disabled={loading}>
                  Cerrar
                </button>
              </div>

              <div style={{ display: "grid", gap: 10, marginTop: 12 }}>
                <input
                  value={selected.title ?? ""}
                  onChange={(e) => setSelected({ ...selected, title: e.target.value })}
                  style={ui.input}
                />
                <input
                  value={selected.description ?? ""}
                  onChange={(e) => setSelected({ ...selected, description: e.target.value })}
                  style={ui.input}
                />
                <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 10 }}>
                  <input
                    value={selected.price ?? ""}
                    onChange={(e) => setSelected({ ...selected, price: e.target.value })}
                    style={ui.input}
                  />
                  <input
                    value={selected.stock ?? ""}
                    onChange={(e) => setSelected({ ...selected, stock: e.target.value })}
                    style={ui.input}
                  />
                </div>

                <button onClick={update} style={ui.btnPrimary} disabled={loading}>
                  Actualizar
                </button>
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  );
}

function Audit() {
  const [items, setItems] = useState([]);
  const [action, setAction] = useState("");
  const [productId, setProductId] = useState("");
  const [err, setErr] = useState("");
  const [loading, setLoading] = useState(false);

  async function load() {
    setErr("");
    setLoading(true);
    try {
      let data;
      if (productId) data = await apiGet(`/api/audit/products/${productId}`);
      else if (action) data = await apiGet(`/api/audit/actions/${encodeURIComponent(action)}`);
      else data = await apiGet("/api/audit/products");

      setItems(Array.isArray(data) ? data : []);
    } catch (e) {
      setErr(String(e.message || e));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  return (
    <div style={ui.stack}>
      <div style={ui.pageTitleRow}>
        <div>
          <div style={ui.h1}>Auditoría</div>
          <div style={ui.sub}>Consulta logs de acciones (CREATE/UPDATE/DELETE).</div>
        </div>
        <button onClick={load} style={ui.btnGhost} disabled={loading}>
          {loading ? "Cargando…" : "Refrescar"}
        </button>
      </div>

      <div style={ui.card}>
        <div style={ui.cardHeader}>
          <div style={ui.cardTitle}>Búsqueda</div>
          <span style={ui.badge}>GET /api/audit/*</span>
        </div>

        <div style={ui.filters}>
          <input value={productId} onChange={(e) => setProductId(e.target.value)} placeholder="Product ID" style={ui.input} />
          <input value={action} onChange={(e) => setAction(e.target.value)} placeholder="Acción (CREATE/UPDATE/DELETE)" style={ui.input} />
          <button onClick={load} style={ui.btnPrimary} disabled={loading}>
            Buscar
          </button>
          <button
            onClick={() => {
              setProductId("");
              setAction("");
            }}
            style={ui.btnGhost}
            disabled={loading}
          >
            Limpiar
          </button>
        </div>

        {err && <ErrorBox text={err} />}

        <Table
          columns={["Fecha", "Entidad", "ID", "Acción", "Detalle"]}
          rows={items.map((a) => [
            a.timestamp ?? "-",
            a.entity ?? "-",
            a.entityId ?? "-",
            <span key="act" style={ui.pillSoft}>{a.action ?? "-"}</span>,
            <code key="det" style={ui.code}>{truncate(a.details ?? "", 120)}</code>,
          ])}
          emptyText="Sin auditoría"
        />

        <div style={ui.note}>Si el backend no tiene endpoints de auditoría, aquí verás errores (normal).</div>
      </div>
    </div>
  );
}

/* ---------- UI building blocks ---------- */

function Table({ columns, rows, emptyText }) {
  return (
    <div style={ui.tableWrap}>
      <table style={ui.table}>
        <thead>
          <tr>
            {columns.map((c) => (
              <th key={c} style={ui.th}>
                {c}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((r, idx) => (
            <tr key={idx} style={ui.tr}>
              {r.map((cell, i) => (
                <td key={i} style={ui.td}>
                  {cell}
                </td>
              ))}
            </tr>
          ))}

          {rows.length === 0 && (
            <tr>
              <td style={ui.td} colSpan={columns.length}>
                <em style={{ opacity: 0.75 }}>{emptyText}</em>
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
}

function ErrorBox({ text }) {
  return (
    <div style={ui.error}>
      <div style={{ fontWeight: 800 }}>Error</div>
      <div style={{ opacity: 0.95, marginTop: 4 }}>{text}</div>
    </div>
  );
}

function truncate(s, n) {
  if (!s) return "";
  return s.length > n ? s.slice(0, n - 1) + "…" : s;
}

/* ---------- Styles (modern) ---------- */

const ui = {
  page: {
    minHeight: "100vh",
    fontFamily: "system-ui, -apple-system, Segoe UI, Roboto, Arial",
    color: "#e5e7eb",
    background:
      "radial-gradient(900px 520px at 10% 10%, rgba(56,189,248,0.20), transparent)," +
      "radial-gradient(800px 520px at 90% 15%, rgba(168,85,247,0.22), transparent)," +
      "radial-gradient(900px 600px at 40% 90%, rgba(34,197,94,0.12), transparent)," +
      "linear-gradient(180deg, #070a13 0%, #070a13 100%)",
  },

  topbar: {
    position: "sticky",
    top: 0,
    zIndex: 10,
    backdropFilter: "blur(10px)",
    background: "rgba(7,10,19,0.65)",
    borderBottom: "1px solid rgba(255,255,255,0.08)",
  },
  topbarInner: {
    maxWidth: 1220,
    margin: "0 auto",
    padding: "14px 16px",
    display: "flex",
    alignItems: "center",
    justifyContent: "space-between",
    gap: 12,
    flexWrap: "wrap",
  },
  logo: {
    width: 42,
    height: 42,
    borderRadius: 14,
    display: "grid",
    placeItems: "center",
    background: "linear-gradient(135deg, rgba(56,189,248,0.25), rgba(168,85,247,0.25))",
    border: "1px solid rgba(255,255,255,0.10)",
    boxShadow: "0 10px 26px rgba(0,0,0,0.35)",
  },
  topTabs: { display: "flex", gap: 8, alignItems: "center", flexWrap: "wrap" },
  topTab: {
    padding: "10px 12px",
    borderRadius: 999,
    border: "1px solid transparent",
    color: "rgba(255,255,255,0.90)",
    cursor: "pointer",
  },

  shell: {
    maxWidth: 1220,
    margin: "0 auto",
    padding: 16,
    display: "grid",
    gridTemplateColumns: "280px 1fr",
    gap: 16,
  },

  sidebar: { position: "sticky", top: 86, alignSelf: "start" },
  sidebarCard: {
    padding: 14,
    borderRadius: 18,
    background: "rgba(255,255,255,0.04)",
    border: "1px solid rgba(255,255,255,0.10)",
    boxShadow: "0 16px 40px rgba(0,0,0,0.35)",
    backdropFilter: "blur(10px)",
  },
  sidebarTitle: { fontSize: 12, letterSpacing: 0.6, textTransform: "uppercase", opacity: 0.8, marginBottom: 10 },
  sidebarDivider: { height: 1, background: "rgba(255,255,255,0.10)", margin: "12px 0" },

  navItem: {
    width: "100%",
    textAlign: "left",
    display: "flex",
    alignItems: "center",
    justifyContent: "space-between",
    gap: 10,
    padding: "10px 10px",
    borderRadius: 14,
    border: "1px solid transparent",
    background: "transparent",
    color: "rgba(255,255,255,0.90)",
    cursor: "pointer",
    marginBottom: 8,
  },
  navItemActive: {
    background: "rgba(255,255,255,0.07)",
    borderColor: "rgba(255,255,255,0.12)",
  },

  content: { minWidth: 0 },
  contentInner: { display: "grid", gap: 14 },
  footer: {
    marginTop: 12,
    padding: "10px 2px",
    fontSize: 12,
    opacity: 0.7,
  },

  stack: { display: "grid", gap: 12 },

  pageTitleRow: {
    display: "flex",
    alignItems: "flex-end",
    justifyContent: "space-between",
    gap: 12,
    flexWrap: "wrap",
  },
  h1: { fontSize: 22, fontWeight: 900, color: "rgba(255,255,255,0.95)" },
  sub: { fontSize: 13, opacity: 0.75, marginTop: 4 },
  subSmall: { fontSize: 12, opacity: 0.7, marginTop: 2 },

  grid2: { display: "grid", gridTemplateColumns: "1.35fr 0.65fr", gap: 14, alignItems: "start" },

  card: {
    borderRadius: 18,
    border: "1px solid rgba(255,255,255,0.10)",
    background: "rgba(255,255,255,0.04)",
    boxShadow: "0 18px 44px rgba(0,0,0,0.38)",
    backdropFilter: "blur(10px)",
    padding: 14,
  },
  cardHeader: { display: "flex", alignItems: "center", justifyContent: "space-between", gap: 10, marginBottom: 10 },
  cardTitle: { fontWeight: 850, color: "rgba(255,255,255,0.92)" },

  filters: { display: "flex", gap: 10, flexWrap: "wrap", marginBottom: 10 },
  formRow: { display: "flex", gap: 10, flexWrap: "wrap" },

  input: {
    padding: "10px 12px",
    borderRadius: 14,
    border: "1px solid rgba(255,255,255,0.12)",
    background: "rgba(7,10,19,0.55)",
    color: "rgba(255,255,255,0.92)",
    outline: "none",
    minWidth: 210,
  },
  inputSmall: {
    padding: "10px 12px",
    borderRadius: 14,
    border: "1px solid rgba(255,255,255,0.12)",
    background: "rgba(7,10,19,0.55)",
    color: "rgba(255,255,255,0.92)",
    outline: "none",
    width: 130,
  },

  btnPrimary: {
    padding: "10px 12px",
    borderRadius: 14,
    border: "1px solid rgba(255,255,255,0.12)",
    background: "linear-gradient(135deg, rgba(56,189,248,0.35), rgba(168,85,247,0.35))",
    color: "white",
    cursor: "pointer",
    boxShadow: "0 12px 24px rgba(0,0,0,0.35)",
  },
  btnGhost: {
    padding: "10px 12px",
    borderRadius: 14,
    border: "1px solid rgba(255,255,255,0.12)",
    background: "rgba(255,255,255,0.04)",
    color: "rgba(255,255,255,0.92)",
    cursor: "pointer",
  },
  btnDanger: {
    padding: "9px 12px",
    borderRadius: 14,
    border: "1px solid rgba(255,255,255,0.12)",
    background: "linear-gradient(135deg, rgba(239,68,68,0.55), rgba(244,63,94,0.45))",
    color: "white",
    cursor: "pointer",
  },
  btnMini: {
    padding: "6px 10px",
    borderRadius: 999,
    border: "1px solid rgba(255,255,255,0.12)",
    background: "rgba(255,255,255,0.06)",
    color: "rgba(255,255,255,0.92)",
    cursor: "pointer",
  },
  linkBtn: {
    border: "none",
    background: "transparent",
    color: "rgba(56,189,248,0.95)",
    cursor: "pointer",
    padding: 0,
    textDecoration: "underline",
    fontWeight: 800,
  },

  tableWrap: {
    borderRadius: 16,
    overflow: "hidden",
    border: "1px solid rgba(255,255,255,0.10)",
    background: "rgba(7,10,19,0.35)",
  },
  table: { width: "100%", borderCollapse: "collapse" },
  th: {
    textAlign: "left",
    padding: "12px 10px",
    fontSize: 12,
    letterSpacing: 0.35,
    textTransform: "uppercase",
    color: "rgba(255,255,255,0.70)",
    borderBottom: "1px solid rgba(255,255,255,0.10)",
    background: "rgba(255,255,255,0.03)",
    whiteSpace: "nowrap",
  },
  tr: {},
  td: {
    padding: "12px 10px",
    borderBottom: "1px solid rgba(255,255,255,0.08)",
    color: "rgba(255,255,255,0.92)",
    fontSize: 14,
    verticalAlign: "top",
  },

  badge: {
    fontSize: 12,
    padding: "6px 10px",
    borderRadius: 999,
    border: "1px solid rgba(255,255,255,0.12)",
    background: "rgba(255,255,255,0.05)",
    color: "rgba(255,255,255,0.85)",
  },
  pill: {
    fontSize: 11,
    padding: "4px 8px",
    borderRadius: 999,
    background: "rgba(255,255,255,0.10)",
    border: "1px solid rgba(255,255,255,0.12)",
    color: "rgba(255,255,255,0.85)",
  },
  pillSoft: {
    fontSize: 12,
    padding: "5px 10px",
    borderRadius: 999,
    border: "1px solid rgba(255,255,255,0.10)",
    background: "rgba(255,255,255,0.06)",
    display: "inline-block",
  },

  code: {
    fontSize: 12,
    padding: "6px 10px",
    borderRadius: 14,
    border: "1px solid rgba(255,255,255,0.10)",
    background: "rgba(255,255,255,0.05)",
    display: "inline-block",
    maxWidth: 560,
    overflow: "hidden",
    textOverflow: "ellipsis",
    whiteSpace: "nowrap",
  },

  note: { marginTop: 10, fontSize: 12, opacity: 0.75 },

  hr: { height: 1, background: "rgba(255,255,255,0.10)", margin: "14px 0" },

  error: {
    padding: 12,
    borderRadius: 16,
    border: "1px solid rgba(239,68,68,0.35)",
    background: "rgba(239,68,68,0.10)",
    color: "rgba(255,255,255,0.92)",
    marginBottom: 10,
  },
};
