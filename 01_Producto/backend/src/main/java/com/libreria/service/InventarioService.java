package com.libreria.service;

import com.libreria.dto.ApiModel.*;
import com.libreria.model.IngresoMercaderia;
import com.libreria.model.Producto;
import com.libreria.repository.IngresoRepository;
import com.libreria.repository.ProductoRepository;
import com.libreria.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventarioService {
    private final ProductoService productos;
    private final ProductoRepository catalogo;
    private final IngresoRepository ingresos;
    private final UsuarioRepository usuarios;
    private final Clock reloj;

    public InventarioService(ProductoService productos, ProductoRepository catalogo,
                             IngresoRepository ingresos, UsuarioRepository usuarios, Clock reloj) {
        this.productos = productos;
        this.catalogo = catalogo;
        this.ingresos = ingresos;
        this.usuarios = usuarios;
        this.reloj = reloj;
    }

    public void validarDisponibilidad(Producto producto, int cantidad) {
        if (cantidad <= 0) throw ReglaNegocio.invalida("CANTIDAD", "La cantidad debe ser positiva.");
        var stock = ProductoService.vendible(producto);
        if (cantidad > stock) {
            throw ReglaNegocio.conflicto("STOCK_INSUFICIENTE",
                    producto.getTitulo() + " tiene " + stock + " unidades vendibles. Solicitaste " + cantidad + ".");
        }
    }

    void incrementar(Producto producto, int cantidad) {
        try {
            producto.incrementar(cantidad);
        } catch (ArithmeticException error) {
            throw ReglaNegocio.conflicto("STOCK_MAXIMO", "La cantidad supera el límite del inventario.");
        }
    }

    @Transactional
    public IngresoVista reponer(IngresoNuevo datos, String operador) {
        if (datos.cantidad() <= 0 || datos.costoUnitario().compareTo(BigDecimal.ZERO) <= 0) {
            throw ReglaNegocio.invalida("INGRESO_INVALIDO", "La cantidad y el costo unitario deben ser positivos.");
        }
        var producto = productos.bloquear(datos.productoId());
        if (!producto.isActivo()) {
            throw ReglaNegocio.conflicto("PRODUCTO_INACTIVO", "Selecciona un producto activo.");
        }
        var administrador = usuarios.findByUsername(operador).orElseThrow();
        incrementar(producto, datos.cantidad());
        return vista(ingresos.save(new IngresoMercaderia(LocalDateTime.now(reloj), datos.proveedor().strip(),
                producto, datos.cantidad(), datos.costoUnitario(), administrador)));
    }

    @Transactional(readOnly = true)
    public Pagina<IngresoVista> historial(int pagina, int limite) {
        return Pagina.desde(ingresos.findAll(PageRequest.of(pagina, limite, Sort.by(Sort.Direction.DESC, "id")))
                .map(InventarioService::vista));
    }

    @Transactional(readOnly = true)
    public List<ProductoVista> bajoMinimo() {
        return catalogo.bajoMinimo().stream().map(ProductoService::vista).toList();
    }

    private static IngresoVista vista(IngresoMercaderia ingreso) {
        var producto = ingreso.getProducto();
        return new IngresoVista(ingreso.getId(), ingreso.getFechaIngreso(), producto.getId(), producto.getTitulo(),
                ingreso.getProveedor(), ingreso.getCantidad(), ingreso.getCostoUnitario(), ingreso.getCostoTotal(),
                ingreso.getAdministrador().getNombreCompleto());
    }
}
