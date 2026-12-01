package com.libreria.repository;

import com.libreria.model.DetallePedido;
import com.libreria.model.EstadoPedido;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DetalleRepository extends JpaRepository<DetallePedido, Long> {
    @Query("""
        select d from DetallePedido d join fetch d.pedido p join fetch d.producto q
        where p.fechaRegistro >= :desde and p.fechaRegistro < :hasta
          and (:producto is null or q.id = :producto)
          and (:estado is null or p.estado = :estado)
        order by p.id, d.id
        """)
    List<DetallePedido> lineasReporte(@Param("desde") LocalDateTime desde,
                                     @Param("hasta") LocalDateTime hasta,
                                     @Param("producto") Long producto,
                                     @Param("estado") EstadoPedido estado);
}
