package com.universidad.motorlog_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "catalog_generations",
        uniqueConstraints = @UniqueConstraint(columnNames = {"model_id", "name"}))
@Getter
@Setter
@NoArgsConstructor
public class CatalogGeneration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "model_id")
    private CatalogModel model;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(name = "year_from", nullable = false)
    private Integer yearFrom;

    /** null = sigue en producción */
    @Column(name = "year_to")
    private Integer yearTo;
}
