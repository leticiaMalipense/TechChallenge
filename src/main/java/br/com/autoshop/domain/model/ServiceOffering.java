package br.com.autoshop.domain.model;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class ServiceOffering {

    private Long id;
    private String name;
    private String description;
    private Double baseCost;
    private Integer estimatedDurationMinutes;
    private String category;
    private Boolean active = Boolean.TRUE;
    private LocalDateTime creationDate = LocalDateTime.now();
    private LocalDateTime updateDate = LocalDateTime.now();

    public ServiceOffering(Long id, String name, String description, Double baseCost, Integer estimatedDurationMinutes, String category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.baseCost = baseCost;
        this.estimatedDurationMinutes = estimatedDurationMinutes;
        this.category = category;
    }

    public ServiceOffering(String name, String description, Double baseCost, Integer estimatedDurationMinutes, String category) {
        this.name = name;
        this.description = description;
        this.baseCost = baseCost;
        this.estimatedDurationMinutes = estimatedDurationMinutes;
        this.category = category;
    }
}
