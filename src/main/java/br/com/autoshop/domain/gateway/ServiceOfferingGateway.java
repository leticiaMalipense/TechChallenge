package br.com.autoshop.domain.gateway;

import br.com.autoshop.domain.model.ServiceOffering;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

public interface ServiceOfferingGateway {
    Optional<ServiceOffering> getById(Long id);
    Optional<ServiceOffering> getByName(String name);
    Page<ServiceOffering> getAll(Pageable pageable);
    ServiceOffering save(ServiceOffering serviceOffering);
    ServiceOffering update(Long id, ServiceOffering serviceOffering);
    void deleteById(Long id);
    boolean isServiceOfferingExistById(Long id);
}
