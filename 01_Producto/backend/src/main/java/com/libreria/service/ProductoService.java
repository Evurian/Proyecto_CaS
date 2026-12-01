package com.libreria.service;

import com.libreria.dto.ApiModel.*;
import com.libreria.model.Producto;
import com.libreria.repository.ProductoRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductoService {
    private final ProductoRepository productos;

    public ProductoService(ProductoRepository productos) {
        this.productos = productos;
    }

    public static int vendible(Producto producto) {
        return Math.max(0, producto.getStockFisico() - producto.getStockMinimo());
    }

    public static ProductoVista vista(Producto producto) {
        return new ProductoVista(producto.getId(), producto.getCodigo(), producto.getTitulo(), producto.getAutor(),
                producto.getEditorial(), producto.getCategoria(), producto.getPrecio(), producto.getStockFisico(),
                producto.getStockMinimo(), vendible(producto), producto.isActivo());
    }

    @Transactional(readOnly = true)
    public Pagina<ProductoVista> buscar(String q, String categoria, boolean incluirBajas, int pagina, int limite) {
        var orden = Sort.by("titulo", "id");
        var resultados = productos.buscar(normalizarBusqueda(q), normalizarBusqueda(categoria), incluirBajas,
                PageRequest.of(pagina, limite, orden));
        return Pagina.desde(resultados.map(ProductoService::vista));
    }

    @Transactional(readOnly = true)
    public List<String> categorias() {
        return productos.categoriasActivas();
    }

    @Transactional(readOnly = true)
    public List<OpcionProducto> opciones(boolean incluirBajas) {
        return productos.findAll(Sort.by("titulo", "id")).stream()
                .filter(p -> incluirBajas || p.isActivo())
                .map(p -> new OpcionProducto(p.getId(), p.getCodigo(), p.getTitulo()))
                .toList();
    }

    @Transactional
    public ProductoVista crear(NuevoProducto datos) {
        var codigo = codigo(datos.codigo());
        if (productos.existsByCodigo(codigo)) throw codigoDuplicado();
        return vista(productos.save(new Producto(codigo, datos.titulo().strip(), opcional(datos.autor()),
                opcional(datos.editorial()), datos.categoria().strip(), datos.precio(),
                datos.stockInicial(), datos.stockMinimo())));
    }

    @Transactional
    public ProductoVista editar(long id, EditarProducto datos) {
        var producto = bloquear(id);
        var codigo = codigo(datos.codigo());
        if (productos.existsByCodigoAndIdNot(codigo, id)) throw codigoDuplicado();
        producto.actualizar(codigo, datos.titulo().strip(), opcional(datos.autor()), opcional(datos.editorial()),
                datos.categoria().strip(), datos.precio(), datos.stockMinimo());
        return vista(producto);
    }

    @Transactional
    public void darDeBaja(long id) {
        bloquear(id).darDeBaja();
    }

    Producto bloquear(long id) {
        return productos.bloquear(id).orElseThrow(() -> ReglaNegocio.ausente("El producto no existe."));
    }

    private static String codigo(String valor) {
        return valor.strip().toUpperCase(Locale.ROOT);
    }

    private static String normalizarBusqueda(String valor) {
        return valor.strip().toLowerCase(Locale.ROOT);
    }

    private static String opcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.strip();
    }

    private static ReglaNegocio codigoDuplicado() {
        return ReglaNegocio.conflicto("CODIGO_DUPLICADO", "Ya existe un producto con ese ISBN o código.");
    }
}
