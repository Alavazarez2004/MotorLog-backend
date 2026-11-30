package com.universidad.motorlog_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "catalog_makes",
        uniqueConstraints = @UniqueConstraint(columnNames = {"name", "type"}))
@Getter
@Setter
@NoArgsConstructor
public class CatalogMake {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CatalogType type;

    @OneToMany(mappedBy = "make", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CatalogModel> models = new ArrayList<>();
}
