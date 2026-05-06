package piano.homework.infrastructure.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import piano.homework.application.exception.ResourceAlreadyExistsException;
import piano.homework.application.exception.ResourceNotFoundException;
import piano.homework.application.usecase.CustomerService;
import piano.homework.domain.Customer;
import piano.homework.domain.FieldType;
import piano.homework.domain.exception.InvalidFieldTypeException;
import piano.homework.infrastructure.request.CreateCustomerRequest;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
@Import({ObjectMapper.class, GlobalExceptionHandler.class})
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CustomerService customerService;

    @Test
    void shouldReturn200AndCustomerJsonWhenCreatedSuccessfully() throws Exception {
        // given
        CreateCustomerRequest request = new CreateCustomerRequest(
                "tenant_1", "cus_1", "John", "Doe", Map.of("score", 100)
        );

        Customer mockResponse = Customer.rehydrate("tenant_1", "cus_1", "John", "Doe", Map.of("score", 100));

        when(customerService.createCustomer(
                eq("tenant_1"), eq("cus_1"), eq("John"), eq("Doe"), any()
        )).thenReturn(mockResponse);

        // when & then
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.publicId").value("cus_1"))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.genericFields.score").value(100));
    }

    @Test
    void shouldReturn400ProblemDetailsWhenDomainValidationFails() throws Exception {
        // given
        CreateCustomerRequest request = new CreateCustomerRequest(
                "tenant_1", "cus_1", "John", "Doe", Map.of("score", "sto")
        );

        when(customerService.createCustomer(any(), any(), any(), any(), any()))
                .thenThrow(new InvalidFieldTypeException("score", FieldType.INTEGER));

        // when & then
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("Content-Type", "application/problem+json")) // Standard RFC 7807
                .andExpect(jsonPath("$.title").value("Domain Rule Violation"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Invalid type for field 'score'. Expected INTEGER"))
                .andExpect(jsonPath("$.instance").value("/api/customers"));
    }

    @Test
    void shouldReturn409WhenCustomerAlreadyExists() throws Exception {
        // given
        CreateCustomerRequest request = new CreateCustomerRequest(
                "tenant_1", "cus_1", "John", "Doe", Map.of()
        );

        when(customerService.createCustomer(any(), any(), any(), any(), any()))
                .thenThrow(new ResourceAlreadyExistsException("Customer", "tenant_1"));

        // when & then
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Resource Conflict"));
    }

    @Test
    void shouldReturn404WhenCustomerNotFoundOnUpdate() throws Exception {
        // given
        String dummyTenantIdentifier = "dummy";
        Map<String, Object> updateRequest = Map.of("score", 200);

        when(customerService.updateCustomer(any(), any(), any(), any(), any()))
                .thenThrow(new ResourceNotFoundException("Customer", dummyTenantIdentifier));

        // when & then
        mockMvc.perform(patch(String.format("/api/customers/%s/%s", dummyTenantIdentifier, dummyTenantIdentifier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnCustomerWhenFoundByPublicId() throws Exception {
        // given
        String tenantId = "tenant_1";
        String publicId = "cus_123";
        Customer mockCustomer = Customer.rehydrate(tenantId, publicId, "John", "Doe", Map.of("level", 5));

        when(customerService.getCustomer(tenantId, publicId)).thenReturn(mockCustomer);

        // when & then
        mockMvc.perform(get("/api/customers/{tenantId}/{publicId}", tenantId, publicId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenantId").value(tenantId))
                .andExpect(jsonPath("$.publicId").value(publicId))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.genericFields.level").value(5));
    }

    @Test
    void shouldReturn404WhenCustomerToFetchDoesNotExist() throws Exception {
        // given
        String dummyIdentifier = "dummy";
        when(customerService.getCustomer(any(), any()))
                .thenThrow(new ResourceNotFoundException("Customer", dummyIdentifier));

        // when & then
        mockMvc.perform(get("/api/customers/tenant_1/non-existent")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    void shouldUpdateCustomerSuccessfully() throws Exception {
        // given
        String tenantId = "tenant_1";
        String publicId = "cus_1";
        CreateCustomerRequest request = new CreateCustomerRequest(
                tenantId, publicId, "John", "Doe", Map.of("score", 100)
        );

        Customer updatedCustomer = Customer.rehydrate(tenantId, publicId, "John", "Doe", Map.of("level", 10));

        when(customerService.updateCustomer(eq(tenantId), eq(publicId), any(), eq("Doe"), any())).thenReturn(updatedCustomer);

        // when & then
        mockMvc.perform(patch(String.format("/api/customers/%s/%s", tenantId, publicId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.genericFields.level").value(10));
    }

    @Test
    void shouldReturn400WhenUpdateHasInvalidFieldTypes() throws Exception {
        // given
        Map<String, Object> invalidUpdate = Map.of(
                "genericFields", Map.of("level", "not-a-number")
        );
        String tenantId = "tenant_1";
        String publicId = "cus_1";

        CreateCustomerRequest request = new CreateCustomerRequest(
                tenantId, publicId, "John", "Doe", invalidUpdate);

        when(customerService.updateCustomer(any(), any(), any(), any(), any()))
                .thenThrow(new InvalidFieldTypeException("level", FieldType.INTEGER));

        // when & then
        mockMvc.perform(patch(String.format("/api/customers/%s/%s", tenantId, publicId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Invalid type for field 'level'. Expected INTEGER"));
    }

    @Test
    void shouldReturn400BadRequestWhenMandatoryFieldsAreMissingInCreateRequest() throws Exception {
        String invalidJsonPayload = """
                {
                  "id": "cus_123",
                  "last_name": "Smith"
                }
                """;

        // when & then
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJsonPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors.length()").value(2))
                .andExpect(jsonPath("$.errors[0]").value("firstName: first_name is required"))
                .andExpect(jsonPath("$.errors[1]").value("tenantId: tenant_id is required"));
    }

    @Test
    void shouldReturn204NoContentWhenDeletingExistingCustomer() throws Exception {
        // given
        String tenantId = "tenant_1";
        String publicId = "cus_123";


        // when & then
        mockMvc.perform(delete("/api/customers/{tenantId}/{publicId}", tenantId, publicId))
                .andExpect(status().isNoContent());

        verify(customerService, times(1)).deleteCustomer(tenantId, publicId);
    }

    @Test
    void shouldReturn404NotFoundWhenDeletingNonExistingCustomer() throws Exception {
        // given
        String tenantId = "tenant_1";
        String nonExistingId = "ghost_cus";

        doThrow(new ResourceNotFoundException("Customer", tenantId))
                .when(customerService).deleteCustomer(tenantId, nonExistingId);

        // when & then
        mockMvc.perform(delete("/api/customers/{tenantId}/{publicId}", tenantId, nonExistingId))
                .andExpect(status().isNotFound());
    }
}