package com.libreria.repository;

import com.libreria.model.IngresoMercaderia;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IngresoRepository extends JpaRepository<IngresoMercaderia, Long> {
    @Override
    @EntityGraph(attributePaths = {"producto", "administrador"})
    Page<IngresoMercaderia> findAll(Pageable pageable);
}
