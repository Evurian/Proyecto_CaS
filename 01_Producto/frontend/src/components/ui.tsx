"use client";

import { AlertCircle, ArrowLeft, ArrowRight, CheckCircle2, Inbox, LoaderCircle, Search, X } from "lucide-react";
import { useEffect, useId, useRef, type ReactNode } from "react";
import { etiquetas, type Estado, type Pagina } from "@/lib/api";

export function Encabezado({ titulo, detalle, accion }: { titulo: string; detalle: string; accion?: ReactNode }) {
  return <header className="page-heading">
    <div><h1>{titulo}</h1><p>{detalle}</p></div>{accion}
  </header>;
}

export function Aviso({ children, tipo = "error" }: { children: ReactNode; tipo?: "error" | "exito" }) {
  const Icono = tipo === "exito" ? CheckCircle2 : AlertCircle;
  return <div className={`notice ${tipo}`} role={tipo === "error" ? "alert" : "status"}><Icono size={18} /><span>{children}</span></div>;
}

export function Cargando({ texto = "Cargando…" }: { texto?: string }) {
  return <div className="empty" role="status"><LoaderCircle className="spinner" size={20} /> {texto}</div>;
}

export function Vacio({ titulo, detalle }: { titulo: string; detalle?: string }) {
  return <div className="empty"><Inbox size={24} /><strong>{titulo}</strong>{detalle && <span>{detalle}</span>}</div>;
}

export function EstadoTag({ estado }: { estado: Estado }) {
  return <span className={`tag tag-${estado.toLowerCase()}`}><span className="tag-dot" />{etiquetas[estado]}</span>;
}

export function Stock({ cantidad, bajo }: { cantidad: number; bajo?: boolean }) {
  return <span className={`tag ${bajo || cantidad === 0 ? "tag-attention" : "tag-stock"}`}>
    <span className="tag-dot" />{cantidad} disp.
  </span>;
}

export function Buscar({ valor, cambiar, placeholder = "Buscar por título, autor o código" }: {
  valor: string; cambiar: (value: string) => void; placeholder?: string;
}) {
  return <div className="search">
    <Search size={17} aria-hidden="true" />
    <input aria-label="Buscar productos" data-testid="buscar" value={valor} maxLength={150}
      onChange={(e) => cambiar(e.target.value)} placeholder={placeholder} />
    {valor && <button type="button" className="icon-button" onClick={() => cambiar("")} aria-label="Limpiar búsqueda"><X size={15} /></button>}
  </div>;
}

export function Paginador<T>({ pagina, cambiar, singular, plural }: {
  pagina: Pagina<T>; cambiar: (n: number) => void; singular: string; plural: string;
}) {
  return <div className="pagination">
    <span>{pagina.total} {pagina.total === 1 ? singular : plural}</span>
    {pagina.paginas > 1 && <div className="flex items-center gap-2">
      <button type="button" className="icon-button line" onClick={() => cambiar(pagina.pagina - 1)} disabled={pagina.pagina === 0} aria-label="Página anterior"><ArrowLeft size={16} /></button>
      <span>{pagina.pagina + 1} de {pagina.paginas}</span>
      <button type="button" className="icon-button line" onClick={() => cambiar(pagina.pagina + 1)} disabled={pagina.pagina + 1 >= pagina.paginas} aria-label="Página siguiente"><ArrowRight size={16} /></button>
    </div>}
  </div>;
}

export function Dialogo({ titulo, cerrar, children, amplio, ocupado }: {
  titulo: string; cerrar: () => void; children: ReactNode; amplio?: boolean; ocupado?: boolean;
}) {
  const ref = useRef<HTMLDialogElement>(null);
  const id = useId();

  useEffect(() => {
    const elemento = ref.current;
    elemento?.showModal();
    return () => elemento?.close();
  }, []);

  return <dialog ref={ref} aria-labelledby={id} className={amplio ? "dialog wide" : "dialog"}
    onCancel={(e) => { e.preventDefault(); if (!ocupado) cerrar(); }}>
    <div className="dialog-head"><h2 id={id}>{titulo}</h2>
      <button type="button" className="icon-button" onClick={cerrar} disabled={ocupado} aria-label="Cerrar diálogo"><X size={20} /></button></div>
    {children}
  </dialog>;
}
