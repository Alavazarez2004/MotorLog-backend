package com.universidad.motorlog_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.universidad.motorlog_backend.model.CatalogGeneration;
import com.universidad.motorlog_backend.model.CatalogModel;

import java.util.List;
import java.util.Optional;

public interface CatalogGenerationRepository extends JpaRepository<CatalogGeneration, Long> {

    List<CatalogGeneration> findByModelOrderByYearFromAsc(CatalogModel model);

    Optional<CatalogGeneration> findByModelAndNameIgnoreCase(CatalogModel model, String name);
}
