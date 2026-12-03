package com.universidad.motorlog_backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "maintenance_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaintenanceLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(nullable = false)
    private String category; // PREVENTIVO, CORRECTIVO, MODIFICACION

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private Integer mileage;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "part_numbers", columnDefinition = "TEXT")
    private String partNumbers;

    @Column(columnDefinition = "TEXT")
    private String compatibility;

    private String provider;

    @Column(name = "mechanic_name")
    private String mechanicName;

    @Column(name = "mechanic_rating")
    private Integer mechanicRating;

    @Column(name = "wiring_details", columnDefinition = "TEXT")
    private String wiringDetails;

    private Double cost;

    @Column(nullable = false)
    private LocalDate date;

    @ElementCollection
    @CollectionTable(name = "maintenance_log_evidences", joinColumns = @JoinColumn(name = "log_id"))
    @Column(name = "evidence_url")
    @Builder.Default
    private List<String> evidenceUrls = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}