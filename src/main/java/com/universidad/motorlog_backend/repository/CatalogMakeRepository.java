package com.universidad.motorlog_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.universidad.motorlog_backend.model.CatalogMake;
import com.universidad.motorlog_backend.model.CatalogType;

import java.util.List;
import java.util.Optional;

public interface CatalogMakeRepository extends JpaRepository<CatalogMake, Long> {

    /** Las que empiezan con q salen primero, luego las que lo contienen. q vacío = todas. */
    @Query("""
            select m.name from CatalogMake m
            where m.type = :type and m.name like concat('%', :q, '%')
            order by case when m.name like concat(:q, '%') then 0 else 1 end, m.name
            """)
    List<String> search(@Param("type") CatalogType type, @Param("q") String q);

    Optional<CatalogMake> findByTypeAndNameIgnoreCase(CatalogType type, String name);
}
