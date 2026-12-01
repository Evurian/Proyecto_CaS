"use client";

import Image from "next/image";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { ChartNoAxesCombined, ChevronDown, ClipboardList, Eye, EyeOff, House, LibraryBig, LogOut,
  Menu, Package, PackagePlus, ShieldAlert, ShoppingBasket, X } from "lucide-react";
import { useEffect, useState, type FormEvent } from "react";
import { api, ErrorApi, fecha, hoy, json, mensaje, type Sesion } from "@/lib/api";
import logoPliego from "@/assets/pliego-logo.png";
import { Aviso, Cargando, Encabezado, Vacio } from "./ui";
import { Catalogo, NuevoPedido } from "./mostrador";
import { Pedidos } from "./pedidos";
import { Productos, Reposicion, Reportes } from "./administracion";
import { Inicio } from "./inicio";

const inicio = { href: "/inicio", texto: "Inicio", icono: House };
const navegacion = [
  { href: "/catalogo", texto: "Catálogo", icono: LibraryBig, admin: false },
  { href: "/pedidos/nuevo", texto: "Nuevo pedido", icono: ShoppingBasket, admin: false },
  { href: "/admin/pedidos", texto: "Pedidos", icono: ClipboardList, admin: true },
  { href: "/admin/productos", texto: "Productos", icono: Package, admin: true },
  { href: "/admin/reposicion", texto: "Reposición", icono: PackagePlus, admin: true },
  { href: "/admin/reportes", texto: "Reportes", icono: ChartNoAxesCombined, admin: true },
];

function Marca({ acceso = false }: { acceso?: boolean }) {
  return <span className="brand">
    <Image src={logoPliego} alt="" className="brand-logo" sizes={acceso ? "104px" : "64px"} loading="eager" />
    <span>Pliego<span className="brand-punto">.</span></span>
  </span>;
}

function Acceso({ entrar, aviso }: { entrar: (sesion: Sesion) => void; aviso: string }) {
  const [visible, setVisible] = useState(false);
  const [error, setError] = useState("");
  const [ocupado, setOcupado] = useState(false);

  async function login(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    setOcupado(true);
    setError("");
    const formulario = new FormData(evento.currentTarget);
    try {
      await api("/auth/login", { method: "POST", body: new URLSearchParams({
        username: String(formulario.get("username")).trim(), password: String(formulario.get("password")),
      }) });
      entrar(await api<Sesion>("/auth/sesion"));
    } catch (fallo) {
      setError(mensaje(fallo));
    } finally {
      setOcupado(false);
    }
  }

  return <main className="login">
    <section className="login-form-side">
      <div className="login-inner">
        <Marca acceso />
        <h1>Iniciar sesión</h1>
        <p className="muted">Accede a los pedidos y al inventario de la librería.</p>
        {(error || aviso) && <Aviso>{error || aviso}</Aviso>}
        <form onSubmit={login} className="form-stack">
          <label>Usuario<input name="username" autoComplete="username" placeholder="Nombre de usuario" required maxLength={50} /></label>
          <label>Contraseña
            <span className="password-field"><input name="password" type={visible ? "text" : "password"}
              autoComplete="current-password" placeholder="Tu contraseña" required maxLength={100} />
              <button className="icon-button" type="button" aria-label={visible ? "Ocultar contraseña" : "Mostrar contraseña"} onClick={() => setVisible(!visible)}>
                {visible ? <EyeOff size={18} /> : <Eye size={18} />}
              </button>
            </span>
          </label>
          <button className="button primary w-full" type="submit" data-testid="iniciar-sesion" disabled={ocupado}>{ocupado ? "Ingresando…" : "Ingresar"}</button>
        </form>
      </div>
    </section>
    <aside className="login-art" aria-hidden="true">
      <div className="cover-stack"><span /><span /><span /><span /></div>
      <span className="login-imprint">Librería y papelería</span>
    </aside>
  </main>;
}

