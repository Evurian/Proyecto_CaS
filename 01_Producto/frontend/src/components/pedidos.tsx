"use client";

import Link from "next/link";
import { CheckCircle2, ClipboardList, Eye, PackageCheck, Plus } from "lucide-react";
import { useState, type FormEvent } from "react";
import { api, estados, etiquetas, fecha, json, mensaje, numeroPedido, parametros, soles, type Bandeja, type Estado, type Pedido } from "@/lib/api";
import { useRemote } from "@/lib/use-remote";
import { Aviso, Cargando, Dialogo, Encabezado, EstadoTag, Paginador, Vacio } from "./ui";

const acciones = {
  confirmar: { titulo: "Confirmar pedido", detalle: "La confirmación debita las unidades del inventario.", resultado: "confirmado" },
  rechazar: { titulo: "Rechazar pedido", detalle: "El motivo quedará visible en el historial.", resultado: "rechazado" },
  entregar: { titulo: "Registrar entrega", detalle: "El pedido quedará entregado y se cerrará su ciclo.", resultado: "entregado" },
  anular: { titulo: "Anular pedido", detalle: "Si estaba confirmado, sus unidades regresarán al inventario.", resultado: "anulado" },
};
type Accion = keyof typeof acciones;

export function Pedidos() {
  const [estado, setEstado] = useState<Estado | "">("");
  const [pagina, setPagina] = useState(0);
  const [id, setId] = useState<number | null>(null);
  const [accion, setAccion] = useState<Accion | null>(null);
  const [motivo, setMotivo] = useState("");
  const [ocupado, setOcupado] = useState(false);
  const [error, setError] = useState("");
  const [aviso, setAviso] = useState("");
  const bandeja = useRemote<Bandeja>("/admin/pedidos?" + parametros({ estado, pagina }));
  const detalle = useRemote<Pedido>(id === null ? null : `/admin/pedidos/${id}`);
  const pedido = detalle.datos?.id === id ? detalle.datos : null;

  function abrirAccion(valor: Accion) {
    setError("");
    setMotivo("");
    setAccion(valor);
  }

  async function aplicar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    if (id === null || accion === null) return;
    setOcupado(true);
    setError("");
    try {
      await api<Pedido>(`/admin/pedidos/${id}/${accion}`, json("POST", accion === "rechazar" ? { motivo } : undefined));
      setAviso(`Pedido ${numeroPedido(id)} ${acciones[accion].resultado}.`);
      setAccion(null);
      detalle.recargar();
      bandeja.recargar();
    } catch (fallo) {
      setError(mensaje(fallo));
      detalle.recargar();
      bandeja.recargar();
    } finally {
      setOcupado(false);
    }
  }

  const resumen = [
    { estado: "REGISTRADO" as const, titulo: "Por confirmar", icono: ClipboardList, clase: "warm" },
    { estado: "CONFIRMADO" as const, titulo: "Listos para entregar", icono: CheckCircle2, clase: "green" },
    { estado: "ENTREGADO" as const, titulo: "Entregados", icono: PackageCheck, clase: "blue" },
  ];
  function filtrar(s: Estado | "") { setEstado(s); setPagina(0); }

  return <>
    <Encabezado titulo="Pedidos" detalle="Confirma disponibilidad y da seguimiento a las entregas de mostrador."
      accion={<Link className="button primary" href="/pedidos/nuevo"><Plus size={17} />Nuevo pedido</Link>} />
    <div className="stats-bar" aria-label="Resumen de pedidos">{resumen.map((item) =>
      <button type="button" className="stat" key={item.estado} aria-pressed={estado === item.estado} onClick={() => filtrar(item.estado)}>
        <span className={`stat-icon ${item.clase}`}><item.icono size={21} /></span>
        <span className="stat-copy"><span>{item.titulo}</span><strong>{bandeja.datos ? bandeja.datos.porEstado[item.estado] ?? 0 : "—"}</strong></span>
      </button>)}</div>
    {aviso && <Aviso tipo="exito">{aviso}</Aviso>}
    <section className="panel" aria-label="Bandeja de gestión de pedidos">
      <div className="panel-heading"><h2>Bandeja de pedidos</h2></div>
      <div className="filter-tabs" aria-label="Filtrar por estado">
        <button type="button" onClick={() => filtrar("")} aria-pressed={estado === ""}>Todos</button>
        {estados.map((e) => <button type="button" key={e} onClick={() => filtrar(e)} aria-pressed={e === estado}>{etiquetas[e]}</button>)}
      </div>
      {bandeja.error && <Aviso>{bandeja.error}</Aviso>}
      {bandeja.cargando && !bandeja.datos && <Cargando />}
      {bandeja.datos && <>
        {!bandeja.datos.pedidos.items.length ? <Vacio titulo="Sin pedidos en este estado" /> :
          <div className="table-scroll"><table className="orders-table">
            <thead><tr><th>Pedido</th><th>Fecha de registro</th><th>Registrado por</th><th>Estado</th><th className="numeric">Total</th><th className="numeric">Detalle</th></tr></thead>
            <tbody>{bandeja.datos.pedidos.items.map((p) => <tr key={p.id}>
              <td><button className="text-button code" data-testid={`pedido-${p.id}`} type="button" onClick={() => setId(p.id)}>{numeroPedido(p.id)}</button></td>
              <td>{fecha(p.fechaRegistro)}</td><td>{p.registradoPor}</td><td><EstadoTag estado={p.estado} /></td>
              <td className="numeric money">{soles(p.total)}</td>
              <td className="numeric"><button className="icon-button line" type="button" onClick={() => setId(p.id)} aria-label={`Ver pedido ${numeroPedido(p.id)}`}><Eye size={17} /></button></td>
            </tr>)}</tbody>
          </table></div>}
        <Paginador pagina={bandeja.datos.pedidos} cambiar={setPagina} singular="pedido" plural="pedidos" />
      </>}
    </section>
    {id !== null && <Dialogo titulo={`Pedido ${numeroPedido(id)}`} cerrar={() => { setId(null); setAccion(null); }} amplio ocupado={ocupado}>
      {detalle.error && <Aviso>{detalle.error}</Aviso>}
      {!pedido && !detalle.error && <Cargando />}
      {pedido && <div className="dialog-body">
        <div className="pedido-meta"><EstadoTag estado={pedido.estado} /><span>{fecha(pedido.fechaRegistro)}</span><span>{pedido.registradoPor}</span></div>
        {pedido.fechaConfirmacion && <p className="muted">Confirmado el {fecha(pedido.fechaConfirmacion)}</p>}
        {pedido.motivoRechazo && <p className="note"><strong>Motivo de rechazo</strong> {pedido.motivoRechazo}</p>}
        <div className="table-scroll"><table>
          <thead><tr><th>Producto</th><th className="numeric">Cantidad</th><th className="numeric">Precio</th><th className="numeric">Subtotal</th></tr></thead>
          <tbody>{pedido.items.map((i) => <tr key={i.productoId}><td><strong>{i.titulo}</strong><small>{i.codigo}</small></td>
            <td className="numeric">{i.cantidad}</td><td className="numeric">{soles(i.precioUnitario)}</td><td className="numeric">{soles(i.subtotal)}</td></tr>)}</tbody>
        </table></div>
        <div className="total"><strong>Total</strong><strong>{soles(pedido.total)}</strong></div>
        {accion ? <form className="confirm-box" onSubmit={aplicar}>
          <div><strong>{acciones[accion].titulo}</strong><p>{acciones[accion].detalle}</p></div>
          {accion === "rechazar" && <label>Motivo del rechazo<textarea required maxLength={255} value={motivo} onChange={(e) => setMotivo(e.target.value)} /></label>}
          {error && <Aviso>{error}</Aviso>}
          <div className="action-row">
            <button className="button secondary" type="button" disabled={ocupado} onClick={() => setAccion(null)}>Volver</button>
            <button type="submit" className={`button ${accion === "anular" || accion === "rechazar" ? "danger" : "primary"}`}
              disabled={ocupado || (accion === "rechazar" && !motivo.trim())} data-testid="aplicar-accion">{ocupado ? "Guardando…" : acciones[accion].titulo}</button>
          </div>
        </form> : <div className="action-row">
          {pedido.estado === "REGISTRADO" && <>
            <button type="button" className="button secondary" onClick={() => abrirAccion("rechazar")}>Rechazar</button>
            <button type="button" className="button primary" data-testid="accion-confirmar" onClick={() => abrirAccion("confirmar")}>Confirmar</button>
          </>}
          {pedido.estado === "CONFIRMADO" && <button type="button" className="button primary" data-testid="accion-entregar" onClick={() => abrirAccion("entregar")}>Registrar entrega</button>}
          {(pedido.estado === "REGISTRADO" || pedido.estado === "CONFIRMADO") &&
            <button type="button" className="button secondary danger-text" onClick={() => abrirAccion("anular")}>Anular</button>}
        </div>}
      </div>}
    </Dialogo>}
  </>;
}
