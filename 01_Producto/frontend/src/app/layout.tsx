import type { Metadata } from "next";
import { GeistSans } from "geist/font/sans";
import "./globals.css";
import "./inicio.css";

export const metadata: Metadata = {
  title: "Pliego · Librería y papelería",
  description: "Pedidos, catálogo e inventario de librería.",
};

export default function Layout({ children }: Readonly<{ children: React.ReactNode }>) {
  return <html lang="es-PE" className={GeistSans.variable}><body>{children}</body></html>;
}
