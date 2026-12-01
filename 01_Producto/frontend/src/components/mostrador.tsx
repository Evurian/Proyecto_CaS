"use client";

import Link from "next/link";
import { BookOpen, Package, Plus, Search, ShoppingBasket, X } from "lucide-react";
import { useEffect, useState, type FormEvent } from "react";
import { api, json, mensaje, numeroPedido, parametros, soles, type Pagina, type Pedido, type Producto } from "@/lib/api";
import { useRemote } from "@/lib/use-remote";
import { Aviso, Buscar, Cargando, Encabezado, Paginador, Stock, Vacio } from "./ui";

function useCatalogo(limite: number) {
  const [q, buscar] = useState("");
  const [texto, enviar] = useState("");
  const [categoria, cambiarCategoria] = useState("");
  const [pagina, cambiarPagina] = useState(0);
  useEffect(() => {
    const id = setTimeout(() => { enviar(q.trim()); cambiarPagina(0); }, 180);
    return () => clearTimeout(id);
  }, [q]);
  const lista = useRemote<Pagina<Producto>>("/catalogo?" + parametros({ q: texto, categoria, pagina, limite }));
  const categorias = useRemote<string[]>("/catalogo/categorias");
  return { ...lista, categorias: categorias.datos, q, buscar, categoria, cambiarPagina,
    cambiarCategoria: (valor: string) => { cambiarCategoria(valor); cambiarPagina(0); } };
}

export function Catalogo() {
  const lista = useCatalogo(24);
  return <>
    <Encabezado titulo="Catálogo" detalle="Consulta precios y disponibilidad para venta en mostrador."
      accion={<Link className="button primary" href="/pedidos/nuevo"><Plus size={17} />Nuevo pedido</Link>} />
    <section className="panel" aria-label="Catálogo de productos">
      <div className="toolbar">
        <Buscar valor={lista.q} cambiar={lista.buscar} />
        <label className="inline-field"><span>Categoría</span><select value={lista.categoria} onChange={(e) => lista.cambiarCategoria(e.target.value)}>
          <option value="">Todas</option>{lista.categorias?.map((c) => <option key={c}>{c}</option>)}
        </select></label>
      </div>
      {lista.error && <Aviso>{lista.error}</Aviso>}
      {lista.cargando && !lista.datos && <Cargando />}
      {lista.datos && <>
        {lista.datos.items.length === 0 ? <Vacio titulo="Sin resultados" detalle="Prueba con otro término o categoría." /> :
          <div className="table-scroll"><table>
            <thead><tr><th>Producto</th><th>ISBN o código</th><th>Categoría</th><th className="numeric">Precio</th><th className="numeric">Físico</th><th className="numeric">Mínimo</th><th className="numeric">Vendible</th></tr></thead>
            <tbody>{lista.datos.items.map((p) => <tr key={p.id}>
              <td><div className="product-title"><span className="product-icon">{p.autor || p.editorial ? <BookOpen size={17} /> : <Package size={17} />}</span>
                <div><strong>{p.titulo}</strong>{(p.autor || p.editorial) && <small>{[p.autor, p.editorial].filter(Boolean).join(" · ")}</small>}</div>
              </div></td><td className="code">{p.codigo}</td><td>{p.categoria}</td><td className="numeric">{soles(p.precio)}</td>
              <td className="numeric">{p.stockFisico}</td><td className="numeric">{p.stockMinimo}</td>
              <td className="numeric"><Stock cantidad={p.stockVendible} bajo={p.stockFisico <= p.stockMinimo} /></td>
            </tr>)}</tbody>
          </table></div>}
        <Paginador pagina={lista.datos} cambiar={lista.cambiarPagina} singular="producto" plural="productos" />
      </>}
    </section>
  </>;
}

type Seleccion = { producto: Producto; cantidad: number };

