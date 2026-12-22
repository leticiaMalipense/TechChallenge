package br.com.autoshop.persistence.ServiceOffering;

import br.com.autoshop.domain.gateway.ServiceOfferingGateway;
import br.com.autoshop.domain.model.ServiceOffering;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;
import java.util.Optional;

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

        ServiceOfferingEntity serviceOfferingEntity = builderServiceOfferingEntity(serviceOffering).id(id).build();

        return toDomain(repository.save(serviceOfferingEntity));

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
                serviceOfferingEntity.getName(),
                serviceOfferingEntity.getDescription(),
                serviceOfferingEntity.getBaseCost(),
                serviceOfferingEntity.getEstimatedDurationMinutes(),
                serviceOfferingEntity.getCategory());
    }
}
