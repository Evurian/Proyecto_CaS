"use client";
import { useEffect, useState } from "react";
import { api, mensaje } from "./api";

export function useRemote<T>(ruta: string | null) {
  const [datos, setDatos] = useState<T | null>(null);
  const [error, setError] = useState("");
  const [cargando, setCargando] = useState(Boolean(ruta));
  const [intento, setIntento] = useState(0);

  useEffect(() => {
    if (!ruta) return;
    const controller = new AbortController();
    setCargando(true);
    setError("");
    api<T>(ruta, { signal: controller.signal }).then(setDatos).catch((fallo) => {
      if (!controller.signal.aborted) setError(mensaje(fallo));
    }).finally(() => { if (!controller.signal.aborted) setCargando(false); });
    return () => controller.abort();
  }, [ruta, intento]);

  return { datos, error, cargando: Boolean(ruta) && cargando, recargar: () => setIntento((i) => i + 1) };
}
