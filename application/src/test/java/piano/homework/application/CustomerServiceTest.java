package piano.homework.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import piano.homework.application.exception.ResourceAlreadyExistsException;
import piano.homework.application.exception.ResourceNotFoundException;
import piano.homework.application.usecase.CustomerService;
import piano.homework.domain.Customer;
import piano.homework.domain.FieldType;
import piano.homework.domain.FieldDefinition;
import piano.homework.domain.GenericFieldValidator;
import piano.homework.domain.exception.InvalidFieldTypeException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private FieldDefinitionRepository fieldRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void shouldCreateCustomerSuccessfully() {
        // given
        String tenantId = "tenant_1";
        String publicId = "cus_123";
        Map<String, Object> genericFields = Map.of("score", 100);

        when(customerRepository.existsByTenantIdAndPublicId(tenantId, publicId)).thenReturn(false);
        when(fieldRepository.findByTenantId(tenantId)).thenReturn(List.of(
                new FieldDefinition(tenantId, "score", FieldType.INTEGER)
        ));

        // when
        Customer result = customerService.createCustomer(tenantId, publicId, "John", "Doe", genericFields);

        // then
        assertThat(result.getPublicId()).isEqualTo(publicId);
        assertThat(result.getGenericFields()).containsEntry("score", 100);
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void shouldThrowExceptionWhenCreatingExistingCustomer() {
        // given
        when(customerRepository.existsByTenantIdAndPublicId("t_1", "c_1")).thenReturn(true);

        // when & then
        assertThatThrownBy(() -> customerService.createCustomer("t_1", "c_1", "John", "Doe", Map.of()))
                .isInstanceOf(ResourceAlreadyExistsException.class);

        verify(customerRepository, never()).save(any());
    }

    @Test
    void shouldNotSaveWhenValidationFailsOnCreate() {
        // given
        String tenantId = "tenant_1";
        Map<String, Object> badFields = Map.of("score", "sto");

        when(customerRepository.existsByTenantIdAndPublicId(tenantId, "cus_1")).thenReturn(false);
        when(fieldRepository.findByTenantId(tenantId)).thenReturn(List.of(
                new FieldDefinition(tenantId, "score", FieldType.INTEGER)
        ));

        // when & then
        assertThatThrownBy(() -> customerService.createCustomer(tenantId, "cus_1", "John", "Doe", badFields))
                .isInstanceOf(InvalidFieldTypeException.class);

        verify(customerRepository, never()).save(any());
    }

    @Test
    void shouldUpdateCustomerSuccessfully() {
        // given
        String tenantId = "tenant_1";
        String publicId = "cus_123";
        Customer existingCustomer = Customer.create(
                tenantId, publicId, "Old", "Name", Map.of(),
                new GenericFieldValidator(List.of()));
        Map<String, Object> updates = Map.of("score", 200);

        when(customerRepository.findByTenantIdAndPublicId(tenantId, publicId))
                .thenReturn(Optional.of(existingCustomer));
        when(fieldRepository.findByTenantId(tenantId)).thenReturn(List.of(
                new FieldDefinition(tenantId, "score", FieldType.INTEGER)
        ));

        // when
        Customer updated = customerService.updateCustomer(tenantId, publicId, "New", "Name", updates);

        // then
        assertThat(updated.getFirstName()).isEqualTo("New");
        assertThat(updated.getGenericFields()).containsEntry("score", 200);

        verify(customerRepository).save(existingCustomer);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistentCustomer() {
        // given
        when(customerRepository.findByTenantIdAndPublicId("t_1", "c_1")).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> customerService.updateCustomer("t_1", "c_1", "J", "D", Map.of()))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(customerRepository, never()).save(any());
    }

    @Test
    void shouldGetCustomerSuccessfully() {
        // given
        Customer mockCustomer = Customer.create("t_1", "c_1", "John", "Doe", Map.of(), new GenericFieldValidator(List.of()));
        when(customerRepository.findByTenantIdAndPublicId("t_1", "c_1")).thenReturn(Optional.of(mockCustomer));

        // when
        Customer result = customerService.getCustomer("t_1", "c_1");

        // then
        assertThat(result).isNotNull();
    }
}