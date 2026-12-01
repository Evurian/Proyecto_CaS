"use client";

import { Boxes, Coins, PackagePlus, PenLine, Plus, TriangleAlert } from "lucide-react";
import { useEffect, useState, type FormEvent } from "react";
import { api, estados, etiquetas, fecha, hoy, json, mensaje, mesActual, parametros, soles,
  type Estado, type Ingreso, type OpcionProducto, type Pagina, type Producto, type Reporte } from "@/lib/api";
import { useRemote } from "@/lib/use-remote";
import { Aviso, Buscar, Cargando, Dialogo, Encabezado, Paginador, Vacio } from "./ui";

function datosFormulario(form: HTMLFormElement) {
  return new FormData(form);
}

export function Productos() {
  const [texto, setTexto] = useState("");
  const [q, setQ] = useState("");
  const [pagina, setPagina] = useState(0);
  const [edicion, setEdicion] = useState<Producto | "nuevo" | null>(null);
  const [baja, setBaja] = useState<Producto | null>(null);
  const [ocupado, setOcupado] = useState(false);
  const [error, setError] = useState("");
  const [aviso, setAviso] = useState("");
  const lista = useRemote<Pagina<Producto>>("/admin/productos?" + parametros({ q, pagina }));
  const producto = edicion === "nuevo" ? null : edicion;

  useEffect(() => {
    const id = setTimeout(() => { setQ(texto.trim()); setPagina(0); }, 180);
    return () => clearTimeout(id);
  }, [texto]);

  function abrir(item: Producto | "nuevo") {
    setError("");
    setEdicion(item);
  }

  async function guardar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    const fd = datosFormulario(evento.currentTarget);
    const datos = {
      codigo: String(fd.get("codigo")), titulo: String(fd.get("titulo")), autor: String(fd.get("autor")),
      editorial: String(fd.get("editorial")), categoria: String(fd.get("categoria")),
      precio: Number(fd.get("precio")), stockMinimo: Number(fd.get("stockMinimo")),
      ...(producto ? {} : { stockInicial: Number(fd.get("stockInicial")) }),
    };
    setOcupado(true);
    setError("");
    try {
      const resultado = await api<Producto>(producto ? `/admin/productos/${producto.id}` : "/admin/productos", json(producto ? "PUT" : "POST", datos));
      setAviso(`${resultado.titulo} se guardó correctamente.`);
      setEdicion(null);
      lista.recargar();
    } catch (fallo) {
      setError(mensaje(fallo));
    } finally {
      setOcupado(false);
    }
  }

  async function desactivar() {
    if (!baja) return;
    setOcupado(true);
    setError("");
    try {
      await api(`/admin/productos/${baja.id}`, json("DELETE"));
      setAviso(`${baja.titulo} se dio de baja.`);
      setBaja(null);
      lista.recargar();
    } catch (fallo) {
      setError(mensaje(fallo));
    } finally {
      setOcupado(false);
    }
  }

  return <>
    <Encabezado titulo="Productos" detalle="Administra los datos del catálogo y sus reservas de stock."
      accion={<button className="button primary" type="button" onClick={() => abrir("nuevo")}><Plus size={17} />Nuevo producto</button>} />
    {aviso && <Aviso tipo="exito">{aviso}</Aviso>}
    <section className="panel" aria-label="Administración de productos">
      <div className="toolbar"><Buscar valor={texto} cambiar={setTexto} /></div>
      {lista.error && <Aviso>{lista.error}</Aviso>}
      {lista.cargando && !lista.datos && <Cargando />}
      {lista.datos && <>
        {lista.datos.items.length ? <div className="table-scroll"><table>
          <thead><tr><th>Producto</th><th>Código</th><th>Categoría</th><th className="numeric">Precio</th><th className="numeric">Stock</th><th>Estado</th><th className="numeric">Acciones</th></tr></thead>
          <tbody>{lista.datos.items.map((p) => <tr key={p.id}>
            <td><strong>{p.titulo}</strong>{p.autor && <small>{p.autor}</small>}</td><td className="code">{p.codigo}</td><td>{p.categoria}</td>
            <td className="numeric">{soles(p.precio)}</td><td className="numeric">{p.stockFisico} / {p.stockMinimo}</td>
            <td><span className={`tag ${p.activo ? "tag-stock" : "tag-anulado"}`}><span className="tag-dot" />{p.activo ? "Activo" : "De baja"}</span></td>
            <td className="numeric"><div className="actions-inline">
              <button type="button" className="icon-button line" aria-label={`Editar ${p.titulo}`} onClick={() => abrir(p)}><PenLine size={15} /></button>
              {p.activo && <button type="button" className="text-button small danger-text" onClick={() => { setError(""); setBaja(p); }}>Dar de baja</button>}
            </div></td>
          </tr>)}</tbody>
        </table></div> : <Vacio titulo="Sin resultados" />}
        <Paginador pagina={lista.datos} cambiar={setPagina} singular="producto" plural="productos" />
      </>}
    </section>
    {edicion && <Dialogo titulo={producto ? "Editar producto" : "Nuevo producto"} ocupado={ocupado} cerrar={() => setEdicion(null)}>
      <form className="dialog-body form-stack" onSubmit={guardar}>
        {error && <Aviso>{error}</Aviso>}
        <label>Título o nombre<input name="titulo" required maxLength={150} defaultValue={producto?.titulo} /></label>
        <div className="fields-2">
          <label>ISBN o código<input name="codigo" required maxLength={30} defaultValue={producto?.codigo} /></label>
          <label>Categoría<input name="categoria" required maxLength={50} defaultValue={producto?.categoria} /></label>
          <label>Autor<input name="autor" maxLength={100} defaultValue={producto?.autor ?? ""} /></label>
          <label>Editorial<input name="editorial" maxLength={100} defaultValue={producto?.editorial ?? ""} /></label>
          <label>Precio en soles<input name="precio" type="number" required min="0" step="0.01" defaultValue={producto?.precio} /></label>
          <label>Stock mínimo<input name="stockMinimo" type="number" required min="0" step="1" defaultValue={producto?.stockMinimo ?? 0} /></label>
          {!producto && <label>Stock inicial<input name="stockInicial" type="number" required min="0" step="1" defaultValue={0} /></label>}
        </div>
        <div className="action-row"><button className="button secondary" type="button" disabled={ocupado} onClick={() => setEdicion(null)}>Cancelar</button>
          <button className="button primary" type="submit" disabled={ocupado}>{ocupado ? "Guardando…" : "Guardar producto"}</button></div>
      </form>
    </Dialogo>}
    {baja && <Dialogo titulo="Dar de baja producto" ocupado={ocupado} cerrar={() => setBaja(null)}>
      <div className="dialog-body form-stack">
        <p><strong>{baja.titulo}</strong> dejará de aparecer en el catálogo de venta. Sus pedidos e ingresos se conservarán.</p>
        {error && <Aviso>{error}</Aviso>}
        <div className="action-row"><button className="button secondary" type="button" disabled={ocupado} onClick={() => setBaja(null)}>Cancelar</button>
          <button className="button danger" type="button" disabled={ocupado} onClick={desactivar}>{ocupado ? "Guardando…" : "Dar de baja"}</button></div>
      </div>
    </Dialogo>}
  </>;
}