export function NuevoPedido() {
  const lista = useCatalogo(24);
  const [items, setItems] = useState<Seleccion[]>([]);
  const [ocupado, setOcupado] = useState(false);
  const [error, setError] = useState("");
  const [guardado, setGuardado] = useState<Pedido | null>(null);
  const cantidadTotal = items.reduce((suma, i) => suma + i.cantidad, 0);
  const total = items.reduce((suma, i) => suma + Math.round(i.producto.precio * 100) * i.cantidad, 0) / 100;
  const invalido = items.some((i) => i.cantidad <= 0 || i.cantidad > i.producto.stockVendible || !Number.isInteger(i.cantidad));

  function agregar(p: Producto) {
    setGuardado(null);
    setError("");
    setItems((actual) => {
      const linea = actual.find((i) => i.producto.id === p.id);
      if (!linea) return [...actual, { producto: p, cantidad: 1 }];
      return actual.map((i) => i.producto.id === p.id ? { producto: p, cantidad: Math.min(p.stockVendible, i.cantidad + 1) } : i);
    });
  }

  async function guardar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    if (ocupado || !items.length || invalido) return;
    setOcupado(true);
    setError("");
    try {
      const pedido = await api<Pedido>("/pedidos", json("POST", { items: items.map((i) => ({ productoId: i.producto.id, cantidad: i.cantidad })) }));
      setGuardado(pedido);
      setItems([]);
    } catch (fallo) {
      setError(mensaje(fallo));
      lista.recargar();
    } finally {
      setOcupado(false);
    }
  }

  return <>
    <Encabezado titulo="Nuevo pedido" detalle="Agrega los productos y revisa el importe antes de registrar." />
    {guardado && <Aviso tipo="exito">Pedido {numeroPedido(guardado.id)} registrado por {soles(guardado.total)}.</Aviso>}
    <div className="split-page order-layout">
      <section className="panel">
        <div className="panel-heading"><h2>Productos</h2></div>
        <div className="toolbar no-top"><Buscar valor={lista.q} cambiar={lista.buscar} placeholder="Buscar un producto" /></div>
        {lista.error && <Aviso>{lista.error}</Aviso>}
        {lista.cargando && !lista.datos && <Cargando />}
        {lista.datos?.items.length === 0 && <Vacio titulo="Sin resultados" />}
        <div className="pick-list">
          {lista.datos?.items.map((p) => {
            const elegido = items.find((i) => i.producto.id === p.id);
            return <div className="pick-row" key={p.id}>
              <div><strong>{p.titulo}</strong><small>{p.codigo} · {p.stockVendible} disponibles</small></div>
              <span className="money">{soles(p.precio)}</span><button type="button" className="icon-button line"
                aria-label={`Agregar ${p.titulo}`} data-testid={`agregar-${p.codigo}`}
                title={p.stockVendible === 0 ? "Stock no disponible" : `Agregar ${p.titulo}`}
                disabled={ocupado || p.stockVendible === 0 || (elegido?.cantidad ?? 0) >= p.stockVendible}
                onClick={() => agregar(p)}><Plus size={18} /></button>
            </div>;
          })}
        </div>
        {lista.datos && <Paginador pagina={lista.datos} cambiar={lista.cambiarPagina} singular="producto" plural="productos" />}
      </section>
      <form onSubmit={guardar} className="panel order-summary">
        <div className="panel-heading"><h2>Detalle del pedido</h2><ShoppingBasket size={19} /></div>
        {error && <Aviso>{error}</Aviso>}
        {!items.length && <Vacio titulo="El pedido está vacío" detalle="Selecciona un producto del catálogo." />}
        <div className="cart-list">
          {items.map((item) => <div className="cart-row" key={item.producto.id}>
            <div><strong>{item.producto.titulo}</strong><small>{soles(item.producto.precio)} por unidad · Subtotal {soles(Math.round(item.producto.precio * 100) * item.cantidad / 100)}</small></div>
            <input type="number" min={1} max={item.producto.stockVendible} required value={item.cantidad || ""}
              aria-label={`Cantidad de ${item.producto.titulo}`} disabled={ocupado} onChange={(e) => {
                const cantidad = Number(e.target.value);
                setItems((lineas) => lineas.map((i) => i.producto.id === item.producto.id ? { ...i, cantidad } : i));
              }} />
            <button type="button" className="icon-button" onClick={() => setItems(items.filter((i) => i.producto.id !== item.producto.id))}
              aria-label={`Quitar ${item.producto.titulo}`} disabled={ocupado}><X size={16} /></button>
          </div>)}
        </div>
        <div className="order-foot">
          {invalido && <p className="field-error">Ajusta las cantidades a las unidades vendibles.</p>}
          <div className="total"><span>{cantidadTotal} {cantidadTotal === 1 ? "unidad" : "unidades"}<strong>Total estimado</strong></span><strong>{soles(total)}</strong></div>
          <button type="submit" className="button primary w-full" data-testid="guardar-pedido" disabled={ocupado || invalido || !items.length}>{ocupado ? "Registrando…" : "Registrar pedido"}</button>
        </div>
      </form>
    </div>
  </>;
}
