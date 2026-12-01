"use client";

import Link from "next/link";
import { ArrowRight, ArrowUpRight, Boxes, CalendarDays, CircleCheck, ClipboardList,
  Clock3, PackageOpen, Plus, TriangleAlert, Wallet } from "lucide-react";
import { useEffect, useRef, useState, type CSSProperties, type KeyboardEvent } from "react";
import { numeroPedido, soles, type ActividadDia, type ConteoEstados,
  type Estado, type ResumenInicio, type Sesion } from "@/lib/api";
import { useRemote } from "@/lib/use-remote";
import { Aviso, Cargando, EstadoTag, Vacio } from "./ui";

const periodos = [7, 14, 30] as const;
const formatoNumero = new Intl.NumberFormat("es-PE");
const fechaLarga = new Intl.DateTimeFormat("es-PE", { dateStyle: "full", timeZone: "America/Lima" });
const fechaCorta = new Intl.DateTimeFormat("es-PE", { day: "numeric", month: "short", timeZone: "America/Lima" });
const hora = new Intl.DateTimeFormat("es-PE", { hour: "numeric", minute: "2-digit", timeZone: "America/Lima" });
const estadosGrafico: { estado: Estado; color: string; texto: string }[] = [
  { estado: "ENTREGADO", color: "#087257", texto: "Entregados" },
  { estado: "CONFIRMADO", color: "#47758e", texto: "Confirmados" },
  { estado: "REGISTRADO", color: "#a36d2c", texto: "Por confirmar" },
  { estado: "RECHAZADO", color: "#ae5148", texto: "Rechazados" },
  { estado: "ANULADO", color: "#76847d", texto: "Anulados" },
];

function total(conteo: ConteoEstados) {
  return Object.values(conteo).reduce((suma, valor) => suma + valor, 0);
}

function diaLocal(valor: string) {
  return new Date(valor + "T12:00:00-05:00");
}

export function Inicio({ sesion }: { sesion: Sesion }) {
  const [dias, setDias] = useState<(typeof periodos)[number]>(7);
  const carga = useRemote<ResumenInicio>(`/inicio?dias=${dias}`);
  const datos = carga.datos?.actividad.length === dias ? carga.datos : null;
  const nombre = sesion.nombre.trim().split(/\s+/)[0];

  return <div className="inicio">
    <header className="inicio-header">
      <div><h1>Inicio</h1>
        <p>Hola, {nombre}. {sesion.rol === "ADMINISTRADOR" ? "Así va la operación de Pliego." : "Aquí están tus pedidos de mostrador."}</p>
      </div>
      <Link className="button primary inicio-nuevo" href="/pedidos/nuevo"><Plus size={19} />Nuevo pedido</Link>
    </header>
    <div className="inicio-periodo">
      <div className="inicio-fechas"><CalendarDays size={16} aria-hidden="true" />
        {datos ? <span>{fechaCorta.formatRange(diaLocal(datos.actividad[0].fecha), diaLocal(datos.actividad.at(-1)!.fecha))}</span> :
          <span>Últimos {dias} días</span>}
      </div>
      <div className="inicio-periodos" role="group" aria-label="Período del resumen">
        {periodos.map((periodo) => <button key={periodo} type="button" aria-pressed={dias === periodo} onClick={() => setDias(periodo)}>
          {periodo} días
        </button>)}
      </div>
    </div>
    {carga.error && <div className="inicio-error"><Aviso>{carga.error}</Aviso>
      <button className="button secondary" type="button" onClick={carga.recargar}>Reintentar</button></div>}
    <div className="inicio-contenido" aria-busy={carga.cargando}>
      {datos ? <>
        <Metricas datos={datos} />
        <div className="inicio-analisis">
          <Actividad key={dias} dias={datos.actividad} />
          <Distribucion conteo={datos.porEstado} />
        </div>
        <div className={datos.administracion ? "inicio-detalles" : undefined}>
          <Recientes pedidos={datos.recientes} administrador={Boolean(datos.administracion)} />
          {datos.administracion && <Alertas datos={datos.administracion} />}
        </div>
      </> : !carga.error && <section className="inicio-carga panel"><Cargando texto="Cargando el resumen de Pliego…" /></section>}
    </div>
  </div>;
}