function Alertas({ productos }: { productos: Producto[] }) {
  return <section className="panel">
    <div className="panel-heading"><h2>Stock mínimo</h2><TriangleAlert size={19} /></div>
    {productos.length ? <div className="alert-stock-list">{productos.map((p) => <div className="stock-row" key={p.id}>
      <div><strong>{p.titulo}</strong><small>{p.codigo}</small></div>
      <span className="tag tag-attention">{p.stockFisico} / {p.stockMinimo} mín.</span>
    </div>)}</div> : <Vacio titulo="Todos los productos están sobre el mínimo" />}
  </section>;
}

export function Reposicion() {
  const [pagina, setPagina] = useState(0);
  const [cantidad, setCantidad] = useState("");
  const [costo, setCosto] = useState("");
  const [ocupado, setOcupado] = useState(false);
  const [error, setError] = useState("");
  const [aviso, setAviso] = useState("");
  const opciones = useRemote<OpcionProducto[]>("/admin/productos/opciones");
  const alertas = useRemote<Producto[]>("/admin/inventario/alertas");
  const ingresos = useRemote<Pagina<Ingreso>>("/admin/ingresos?" + parametros({ pagina }));

  async function ingresar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const form = e.currentTarget;
    const fd = datosFormulario(form);
    setOcupado(true);
    setError("");
    try {
      const ingreso = await api<Ingreso>("/admin/ingresos", json("POST", {
        productoId: Number(fd.get("producto")), proveedor: String(fd.get("proveedor")),
        cantidad: Number(cantidad), costoUnitario: Number(costo),
      }));
      setAviso(`Ingreso registrado. ${ingreso.cantidad} unidades de ${ingreso.titulo} se añadieron al stock.`);
      form.reset();
      setCosto("");
      setCantidad("");
      setPagina(0);
      alertas.recargar();
      ingresos.recargar();
    } catch (fallo) {
      setError(mensaje(fallo));
    } finally {
      setOcupado(false);
    }
  }

  return <>
    <Encabezado titulo="Reposición" detalle="Registra la mercadería recibida y consulta los ingresos del inventario." />
    {aviso && <Aviso tipo="exito">{aviso}</Aviso>}
    <div className="split-page stock-layout">
      <section className="panel">
        <div className="panel-heading"><h2>Nuevo ingreso</h2><PackagePlus size={19} /></div>
        <form onSubmit={ingresar} className="panel-body form-stack">
          {(error || opciones.error) && <Aviso>{error || opciones.error}</Aviso>}
          <label>Producto<select name="producto" required defaultValue="" data-testid="ingreso-producto">
            <option value="" disabled>{opciones.cargando ? "Cargando productos…" : "Selecciona un producto"}</option>
            {opciones.datos?.map((p) => <option key={p.id} value={p.id}>{p.codigo} · {p.titulo}</option>)}
          </select></label>
          <label>Proveedor<input name="proveedor" required maxLength={100} placeholder="Nombre o razón social" /></label>
          <div className="fields-2">
            <label>Cantidad<input name="cantidad" type="number" required min="1" step="1" value={cantidad} onChange={(e) => setCantidad(e.target.value)} /></label>
            <label>Costo unitario (S/)<input name="costo" type="number" required min="0.01" step="0.01" value={costo} onChange={(e) => setCosto(e.target.value)} /></label>
          </div>
          <div className="total"><strong>Costo del lote</strong><strong>{soles(Math.round(Number(costo) * 100) * Number(cantidad) / 100)}</strong></div>
          <button className="button primary" type="submit" data-testid="registrar-ingreso" disabled={ocupado || opciones.cargando}>{ocupado ? "Registrando…" : "Registrar ingreso"}</button>
        </form>
      </section>
      <div>{alertas.error && <Aviso>{alertas.error}</Aviso>}{alertas.datos ? <Alertas productos={alertas.datos} /> : <Cargando />}</div>
    </div>
    <section className="panel">
      <div className="panel-heading"><h2>Historial de ingresos</h2></div>
      {ingresos.error && <Aviso>{ingresos.error}</Aviso>}
      {ingresos.cargando && !ingresos.datos && <Cargando />}
      {ingresos.datos && <>
        {ingresos.datos.items.length ? <div className="table-scroll"><table>
          <thead><tr><th>Fecha</th><th>Producto</th><th>Proveedor</th><th className="numeric">Cantidad</th><th className="numeric">Costo lote</th><th>Registrado por</th></tr></thead>
          <tbody>{ingresos.datos.items.map((i) => <tr key={i.id}><td>{fecha(i.fecha)}</td><td><strong>{i.titulo}</strong></td><td>{i.proveedor}</td>
            <td className="numeric">{i.cantidad}</td><td className="numeric">{soles(i.costoTotal)}</td><td>{i.administrador}</td></tr>)}</tbody>
        </table></div> : <Vacio titulo="Aún no hay ingresos" />}
        <Paginador pagina={ingresos.datos} cambiar={setPagina} singular="ingreso" plural="ingresos" />
      </>}
    </section>
  </>;
}

