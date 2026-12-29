package br.com.autoshop.application;

import br.com.autoshop.adapter.web.dto.ServiceOfferingRequest;
import br.com.autoshop.domain.gateway.ServiceOfferingGateway;
import br.com.autoshop.domain.model.ServiceOffering;
import br.com.autoshop.exception.RequestInvalidException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class ServiceOfferingUseCases {

    public static final String BASE_COST_IS_INVALID = "BaseCost must be a positive number";
    public static final String ESTIMATED_DURATION_IS_INVALID = "EstimatedDurationMinutes must be a positive integer";

    @Autowired
    ServiceOfferingGateway gateway;

    public ServiceOffering createServiceOffering(ServiceOfferingRequest serviceOfferingRequest){

        gateway.getByName(serviceOfferingRequest.name()).ifPresent(existent -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        });

        ServiceOffering serviceOffering = new ServiceOffering(null, serviceOfferingRequest.name(),
                serviceOfferingRequest.description(),
                serviceOfferingRequest.baseCost(),
                serviceOfferingRequest.estimatedDurationMinutes(),
                serviceOfferingRequest.category());

        return gateway.save(serviceOffering);

    }

    public ServiceOffering findServiceOfferingById(Long id) {

        Optional<ServiceOffering> serviceOffering = gateway.getById(id);

        if (serviceOffering.isEmpty())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        return serviceOffering.get();

    }

    public Page<ServiceOffering> getAll(Pageable pageable) {

        return gateway.getAll(pageable);

    }

    public ServiceOffering updateServiceOffering(Long id, ServiceOfferingRequest serviceOfferingRequest){

        Optional<ServiceOffering> serviceOffering = gateway.getById(id);

        if (serviceOffering.isEmpty())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        ServiceOffering serviceOfferingUpdated = new ServiceOffering(id,
                serviceOfferingRequest.name(),
                serviceOfferingRequest.description(),
                serviceOfferingRequest.baseCost(),
                serviceOfferingRequest.estimatedDurationMinutes(),
                serviceOfferingRequest.category());

        return gateway.update(id, serviceOfferingUpdated);
    }

    public void patchServiceOffering(Long id,  Map<String, Object> fields){

        Optional<ServiceOffering> serviceOfferingOptional = gateway.getById(id);

        AtomicBoolean isDifferent = new AtomicBoolean(false);
        if (serviceOfferingOptional.isEmpty())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        {
            ServiceOffering serviceOffering = serviceOfferingOptional.get();

            fields.forEach((key, value) -> {
                if (Objects.nonNull(value)) {
                    String converted = String.valueOf(value);

                    switch (key) {
                        case "name" -> {
                            serviceOffering.setName(converted);
                            isDifferent.set(true);
                        }
                        case "description" -> {
                            serviceOffering.setDescription(converted);
                            isDifferent.set(true);
                        }
                        case "category" -> {
                            serviceOffering.setCategory(converted);
                            isDifferent.set(true);
                        }
                        case "baseCost" -> {
                            double baseCost;
                            try {
                                baseCost = Double.parseDouble(converted);
                            } catch (NumberFormatException e) {
                                throw new RequestInvalidException(BASE_COST_IS_INVALID);
                            }
                            if (baseCost <= 0) {
                                throw new RequestInvalidException(BASE_COST_IS_INVALID);
                            }
                            serviceOffering.setBaseCost(baseCost);
                            isDifferent.set(true);
                        }
                        case "estimatedDurationMinutes" -> {
                            int duration;
                            try {
                                duration = Integer.parseInt(converted);
                            } catch (NumberFormatException e) {
                                throw new RequestInvalidException(ESTIMATED_DURATION_IS_INVALID);
                            }
                            if (duration <= 0) {
                                throw new RequestInvalidException(ESTIMATED_DURATION_IS_INVALID);
                            }
                            serviceOffering.setEstimatedDurationMinutes(duration);
                            isDifferent.set(true);
                        }
                        default -> throw new RequestInvalidException("Unsupported service offering field: " + key);
                    }
                }
            });

            if (isDifferent.get()) {
                serviceOffering.setId(id);
                serviceOffering.setUpdateDate(LocalDateTime.now());
                gateway.update(id, serviceOffering);
            }
        }

    }

    public void deleteServiceOffering(Long id) {
        if (!gateway.isServiceOfferingExistById(id))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        gateway.deleteById(id);
    }




}