function Metricas({ datos }: { datos: ResumenInicio }) {
  const metricas = [
    { etiqueta: datos.administracion ? "Pedidos del período" : "Mis pedidos", valor: formatoNumero.format(total(datos.porEstado)), icono: ClipboardList },
    { etiqueta: "Por confirmar", valor: formatoNumero.format(datos.porEstado.REGISTRADO ?? 0), icono: Clock3 },
    datos.administracion
      ? { etiqueta: "Total vendido", valor: soles(datos.administracion.totalVendido), icono: Wallet }
      : { etiqueta: "Listos para entregar", valor: formatoNumero.format(datos.porEstado.CONFIRMADO ?? 0), icono: PackageOpen },
    datos.administracion
      ? { etiqueta: "En el mínimo o por debajo", valor: formatoNumero.format(datos.administracion.totalAlertas), icono: Boxes }
      : { etiqueta: "Entregados", valor: formatoNumero.format(datos.porEstado.ENTREGADO ?? 0), icono: CircleCheck },
  ];

  return <dl className="inicio-metricas panel" aria-label="Indicadores de Inicio">
    {metricas.map(({ etiqueta, valor, icono: Icono }) => <div key={etiqueta}>
      <dt><Icono size={17} strokeWidth={1.7} aria-hidden="true" />{etiqueta}</dt>
      <dd>{valor}</dd>
    </div>)}
  </dl>;
}

function Actividad({ dias }: { dias: ActividadDia[] }) {
  const ultimoConPedidos = dias.findLastIndex((dia) => total(dia.porEstado) > 0);
  const [activo, setActivo] = useState(ultimoConPedidos >= 0 ? ultimoConPedidos : dias.length - 1);
  const barras = useRef<HTMLDivElement>(null);
  const cantidades = dias.map((dia) => total(dia.porEstado));
  const paso = Math.max(1, Math.ceil(Math.max(...cantidades) / 4));
  const maximo = paso * 4;
  const seleccionado = dias[activo];
  const cantidad = cantidades[activo];
  const marcas = dias.length <= 7 ? 1 : dias.length <= 14 ? 2 : 5;

  useEffect(() => {
    const contenedor = barras.current;
    const boton = contenedor?.querySelector<HTMLButtonElement>('[aria-pressed="true"]');
    if (contenedor && boton) contenedor.scrollLeft = Math.max(0, boton.offsetLeft - contenedor.clientWidth / 2);
  }, []);

  function mover(evento: KeyboardEvent<HTMLButtonElement>, indice: number) {
    const destinos: Record<string, number> = {
      ArrowLeft: Math.max(0, indice - 1), ArrowRight: Math.min(dias.length - 1, indice + 1),
      Home: 0, End: dias.length - 1,
    };
    const destino = destinos[evento.key];
    if (destino === undefined) return;
    evento.preventDefault();
    setActivo(destino);
    barras.current?.querySelectorAll<HTMLButtonElement>("button")[destino]?.focus();
  }

  return <section className="inicio-actividad" aria-labelledby="inicio-actividad-titulo">
    <div className="inicio-actividad-cabecera">
      <div><h2 id="inicio-actividad-titulo">Actividad de pedidos</h2><p>Por fecha de registro</p></div>
      <div className="inicio-dia" role="status" data-testid="inicio-dia">
        <span>{fechaCorta.format(diaLocal(seleccionado.fecha))}</span>
        <strong>{formatoNumero.format(cantidad)} {cantidad === 1 ? "pedido" : "pedidos"}</strong>
      </div>
    </div>
    <div className="inicio-grafico">
      <div className="inicio-eje" aria-hidden="true">{[4, 3, 2, 1, 0].map((fila) => <span key={fila}>{formatoNumero.format(fila * paso)}</span>)}</div>
      <div className="inicio-desplazable" ref={barras}>
        <div className="inicio-barras" role="group" aria-label="Pedidos por día. Usa las flechas para cambiar la fecha."
          style={{ "--dias": dias.length } as CSSProperties}>
          <div className="inicio-lineas" aria-hidden="true">{[4, 3, 2, 1, 0].map((fila) => <span key={fila} />)}</div>
          {dias.map((dia, i) => <button key={dia.fecha} type="button" className="inicio-barra"
            aria-label={`${fechaLarga.format(diaLocal(dia.fecha))}, ${cantidades[i]} ${cantidades[i] === 1 ? "pedido" : "pedidos"}`}
            aria-pressed={i === activo} tabIndex={i === activo ? 0 : -1} onClick={() => setActivo(i)} onKeyDown={(evento) => mover(evento, i)}>
            <span className="inicio-columna" aria-hidden="true">
              <span className="inicio-altura" style={{ height: `${100 * cantidades[i] / maximo}%`, "--orden": Math.min(i, 12) } as CSSProperties} />
            </span>
            <span className="inicio-dia-eje" aria-hidden="true">{i % marcas === 0 || (i === dias.length - 1 && marcas === 1) ? dia.fecha.slice(-2) : ""}</span>
          </button>)}
        </div>
      </div>
    </div>
  </section>;
}