export function Reportes() {
  const [filtros, setFiltros] = useState({ desde: mesActual(), hasta: hoy(), estado: "", productoId: "" });
  const [consulta, setConsulta] = useState(filtros);
  const informe = useRemote<Reporte>("/admin/reportes?" + parametros(consulta));
  const opciones = useRemote<OpcionProducto[]>("/admin/productos/opciones?incluirBajas=true");
  const datos = informe.datos;
  const maximo = Math.max(1, ...estados.map((e) => datos?.porEstado[e] ?? 0));

  function cambiar(key: keyof typeof filtros, valor: string) {
    setFiltros((actual) => ({ ...actual, [key]: valor }));
  }

  return <>
    <Encabezado titulo="Reportes" detalle="Consulta ventas por fecha de registro, producto y estado." />
    <form className="panel report-filters" onSubmit={(e) => { e.preventDefault(); setConsulta(filtros); informe.recargar(); }}>
      <label>Desde<input type="date" value={filtros.desde} required onChange={(e) => cambiar("desde", e.target.value)} /></label>
      <label>Hasta<input type="date" value={filtros.hasta} required min={filtros.desde} onChange={(e) => cambiar("hasta", e.target.value)} /></label>
      <label>Producto<select value={filtros.productoId} onChange={(e) => cambiar("productoId", e.target.value)}>
        <option value="">Todos los productos</option>{opciones.datos?.map((p) => <option value={p.id} key={p.id}>{p.titulo}</option>)}
      </select></label>
      <label>Estado<select value={filtros.estado} onChange={(e) => cambiar("estado", e.target.value as Estado | "")}>
        <option value="">Todos los estados</option>{estados.map((e) => <option key={e} value={e}>{etiquetas[e]}</option>)}
      </select></label>
      <button className="button primary" type="submit" disabled={informe.cargando}>Aplicar filtros</button>
    </form>
    {opciones.error && <Aviso>{opciones.error}</Aviso>}
    {informe.error && <Aviso>{informe.error}</Aviso>}
    {informe.cargando && <Cargando texto="Calculando reporte…" />}
    {!informe.cargando && datos && !informe.error && <>
      <div className="stats-bar">
        <div className="stat"><span className="stat-icon green"><Coins size={21} /></span><span className="stat-copy"><span>Total vendido</span><strong>{soles(datos.totalVendido)}</strong></span></div>
        <div className="stat"><span className="stat-icon warm"><Boxes size={21} /></span><span className="stat-copy"><span>Unidades vendidas</span><strong>{datos.unidadesVendidas}</strong></span></div>
        <div className="stat"><span className="stat-icon blue"><PackagePlus size={21} /></span><span className="stat-copy"><span>Pedidos de venta</span><strong>{datos.pedidosDeVenta}</strong></span></div>
      </div>
      <div className="split-page stock-layout">
        <section className="panel">
          <div className="panel-heading"><h2>Pedidos por estado</h2></div>
          <div className="chart" aria-label="Cantidad de pedidos por estado">{estados.map((e) => {
            const cantidad = datos.porEstado[e] ?? 0;
            return <div className="bar-row" key={e}><span>{etiquetas[e]}</span><div className="bar-track">
              <span className={`bar-fill bar-${e.toLowerCase()}`} style={{ width: `${cantidad / maximo * 100}%` }} />
            </div><strong>{cantidad}</strong></div>;
          })}</div>
        </section>
        <Alertas productos={datos.bajoMinimo} />
      </div>
      <section className="panel">
        <div className="panel-heading"><h2>Ventas por producto</h2></div>
        {datos.productos.length ? <div className="table-scroll"><table>
          <thead><tr><th>Producto</th><th>Código</th><th className="numeric">Unidades</th><th className="numeric">Importe</th></tr></thead>
          <tbody>{datos.productos.map((p) => <tr key={p.productoId}><td><strong>{p.titulo}</strong></td>
            <td className="code">{p.codigo}</td><td className="numeric">{p.unidades}</td><td className="numeric">{soles(p.importe)}</td></tr>)}</tbody>
        </table></div> : <Vacio titulo="Sin ventas confirmadas o entregadas para este filtro" />}
      </section>
    </>}
  </>;
}
