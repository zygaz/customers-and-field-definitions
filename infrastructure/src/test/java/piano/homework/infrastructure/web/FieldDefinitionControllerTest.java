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
import piano.homework.application.usecase.FieldDefinitionService;
import piano.homework.domain.FieldDefinition;
import piano.homework.domain.FieldType;
import piano.homework.infrastructure.request.RegisterFieldRequest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FieldDefinitionController.class)
@Import(ObjectMapper.class)
class FieldDefinitionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private FieldDefinitionService fieldDefinitionService;

    @Test
    void shouldRegisterFieldSuccessfully() throws Exception {
        // given
        RegisterFieldRequest request = new RegisterFieldRequest("score", FieldType.INTEGER);

        FieldDefinition mockDef = new FieldDefinition("tenant_1", "score", FieldType.INTEGER);
        when(fieldDefinitionService.registerField(any(), any(), any())).thenReturn(mockDef);

        // when & then
        mockMvc.perform(post("/api/tenants/{tenantId}/generic-fields", "tenant_1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("score"))
                .andExpect(jsonPath("$.type").value("INTEGER"));
    }

    @Test
    void shouldReturnErrorWhenFieldAlreadyExists() throws Exception {
        // given
        String tenantId = "tenant_1";
        RegisterFieldRequest request = new RegisterFieldRequest("score", FieldType.INTEGER);

        when(fieldDefinitionService.registerField(tenantId, request.name(), request.type()))
                .thenThrow(new ResourceAlreadyExistsException(request.type().name(), request.name()));

        // when & then
        mockMvc.perform(post("/api/tenants/{tenantId}/generic-fields", tenantId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").exists())
                .andExpect(jsonPath("$.detail").value("INTEGER with identifier 'score' already exists"));
    }

    @Test
    void shouldPassCorrectTenantIdToServiceEnsuringIsolation() throws Exception {
        // given
        String isolatedTenantId = "isolated_tenant_99";
        RegisterFieldRequest request = new RegisterFieldRequest("vip", FieldType.BOOLEAN);

        FieldDefinition mockDef = new FieldDefinition(isolatedTenantId, "vip", FieldType.BOOLEAN);

        when(fieldDefinitionService.registerField(isolatedTenantId, request.name(), request.type()))
                .thenReturn(mockDef);

        // when & then
        mockMvc.perform(post("/api/tenants/{tenantId}/generic-fields", isolatedTenantId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
        verify(fieldDefinitionService).registerField(eq(isolatedTenantId),
                        eq("vip"),
                        eq(FieldType.BOOLEAN));
    }

    @Test
    void shouldRegisterStringFieldSuccessfully() throws Exception {
        // given
        RegisterFieldRequest request = new RegisterFieldRequest("nickname", FieldType.STRING);
        FieldDefinition mockDef = new FieldDefinition("tenant_1", "nickname", FieldType.STRING);
        when(fieldDefinitionService.registerField(any(), any(), any())).thenReturn(mockDef);

        // when & then
        mockMvc.perform(post("/api/tenants/{tenantId}/generic-fields", "tenant_1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("nickname"))
                .andExpect(jsonPath("$.type").value("STRING"));
    }
}