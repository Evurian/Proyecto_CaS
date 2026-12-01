export type Rol = "ADMINISTRADOR" | "VENDEDOR";
export type Estado = "REGISTRADO" | "CONFIRMADO" | "ENTREGADO" | "RECHAZADO" | "ANULADO";

export const estados: Estado[] = ["REGISTRADO", "CONFIRMADO", "ENTREGADO", "RECHAZADO", "ANULADO"];
export const etiquetas: Record<Estado, string> = {
  REGISTRADO: "Registrado", CONFIRMADO: "Confirmado", ENTREGADO: "Entregado",
  RECHAZADO: "Rechazado", ANULADO: "Anulado",
};

export type Sesion = { username: string; nombre: string; rol: Rol };
export type Pagina<T> = { items: T[]; pagina: number; paginas: number; total: number };
export type Producto = {
  id: number; codigo: string; titulo: string; autor: string | null; editorial: string | null;
  categoria: string; precio: number; stockFisico: number; stockMinimo: number; stockVendible: number; activo: boolean;
};
export type OpcionProducto = Pick<Producto, "id" | "codigo" | "titulo">;
export type PedidoFila = {
  id: number; fechaRegistro: string; estado: Estado; registradoPor: string; total: number;
};
export type LineaPedido = {
  productoId: number; codigo: string; titulo: string; cantidad: number; precioUnitario: number; subtotal: number;
};
export type Pedido = PedidoFila & {
  fechaConfirmacion: string | null; fechaActualizacion: string; administrador: string | null;
  motivoRechazo: string | null; items: LineaPedido[];
};
export type Bandeja = { pedidos: Pagina<PedidoFila>; porEstado: Partial<Record<Estado, number>> };
export type Ingreso = {
  id: number; fecha: string; productoId: number; titulo: string; proveedor: string; cantidad: number;
  costoUnitario: number; costoTotal: number; administrador: string;
};
export type Reporte = {
  totalVendido: number; unidadesVendidas: number; pedidosDeVenta: number;
  porEstado: Partial<Record<Estado, number>>;
  productos: { productoId: number; codigo: string; titulo: string; unidades: number; importe: number }[];
  bajoMinimo: Producto[];
};
export type ConteoEstados = Partial<Record<Estado, number>>;
export type ActividadDia = { fecha: string; porEstado: ConteoEstados };
export type ResumenInicio = {
  actividad: ActividadDia[];
  porEstado: ConteoEstados;
  recientes: PedidoFila[];
  administracion: {
    totalVendido: number;
    totalAlertas: number;
    alertas: Pick<Producto, "codigo" | "titulo" | "stockFisico" | "stockMinimo">[];
  } | null;
};

export class ErrorApi extends Error {
  constructor(public estado: number, mensaje: string, public campos: Record<string, string> = {}) {
    super(mensaje);
  }
}

export async function api<T>(ruta: string, opciones: RequestInit = {}): Promise<T> {
  const headers = new Headers(opciones.headers);
  headers.set("Accept", "application/json");
  if (opciones.method && !["GET", "HEAD"].includes(opciones.method)) {
    const csrf = await api<{ headerName: string; token: string }>("/auth/csrf");
    headers.set(csrf.headerName, csrf.token);
  }
  let response: Response;
  try {
    response = await fetch(`/api${ruta}`, { ...opciones, headers, cache: "no-store", credentials: "same-origin" });
  } catch (error) {
    if (opciones.signal?.aborted) throw error;
    throw new ErrorApi(0, "No se pudo conectar con el servidor. Intenta nuevamente.");
  }
  if (!response.ok) {
    const body = await response.json().catch(() => null);
    if (response.status === 401 && ruta !== "/auth/sesion" && ruta !== "/auth/login") {
      window.dispatchEvent(new Event("pliego:sesion-vencida"));
    }
    throw new ErrorApi(response.status, body?.mensaje ?? "El servidor no pudo completar la operación.", body?.campos);
  }
  return response.status === 204 ? undefined as T : await response.json();
}

export function json(method: string, body?: unknown): RequestInit {
  return body === undefined ? { method } : {
    method, headers: { "Content-Type": "application/json" }, body: JSON.stringify(body),
  };
}

export function mensaje(error: unknown): string {
  return error instanceof Error ? error.message : "Ocurrió un problema al completar la operación.";
}

const moneda = new Intl.NumberFormat("es-PE", { style: "currency", currency: "PEN" });
const fechaHora = new Intl.DateTimeFormat("es-PE", { dateStyle: "medium", timeStyle: "short", timeZone: "America/Lima" });
const diaLocal = new Intl.DateTimeFormat("sv-SE", { dateStyle: "short", timeZone: "America/Lima" });

export function soles(monto: number) { return moneda.format(monto); }
export function fecha(valor: string) { return fechaHora.format(new Date(valor + "-05:00")); }
export function hoy() { return diaLocal.format(new Date()); }
export function mesActual() { return hoy().slice(0, 7) + "-01"; }
export function numeroPedido(id: number) { return "#" + String(id).padStart(4, "0"); }

export function parametros(valores: Record<string, string | number | undefined>): string {
  const consulta = new URLSearchParams();
  for (const [clave, valor] of Object.entries(valores)) {
    if (valor !== undefined && valor !== "") consulta.set(clave, String(valor));
  }
  return consulta.toString();
}
