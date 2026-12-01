package com.libreria.repository;

import com.libreria.model.EstadoPedido;
import com.libreria.model.Pedido;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pedido p where p.id = :id")
    Optional<Pedido> bloquear(@Param("id") Long id);

    @EntityGraph(attributePaths = {"registradoPor", "administrador", "detalles.producto"})
    @Query("select p from Pedido p where p.id = :id")
    Optional<Pedido> conDetalle(@Param("id") Long id);

    @EntityGraph(attributePaths = {"registradoPor"})
    Page<Pedido> findByEstado(EstadoPedido estado, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"registradoPor"})
    Page<Pedido> findAll(Pageable pageable);

    interface ConteoEstado {
        EstadoPedido getEstado();
        long getCantidad();
    }

    @Query("select p.estado as estado, count(p) as cantidad from Pedido p group by p.estado")
    List<ConteoEstado> contarEstados();

    interface ActividadAgrupada extends ConteoEstado {
        LocalDate getFecha();
        BigDecimal getImporte();
    }

    String PEDIDOS_EN_PERIODO = """
        from Pedido p
        where p.fechaRegistro >= :desde and p.fechaRegistro < :hasta
          and (:operador is null or p.registradoPor.username = :operador)
        """;

    @Query("select cast(p.fechaRegistro as LocalDate) as fecha, p.estado as estado, "
           + "count(p) as cantidad, sum(p.total) as importe " + PEDIDOS_EN_PERIODO
           + "group by cast(p.fechaRegistro as LocalDate), p.estado")
    List<ActividadAgrupada> resumirActividad(LocalDateTime desde, LocalDateTime hasta, String operador);

    @EntityGraph(attributePaths = {"registradoPor"})
    @Query("select p " + PEDIDOS_EN_PERIODO + "order by p.fechaRegistro desc, p.id desc")
    List<Pedido> recientes(LocalDateTime desde, LocalDateTime hasta, String operador, Pageable limite);
}
