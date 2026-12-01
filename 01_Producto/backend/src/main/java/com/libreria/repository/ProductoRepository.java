package com.libreria.repository;

import com.libreria.model.Producto;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    boolean existsByCodigo(String codigo);
    boolean existsByCodigoAndIdNot(String codigo, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.id = :id")
    Optional<Producto> bloquear(@Param("id") Long id);

    @Query("""
        select p from Producto p
        where (:incluirBajas = true or p.activo = true)
          and (:categoria = '' or lower(p.categoria) = :categoria)
          and (:q = '' or locate(:q, lower(p.titulo)) > 0 or locate(:q, lower(p.autor)) > 0
              or locate(:q, lower(p.codigo)) > 0 or locate(:q, lower(p.categoria)) > 0)
        """)
    Page<Producto> buscar(@Param("q") String q, @Param("categoria") String categoria,
                          @Param("incluirBajas") boolean incluirBajas, Pageable pageable);

    @Query("select distinct p.categoria from Producto p where p.activo = true order by p.categoria")
    List<String> categoriasActivas();

    String PRODUCTOS_BAJO_MINIMO = "from Producto p where p.activo = true and p.stockFisico <= p.stockMinimo";

    @Query("select p " + PRODUCTOS_BAJO_MINIMO + " order by p.titulo")
    List<Producto> bajoMinimo();

    @Query("select p " + PRODUCTOS_BAJO_MINIMO + " order by p.stockFisico - p.stockMinimo, p.titulo, p.id")
    List<Producto> primerasAlertas(Pageable limite);

    @Query("select count(p) " + PRODUCTOS_BAJO_MINIMO)
    long contarAlertas();
}
