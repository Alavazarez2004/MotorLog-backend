package com.universidad.motorlog_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "catalog_models",
        uniqueConstraints = @UniqueConstraint(columnNames = {"make_id", "name"}))
@Getter
@Setter
@NoArgsConstructor
public class CatalogModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "make_id")
    private CatalogMake make;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(name = "year_from", nullable = false)
    private Integer yearFrom;

    /** null = sigue en producción */
    @Column(name = "year_to")
    private Integer yearTo;

    @OneToMany(mappedBy = "model", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CatalogGeneration> generations = new ArrayList<>();
}
