package br.com.autoshop.adapter.web.dto;

import br.com.autoshop.domain.model.ServiceOffering;

public record ServiceOfferingResponse(String name,
                                      String description,
                                      Double baseCost,
                                      Integer estimatedDurationMinutes,
                                      String category) {

    public static ServiceOfferingResponse from(ServiceOffering serviceOffering) {
        return new ServiceOfferingResponse(serviceOffering.getName(),
                serviceOffering.getDescription(),
                serviceOffering.getBaseCost(),
                serviceOffering.getEstimatedDurationMinutes(),
                serviceOffering.getCategory());
    }

}