export function Aplicacion() {
  const ruta = usePathname();
  const router = useRouter();
  const [sesion, setSesion] = useState<Sesion | null | undefined>(undefined);
  const [aviso, setAviso] = useState("");
  const [abierto, setAbierto] = useState(false);

  useEffect(() => {
    api<Sesion>("/auth/sesion").then(setSesion).catch((fallo) => {
      if (!(fallo instanceof ErrorApi && fallo.estado === 401)) setAviso(mensaje(fallo));
      setSesion(null);
    });
    function vencida() {
      setAviso("La sesión terminó. Ingresa de nuevo para continuar.");
      setSesion(null);
    }
    window.addEventListener("pliego:sesion-vencida", vencida);
    return () => window.removeEventListener("pliego:sesion-vencida", vencida);
  }, []);

  useEffect(() => {
    if (sesion === null && ruta !== "/login") router.replace("/login");
    if (sesion && ["/", "/login"].includes(ruta)) router.replace(inicio.href);
  }, [sesion, ruta, router]);

  useEffect(() => {
    if (!abierto) return;
    const cerrar = (evento: KeyboardEvent) => {
      if (evento.key === "Escape") {
        setAbierto(false);
        document.querySelector<HTMLButtonElement>('[aria-label="Abrir menú"]')?.focus();
      }
    };
    document.querySelector<HTMLButtonElement>('[aria-label="Cerrar menú"]')?.focus();
    window.addEventListener("keydown", cerrar);
    return () => window.removeEventListener("keydown", cerrar);
  }, [abierto]);

  async function salir() {
    try {
      await api("/auth/logout", json("POST"));
      setSesion(null);
      setAviso("");
      setAbierto(false);
    } catch (fallo) {
      setAviso(mensaje(fallo));
    }
  }

  if (sesion === undefined) return <main className="center-screen"><Cargando texto="Abriendo Pliego…" /></main>;
  if (sesion === null) return <Acceso aviso={aviso} entrar={(datos) => { setSesion(datos); setAviso(""); router.replace(inicio.href); }} />;

  const admin = sesion.rol === "ADMINISTRADOR";
  const activa = [inicio, ...navegacion].find((item) => item.href === ruta);
  const iniciales = sesion.nombre.split(" ").slice(0, 2).map((n) => n[0]).join("");
  let contenido;
  if (ruta.startsWith("/admin/") && !admin) contenido = <>
    <Encabezado titulo="Acceso restringido" detalle="Esta sección está reservada al rol Administrador." />
    <div className="panel empty"><ShieldAlert size={30} /><Link className="button primary" href="/catalogo">Volver al catálogo</Link></div>
  </>;
  else switch (ruta) {
    case "/inicio": contenido = <Inicio key={sesion.username} sesion={sesion} />; break;
    case "/catalogo": contenido = <Catalogo />; break;
    case "/pedidos/nuevo": contenido = <NuevoPedido />; break;
    case "/admin/pedidos": contenido = <Pedidos />; break;
    case "/admin/productos": contenido = <Productos />; break;
    case "/admin/reposicion": contenido = <Reposicion />; break;
    case "/admin/reportes": contenido = <Reportes />; break;
    case "/": case "/login": contenido = <Cargando />; break;
    default: contenido = <Vacio titulo="No encontramos esta página." />; break;
  }

  return <div className="app-shell">
    <a className="skip" href="#contenido">Ir al contenido</a>
    {abierto && <button className="nav-scrim" onClick={() => setAbierto(false)} aria-label="Cerrar navegación" />}
    <aside className={`sidebar ${abierto ? "visible" : ""}`} aria-label="Barra lateral">
      <div className="sidebar-brand"><Link href={inicio.href} aria-label="Pliego, inicio" onClick={() => setAbierto(false)}><Marca /></Link>
        <button type="button" className="icon-button mobile-only" aria-label="Cerrar menú" onClick={() => setAbierto(false)}><X size={20} /></button></div>
      <nav aria-label="Navegación principal">
        {enlace(inicio)}
        {admin && <><span className="nav-label">Administración</span>{navegacion.filter((item) => item.admin).map(enlace)}</>}
        <span className="nav-label">Mostrador</span>
        {navegacion.filter((item) => !item.admin).map(enlace)}
      </nav>
      <div className="sidebar-user">
        <span className="avatar">{iniciales}</span><div><strong>{sesion.nombre}</strong><small>{admin ? "Administración" : "Ventas"}</small></div>
        <button type="button" className="icon-button logout" data-testid="cerrar-sesion" onClick={salir} aria-label="Cerrar sesión" title="Cerrar sesión"><LogOut size={17} /></button>
      </div>
    </aside>
    <div className="workspace">
      <div className="topbar">
        <button type="button" className="icon-button mobile-only" onClick={() => setAbierto(true)} aria-expanded={abierto} aria-label="Abrir menú"><Menu size={22} /></button>
        <div className="breadcrumb"><span>Pliego</span><ChevronDown size={13} aria-hidden="true" /><strong>{activa?.texto ?? "Inicio"}</strong></div>
        <span className="top-date">{fecha(hoy() + "T12:00:00").split(",")[0]}</span>
      </div>
      <main className="main" id="contenido" tabIndex={-1}>
        {aviso && <Aviso>{aviso}</Aviso>}
        {contenido}
      </main>
    </div>
  </div>;

  function enlace(item: typeof inicio) {
    return <Link key={item.href} href={item.href} aria-current={ruta === item.href ? "page" : undefined} onClick={() => setAbierto(false)}>
      <item.icono size={18} strokeWidth={1.8} />{item.texto}
    </Link>;
  }
}
