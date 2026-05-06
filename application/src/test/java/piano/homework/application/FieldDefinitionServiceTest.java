package piano.homework.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import piano.homework.application.exception.ResourceAlreadyExistsException;
import piano.homework.application.usecase.FieldDefinitionService;
import piano.homework.domain.FieldDefinition;
import piano.homework.domain.FieldType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FieldDefinitionServiceTest {

    @Mock
    private FieldDefinitionRepository repository;

    @InjectMocks
    private FieldDefinitionService service;

    @Captor
    private ArgumentCaptor<FieldDefinition> fieldDefinitionCaptor;

    @Test
    void shouldCaptureAndVerifySavedObject() {
        // given
        String tenantId = "tenant_2";
        String name = "isActive";
        FieldType type = FieldType.BOOLEAN;

        when(repository.existsByTenantIdAndName(tenantId, name)).thenReturn(false);

        // when
        service.registerField(tenantId, name, type);

        // then
        verify(repository).save(fieldDefinitionCaptor.capture());

        FieldDefinition savedDefinition = fieldDefinitionCaptor.getValue();

        assertThat(savedDefinition.tenantId()).isEqualTo("tenant_2");
        assertThat(savedDefinition.name()).isEqualTo("isActive");
        assertThat(savedDefinition.type()).isEqualTo(FieldType.BOOLEAN);
    }

    @Test
    void shouldRegisterNewFieldSuccessfully() {
        // given
        String tenantId = "tenant_1";
        String name = "age";
        FieldType type = FieldType.INTEGER;

        when(repository.existsByTenantIdAndName(tenantId, name)).thenReturn(false);

        // when
        FieldDefinition result = service.registerField(tenantId, name, type);

        // then
        assertThat(result.tenantId()).isEqualTo(tenantId);
        assertThat(result.name()).isEqualTo(name);
        assertThat(result.type()).isEqualTo(type);

        verify(repository).save(any(FieldDefinition.class));
    }

    @Test
    void shouldThrowExceptionWhenFieldAlreadyExists() {
        // given
        when(repository.existsByTenantIdAndName("t_1", "age")).thenReturn(true);

        // when & then
        assertThatThrownBy(() -> service.registerField("t_1", "age", FieldType.INTEGER))
                .isInstanceOf(ResourceAlreadyExistsException.class)
                .hasMessageContaining("INTEGER with identifier 'age' already exists");

        verify(repository, never()).save(any());
    }

    @Test
    void shouldPropagateRepositoryExceptions() {
        // given
        String tenantId = "t_error";
        String name = "bad_field";

        when(repository.existsByTenantIdAndName(tenantId, name)).thenReturn(false);

        doThrow(new RuntimeException("Database connection lost!"))
                .when(repository).save(any(FieldDefinition.class));

        // when & then
        assertThatThrownBy(() -> service.registerField(tenantId, name, FieldType.INTEGER))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Database connection lost!");
    }
}