package br.com.autoshop.application;

import br.com.autoshop.adapter.web.dto.ServiceOfferingRequest;
import br.com.autoshop.domain.gateway.ServiceOfferingGateway;
import br.com.autoshop.domain.model.ServiceOffering;
import br.com.autoshop.exception.RequestInvalidException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceOfferingUseCasesTest {

    @Mock
    private ServiceOfferingGateway gateway;

    @InjectMocks
    private ServiceOfferingUseCases useCases;

    @Test
    void createSavesNewServiceOffering() {
        when(gateway.getByName("Troca de óleo")).thenReturn(Optional.empty());
        when(gateway.save(any(ServiceOffering.class))).thenAnswer(i -> i.getArgument(0));

        ServiceOffering result = useCases.createServiceOffering(request());

        ArgumentCaptor<ServiceOffering> captor = ArgumentCaptor.forClass(ServiceOffering.class);
        verify(gateway).save(captor.capture());
        assertNull(captor.getValue().getId());
        assertEquals("Troca de óleo", result.getName());
        assertEquals("Troca de óleo do motor", result.getDescription());
        assertEquals(150.0, result.getBaseCost());
        assertEquals(30, result.getEstimatedDurationMinutes());
        assertEquals("Manutenção", result.getCategory());
    }

    @Test
    void createThrowsConflictWhenNameExists() {
        when(gateway.getByName("Troca de óleo")).thenReturn(Optional.of(offering()));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> useCases.createServiceOffering(request()));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(gateway, never()).save(any());
    }

    @Test
    void findByIdReturnsOfferingWhenFound() {
        ServiceOffering offering = offering();
        when(gateway.getById(1L)).thenReturn(Optional.of(offering));

        assertSame(offering, useCases.findServiceOfferingById(1L));
    }

    @Test
    void findByIdThrowsNotFoundWhenMissing() {
        when(gateway.getById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> useCases.findServiceOfferingById(99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void getAllDelegatesToGateway() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<ServiceOffering> page = new PageImpl<>(List.of(offering()));
        when(gateway.getAll(pageable)).thenReturn(page);

        assertSame(page, useCases.getAll(pageable));
    }

    @Test
    void updateReplacesFieldsWhenFound() {
        when(gateway.getById(1L)).thenReturn(Optional.of(offering()));
        when(gateway.update(eq(1L), any(ServiceOffering.class))).thenAnswer(i -> i.getArgument(1));

        ServiceOffering result = useCases.updateServiceOffering(1L,
                new ServiceOfferingRequest("Alinhamento", "Alinhamento 3D", 200.0, 45, "Suspensão"));

        assertEquals(1L, result.getId());
        assertEquals("Alinhamento", result.getName());
        assertEquals("Alinhamento 3D", result.getDescription());
        assertEquals(200.0, result.getBaseCost());
        assertEquals(45, result.getEstimatedDurationMinutes());
        assertEquals("Suspensão", result.getCategory());
    }

    @Test
    void updateThrowsNotFoundWhenMissing() {
        when(gateway.getById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> useCases.updateServiceOffering(99L, request()));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(gateway, never()).update(anyLong(), any());
    }

    @Test
    void patchUpdatesAllSupportedFields() {
        when(gateway.getById(1L)).thenReturn(Optional.of(offering()));
        Map<String, Object> fields = Map.of(
                "name", "Alinhamento",
                "description", "Alinhamento 3D",
                "category", "Suspensão",
                "baseCost", 200.5,
                "estimatedDurationMinutes", 45);

        useCases.patchServiceOffering(1L, fields);

        ArgumentCaptor<ServiceOffering> captor = ArgumentCaptor.forClass(ServiceOffering.class);
        verify(gateway).update(eq(1L), captor.capture());
        ServiceOffering updated = captor.getValue();
        assertEquals(1L, updated.getId());
        assertEquals("Alinhamento", updated.getName());
        assertEquals("Alinhamento 3D", updated.getDescription());
        assertEquals("Suspensão", updated.getCategory());
        assertEquals(200.5, updated.getBaseCost());
        assertEquals(45, updated.getEstimatedDurationMinutes());
    }

    @Test
    void patchRejectsInvalidBaseCost() {
        when(gateway.getById(1L)).thenReturn(Optional.of(offering()));

        RequestInvalidException zero = assertThrows(RequestInvalidException.class,
                () -> useCases.patchServiceOffering(1L, Map.of("baseCost", 0)));
        RequestInvalidException text = assertThrows(RequestInvalidException.class,
                () -> useCases.patchServiceOffering(1L, Map.of("baseCost", "abc")));

        assertEquals(ServiceOfferingUseCases.BASE_COST_IS_INVALID, zero.getMessage());
        assertEquals(ServiceOfferingUseCases.BASE_COST_IS_INVALID, text.getMessage());
        verify(gateway, never()).update(anyLong(), any());
    }

    @Test
    void patchRejectsInvalidEstimatedDuration() {
        when(gateway.getById(1L)).thenReturn(Optional.of(offering()));

        RequestInvalidException negative = assertThrows(RequestInvalidException.class,
                () -> useCases.patchServiceOffering(1L, Map.of("estimatedDurationMinutes", -5)));
        RequestInvalidException decimal = assertThrows(RequestInvalidException.class,
                () -> useCases.patchServiceOffering(1L, Map.of("estimatedDurationMinutes", "30.5")));

        assertEquals(ServiceOfferingUseCases.ESTIMATED_DURATION_IS_INVALID, negative.getMessage());
        assertEquals(ServiceOfferingUseCases.ESTIMATED_DURATION_IS_INVALID, decimal.getMessage());
        verify(gateway, never()).update(anyLong(), any());
    }

    @Test
    void patchRejectsUnsupportedField() {
        when(gateway.getById(1L)).thenReturn(Optional.of(offering()));

        RequestInvalidException ex = assertThrows(RequestInvalidException.class,
                () -> useCases.patchServiceOffering(1L, Map.of("active", false)));

        assertTrue(ex.getMessage().contains("active"));
        verify(gateway, never()).update(anyLong(), any());
    }

    @Test
    void patchIgnoresNullValuesAndDoesNotUpdateWhenNothingChanged() {
        when(gateway.getById(1L)).thenReturn(Optional.of(offering()));
        Map<String, Object> fields = new HashMap<>();
        fields.put("name", null);

        useCases.patchServiceOffering(1L, fields);

        verify(gateway, never()).update(anyLong(), any());
    }

    @Test
    void patchThrowsNotFoundWhenMissing() {
        when(gateway.getById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> useCases.patchServiceOffering(99L, Map.of("name", "x")));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(gateway, never()).update(anyLong(), any());
    }

    @Test
    void deleteDeactivatesExistingOffering() {
        when(gateway.isServiceOfferingExistById(1L)).thenReturn(true);

        useCases.deleteServiceOffering(1L);

        verify(gateway).deleteById(1L);
    }

    @Test
    void deleteThrowsNotFoundWhenMissing() {
        when(gateway.isServiceOfferingExistById(99L)).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> useCases.deleteServiceOffering(99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(gateway, never()).deleteById(anyLong());
    }

    private static ServiceOfferingRequest request() {
        return new ServiceOfferingRequest("Troca de óleo", "Troca de óleo do motor", 150.0, 30, "Manutenção");
    }

    private static ServiceOffering offering() {
        return new ServiceOffering(1L, "Troca de óleo", "Troca de óleo do motor", 150.0, 30, "Manutenção");
    }
}
