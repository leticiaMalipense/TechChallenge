package br.com.autoshop.controller;

import br.com.autoshop.adapter.web.ServiceOfferingController;
import br.com.autoshop.adapter.web.dto.ServiceOfferingRequest;
import br.com.autoshop.adapter.web.dto.ServiceOfferingResponse;
import br.com.autoshop.application.ServiceOfferingUseCases;
import br.com.autoshop.exception.RequestInvalidException;
import br.com.autoshop.domain.model.ServiceOffering;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceOfferingControllerTest {

    @Mock
    private ServiceOfferingUseCases serviceOfferingUseCases;

    @InjectMocks
    private ServiceOfferingController serviceOfferingController;

    @AfterEach
    void clearRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void postServiceOfferingReturnsCreatedAndLocationWhenNameIsNew() {
        setRequest("POST", "/service-offering");

        when(serviceOfferingUseCases.createServiceOffering(any(ServiceOfferingRequest.class))).thenReturn(response());

        var response = serviceOfferingController.postServiceOffering(request());

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getHeaders().getLocation());
        assertTrue(response.getHeaders().getLocation().toString().endsWith("/service-offering/1"));
        assertEquals("Troca de óleo", Objects.requireNonNull(response.getBody()).name());
    }

    @Test
    void getServiceOfferingReturnsOkWhenFound() {
        when(serviceOfferingUseCases.findServiceOfferingById(1L)).thenReturn(response());

        var response = serviceOfferingController.getServiceOffering(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(150.0, Objects.requireNonNull(response.getBody()).baseCost());
    }

    @Test
    void getAllReturnsPageAndUsesRequestedDescendingSort() {
        Page<ServiceOffering> expected = new PageImpl<>(List.of(response()));
        when(serviceOfferingUseCases.getAll(any(Pageable.class))).thenReturn(expected);

        var response = serviceOfferingController.getAll(2, 5, "category");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(serviceOfferingUseCases).getAll(pageable.capture());
        assertEquals(2, pageable.getValue().getPageNumber());
        assertEquals(5, pageable.getValue().getPageSize());
        assertTrue(Objects.requireNonNull(pageable.getValue().getSort().getOrderFor("category")).isDescending());
    }

    @Test
    void putReturnsOkWithUpdatedServiceOffering() {
        when(serviceOfferingUseCases.updateServiceOffering(eq(1L), any(ServiceOfferingRequest.class))).thenReturn(response());

        var response = serviceOfferingController.put(1L, request());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Troca de óleo", Objects.requireNonNull(response.getBody()).name());
        verify(serviceOfferingUseCases).updateServiceOffering(eq(1L), any(ServiceOfferingRequest.class));
    }

    @Test
    void patchDelegatesToUseCasesAndPropagatesInvalidRequest() {
        Map<String, Object> fields = Map.of("name", "Alinhamento");

        serviceOfferingController.patch(1L, fields);
        verify(serviceOfferingUseCases).patchServiceOffering(1L, fields);

        doThrow(new RequestInvalidException("invalid field")).when(serviceOfferingUseCases).patchServiceOffering(1L, fields);
        assertThrows(RequestInvalidException.class, () -> serviceOfferingController.patch(1L, fields));
    }

    @Test
    void deleteDelegatesToUseCases() {
        serviceOfferingController.deleteServiceOffering(1L);

        verify(serviceOfferingUseCases).deleteServiceOffering(1L);
    }

    @Test
    void notFoundFromUseCasesIsPropagated() {
        when(serviceOfferingUseCases.findServiceOfferingById(99L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        assertThrows(ResponseStatusException.class, () -> serviceOfferingController.getServiceOffering(99L));
    }

    private static ServiceOfferingRequest request() {
        return new ServiceOfferingRequest(
                "Troca de óleo",
                "Troca de óleo do motor",
                150.0,
                30,
                "Manutenção");
    }

    private static ServiceOffering response() {
        return new ServiceOffering(
                1L,
                "Troca de óleo",
                "Troca de óleo do motor",
                150.0,
                30,
                "Manutenção");
    }

    private static void setRequest(String method, String uri) {
        MockHttpServletRequest request = new MockHttpServletRequest(method, uri);
        request.setServerName("localhost");
        request.setScheme("http");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }
}
