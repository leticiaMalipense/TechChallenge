package br.com.autoshop.persistence.ServiceOffering;

import br.com.autoshop.domain.gateway.ServiceOfferingGateway;
import br.com.autoshop.domain.model.ServiceOffering;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

import java.util.Optional;

@Component
public class ServiceOfferingGatewayImpl implements ServiceOfferingGateway {

    @Autowired
    ServiceOfferingRepository repository;

    @Override
    public Optional<ServiceOffering> getById(Long id) {
        return repository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public Optional<ServiceOffering> getByName(String name) {
        return repository.findByName(name)
                .map(this::toDomain);
    }

    @Override
    public ServiceOffering save(ServiceOffering serviceOffering) {

        ServiceOfferingEntity serviceOfferingEntity = builderServiceOfferingEntity(serviceOffering).build();

        return toDomain(repository.save(serviceOfferingEntity));

    }

    @Override
    public ServiceOffering update(Long id, ServiceOffering serviceOffering) {

        ServiceOfferingEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        entity.setName(serviceOffering.getName());
        entity.setDescription(serviceOffering.getDescription());
        entity.setBaseCost(serviceOffering.getBaseCost());
        entity.setEstimatedDurationMinutes(serviceOffering.getEstimatedDurationMinutes());
        entity.setCategory(serviceOffering.getCategory());
        entity.setUpdateDate(LocalDateTime.now());

        return toDomain(repository.save(entity));

    }

    @Override
    public void deleteById(Long id) { repository.updateActiveById(Boolean.FALSE, id); }

    @Override
    public boolean isServiceOfferingExistById(Long id) {
        return repository.existsById(id);
    }

    @Override
    public Page<ServiceOffering> getAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(this::toDomain);
    }

    public ServiceOfferingEntity.ServiceOfferingEntityBuilder builderServiceOfferingEntity(ServiceOffering serviceOffering) {
        return ServiceOfferingEntity.builder()
                .name(serviceOffering.getName())
                .description(serviceOffering.getDescription())
                .baseCost(serviceOffering.getBaseCost())
                .estimatedDurationMinutes(serviceOffering.getEstimatedDurationMinutes())
                .category(serviceOffering.getCategory());
    }

    public ServiceOffering toDomain(ServiceOfferingEntity serviceOfferingEntity) {
        return new ServiceOffering(
                serviceOfferingEntity.getId(),
                serviceOfferingEntity.getName(),
                serviceOfferingEntity.getDescription(),
                serviceOfferingEntity.getBaseCost(),
                serviceOfferingEntity.getEstimatedDurationMinutes(),
                serviceOfferingEntity.getCategory());
    }
}