function Distribucion({ conteo }: { conteo: ConteoEstados }) {
  const cantidad = total(conteo);
  let inicioAngulo = 0;
  const tramos = estadosGrafico.flatMap(({ estado, color }) => {
    const porcion = conteo[estado] ?? 0;
    if (!porcion) return [];
    const finAngulo = inicioAngulo + 100 * porcion / cantidad;
    const tramo = `${color} ${inicioAngulo}% ${finAngulo}%`;
    inicioAngulo = finAngulo;
    return [tramo];
  });

  return <section className="panel inicio-estados" aria-labelledby="inicio-estados-titulo">
    <h2 id="inicio-estados-titulo">Pedidos por estado</h2>
    <div className="inicio-anillo" style={{ background: cantidad ? `conic-gradient(${tramos.join(", ")})` : undefined }} aria-hidden="true">
      <div><strong>{formatoNumero.format(cantidad)}</strong><span>{cantidad === 1 ? "pedido" : "pedidos"}</span></div>
    </div>
    <dl className="inicio-leyenda">
      {estadosGrafico.map(({ estado, color, texto }) => <div key={estado}>
        <dt><span style={{ background: color }} aria-hidden="true" />{texto}</dt><dd>{formatoNumero.format(conteo[estado] ?? 0)}</dd>
      </div>)}
    </dl>
  </section>;
}

function Recientes({ pedidos, administrador }: { pedidos: ResumenInicio["recientes"]; administrador: boolean }) {
  return <section className="panel inicio-listado" aria-labelledby="inicio-recientes-titulo">
    <header><h2 id="inicio-recientes-titulo">{administrador ? "Pedidos recientes" : "Mis pedidos recientes"}</h2>
      {administrador && <Link className="inicio-enlace" href="/admin/pedidos">Abrir bandeja<ArrowRight size={15} /></Link>}
    </header>
    {pedidos.length ? <ul>
      {pedidos.map((pedido) => {
        const momento = new Date(pedido.fechaRegistro + "-05:00");
        return <li key={pedido.id} data-testid="inicio-pedido">
          <div className="inicio-pedido-nombre"><strong>{numeroPedido(pedido.id)}</strong>
            <small>{fechaCorta.format(momento)} · {hora.format(momento)}{administrador ? ` · ${pedido.registradoPor}` : ""}</small></div>
          <EstadoTag estado={pedido.estado} /><strong className="money">{soles(pedido.total)}</strong>
        </li>;
      })}
    </ul> : <Vacio titulo="Aún no hay pedidos en este período" />}
  </section>;
}

function Alertas({ datos }: { datos: NonNullable<ResumenInicio["administracion"]> }) {
  return <section className="panel inicio-listado inicio-alertas" aria-labelledby="inicio-alertas-titulo">
    <header><h2 id="inicio-alertas-titulo"><TriangleAlert size={18} aria-hidden="true" />Alertas de stock</h2>
      <Link className="inicio-enlace" href="/admin/reposicion">Reponer<ArrowUpRight size={15} /></Link>
    </header>
    {datos.alertas.length ? <ul>
      {datos.alertas.map((producto) => <li key={producto.codigo}>
        <div className="inicio-pedido-nombre"><strong>{producto.titulo}</strong><small>{producto.codigo}</small></div>
        <span className="tag tag-attention">{producto.stockFisico} de {producto.stockMinimo} mín.</span>
      </li>)}
    </ul> : <Vacio titulo="El inventario está por encima del mínimo" />}
  </section>;
}
