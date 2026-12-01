package com.libreria.dto;

import com.libreria.model.EstadoPedido;
import com.libreria.model.Rol;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;

public final class ApiModel {
    private ApiModel() {}

    public record UsuarioVista(String username, String nombre, Rol rol) {}
    public record CsrfVista(String headerName, String token) {}
    public record ErrorVista(String codigo, String mensaje, Map<String, String> campos) {}

    public record Pagina<T>(List<T> items, int pagina, int paginas, long total) {
        public static <T> Pagina<T> desde(Page<T> origen) {
            return new Pagina<>(origen.getContent(), origen.getNumber(), origen.getTotalPages(), origen.getTotalElements());
        }
    }

    public record NuevoProducto(
        @NotBlank @Size(max = 30) String codigo,
        @NotBlank @Size(max = 150) String titulo,
        @Size(max = 100) String autor,
        @Size(max = 100) String editorial,
        @NotBlank @Size(max = 50) String categoria,
        @NotNull @DecimalMin("0") @Digits(integer = 10, fraction = 2) BigDecimal precio,
        @NotNull @Min(0) Integer stockInicial,
        @NotNull @Min(0) Integer stockMinimo
    ) {}

    public record EditarProducto(
        @NotBlank @Size(max = 30) String codigo,
        @NotBlank @Size(max = 150) String titulo,
        @Size(max = 100) String autor,
        @Size(max = 100) String editorial,
        @NotBlank @Size(max = 50) String categoria,
        @NotNull @DecimalMin("0") @Digits(integer = 10, fraction = 2) BigDecimal precio,
        @NotNull @Min(0) Integer stockMinimo
    ) {}

    public record ProductoVista(Long id, String codigo, String titulo, String autor, String editorial,
                                String categoria, BigDecimal precio, int stockFisico,
                                int stockMinimo, int stockVendible, boolean activo) {}
    public record OpcionProducto(Long id, String codigo, String titulo) {}

    public record LineaNueva(@NotNull @Positive Long productoId, @NotNull @Positive Integer cantidad) {}
    public record PedidoNuevo(@NotEmpty @Size(max = 100) List<@NotNull @Valid LineaNueva> items) {}
    public record Rechazo(@NotBlank @Size(max = 255) String motivo) {}

    public record LineaVista(Long productoId, String codigo, String titulo, int cantidad,
                             BigDecimal precioUnitario, BigDecimal subtotal) {}
    public record PedidoVista(Long id, LocalDateTime fechaRegistro, LocalDateTime fechaConfirmacion,
                              LocalDateTime fechaActualizacion, EstadoPedido estado, String registradoPor,
                              String administrador, String motivoRechazo, BigDecimal total, List<LineaVista> items) {}
    public record PedidoFila(Long id, LocalDateTime fechaRegistro, EstadoPedido estado,
                              String registradoPor, BigDecimal total) {}
    public record Bandeja(Pagina<PedidoFila> pedidos, Map<EstadoPedido, Long> porEstado) {}
    public record ActividadDia(LocalDate fecha, Map<EstadoPedido, Long> porEstado) {}
    public record AlertaInicio(String codigo, String titulo, int stockFisico, int stockMinimo) {}
    public record AdministracionInicio(BigDecimal totalVendido, long totalAlertas, List<AlertaInicio> alertas) {}
    public record ResumenInicio(List<ActividadDia> actividad, Map<EstadoPedido, Long> porEstado,
                               List<PedidoFila> recientes, AdministracionInicio administracion) {}

    public record IngresoNuevo(@NotNull @Positive Long productoId, @NotBlank @Size(max = 100) String proveedor,
                               @NotNull @Positive Integer cantidad,
                               @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal costoUnitario) {}
    public record IngresoVista(Long id, LocalDateTime fecha, Long productoId, String titulo, String proveedor,
                               int cantidad, BigDecimal costoUnitario, BigDecimal costoTotal, String administrador) {}

    public record VentaProducto(Long productoId, String codigo, String titulo, long unidades, BigDecimal importe) {}
    public record Reporte(BigDecimal totalVendido, long unidadesVendidas, long pedidosDeVenta,
                          Map<EstadoPedido, Long> porEstado, List<VentaProducto> productos,
                          List<ProductoVista> bajoMinimo) {}
}
