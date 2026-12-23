package br.com.autoshop.adapter.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ServiceOfferingRequest(@NotBlank String name,
                                     @NotBlank String description,
                                     @NotNull @Positive Double baseCost,
                                     @NotNull @Positive Integer estimatedDurationMinutes,
                                     @NotBlank String category) {
}
