package br.com.autoshop.adapter.web.dto;

public record ServiceOfferingRequest(String name,
                                     String description,
                                     Double baseCost,
                                     Integer estimatedDurationMinutes,
                                     String category) {
}
