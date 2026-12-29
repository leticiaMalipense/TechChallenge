package br.com.autoshop.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class ServiceOfferingDTO {
String name;
String description;
Double baseCost;
Integer estimatedDurationMinutes;
String category;

    public ServiceOfferingDTO() {

    }

}
