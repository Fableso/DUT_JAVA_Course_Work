package com.hrms.performance.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "metric_key_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MetricKeyResult {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "metric_id", nullable = false)
    private UUID metricId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
}
