package com.universidad.motorlog_backend.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.universidad.motorlog_backend.model.CatalogMake;
import com.universidad.motorlog_backend.model.CatalogModel;
import com.universidad.motorlog_backend.model.CatalogType;

import java.util.List;
import java.util.Optional;

public interface CatalogModelRepository extends JpaRepository<CatalogModel, Long> {

    @Query("""
            select m.name from CatalogModel m
            where m.make = :make and m.name like concat('%', :q, '%')
            order by case when m.name like concat(:q, '%') then 0 else 1 end, m.name
            """)
    List<String> search(@Param("make") CatalogMake make, @Param("q") String q);

    Optional<CatalogModel> findByMakeAndNameIgnoreCase(CatalogMake make, String name);

    /** Búsqueda libre sobre "marca modelo". */
    @Query("""
            select m from CatalogModel m join fetch m.make mk
            where mk.type = :type and concat(mk.name, ' ', m.name) like concat('%', :q, '%')
            order by case when concat(mk.name, ' ', m.name) like concat(:q, '%') then 0 else 1 end,
                     mk.name, m.name
            """)
    List<CatalogModel> searchAll(@Param("type") CatalogType type, @Param("q") String q, Pageable pageable);
}
