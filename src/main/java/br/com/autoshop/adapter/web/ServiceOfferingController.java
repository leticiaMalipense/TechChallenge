package br.com.autoshop.adapter.web;

import br.com.autoshop.adapter.web.dto.ServiceOfferingRequest;
import br.com.autoshop.adapter.web.dto.ServiceOfferingResponse;
import br.com.autoshop.application.ServiceOfferingUseCases;
import br.com.autoshop.domain.model.ServiceOffering;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Map;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/service-offering")
@PreAuthorize("hasRole('ADMIN')")
public class ServiceOfferingController {

    @Autowired
    ServiceOfferingUseCases serviceOfferingUseCases;

    @Operation(summary = "Cadastrar serviço", description = "Adiciona um serviço ao catálogo com nome, descrição, custo-base, duração estimada e categoria. Retorna o endereço do recurso criado.")
    @PostMapping
    public ResponseEntity<ServiceOfferingResponse> postServiceOffering(@Valid @RequestBody ServiceOfferingRequest serviceOfferingRequest) {

        ServiceOffering serviceOffering = serviceOfferingUseCases.createServiceOffering(serviceOfferingRequest);

        return ResponseEntity.created(getLocation(serviceOffering.getId())).body(ServiceOfferingResponse.from(serviceOffering));
    }

    private static @NonNull URI getLocation(Long id) {
        return ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
    }

    @Operation(summary = "Consultar serviço por ID", description = "Busca os dados de um serviço do catálogo pelo identificador. Retorna 404 quando não encontrado.")
    @GetMapping("/{id}")
    public ResponseEntity<ServiceOfferingResponse> getServiceOffering(@PathVariable Long id) {

        ServiceOffering serviceOffering = serviceOfferingUseCases.findServiceOfferingById(id);

        return ResponseEntity.ok((ServiceOfferingResponse.from(serviceOffering)));
    }

    @Operation(summary = "Listar serviços", description = "Retorna uma página de serviços do catálogo. Permite informar página, tamanho e campo de ordenação.")
    @GetMapping
    public ResponseEntity<Page<ServiceOfferingResponse>> getAll(@RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "10") int size,
                                                           @RequestParam(defaultValue = "name") String sortBy) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
        Page<ServiceOffering> serviceOfferings = serviceOfferingUseCases.getAll(pageable);
        return ResponseEntity.ok(serviceOfferings.map(ServiceOfferingResponse::from));
    }

    @Operation(summary = "Substituir dados do serviço", description = "Atualiza os dados do serviço identificado pelo ID usando os campos enviados no corpo da requisição.")
    @PutMapping("/{id}")
    public ResponseEntity<ServiceOfferingResponse> put(@PathVariable Long id, @Valid @RequestBody ServiceOfferingRequest serviceOfferingRequest) {

        ServiceOffering serviceOffering = serviceOfferingUseCases.updateServiceOffering(id, serviceOfferingRequest);

        return ResponseEntity.ok(ServiceOfferingResponse.from(serviceOffering));
    }

    @Operation(summary = "Atualizar parcialmente serviço", description = "Atualiza os campos enviados para o serviço. Campos aceitos: name, description, category, baseCost e estimatedDurationMinutes.")
    @PatchMapping("/{id}")
    public void patch(@PathVariable Long id, @RequestBody Map<String, Object> fields) {

        serviceOfferingUseCases.patchServiceOffering(id, fields);

    }

    @Operation(summary = "Desativar serviço", description = "Desativa o serviço pelo ID para impedir que seja selecionado em novas ordens de serviço. O registro não é removido fisicamente.")
    @DeleteMapping("/{id}")
    public void deleteServiceOffering(@PathVariable Long id) {
        serviceOfferingUseCases.deleteServiceOffering(id);
    }
}
