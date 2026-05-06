package piano.homework.infrastructure.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import piano.homework.domain.Customer;
import piano.homework.infrastructure.persistence.inmemory.InMemoryCustomerRepository;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryCustomerAdapterTest {

    private InMemoryCustomerRepository customerAdapter;

    @BeforeEach
    void setUp() {
        customerAdapter = new InMemoryCustomerRepository();
    }

    @Test
    void shouldSaveAndRetrieveCustomer() {
        // given
        String tenantId = "tenant_1";
        String publicId = "cus_123";
        Customer customer = Customer.rehydrate(tenantId, publicId, "John", "Doe", Map.of("points", 100));

        // when
        customerAdapter.save(customer);
        Optional<Customer> retrieved = customerAdapter.findByTenantIdAndPublicId(tenantId, publicId);

        // then
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getFirstName()).isEqualTo("John");
        assertThat(retrieved.get().getGenericFields()).containsEntry("points", 100);
    }

    @Test
    void shouldReturnEmptyWhenCustomerNotFound() {
        // when
        Optional<Customer> retrieved = customerAdapter.findByTenantIdAndPublicId("tenant_1", "non_existent");

        // then
        assertThat(retrieved).isEmpty();
    }

    @Test
    void shouldUpdateExistingCustomer() {
        // given
        String tenantId = "tenant_1";
        String publicId = "cus_123";
        customerAdapter.save(Customer.rehydrate(tenantId, publicId, "John", "Doe", Map.of()));

        Customer updatedCustomer = Customer.rehydrate(tenantId, publicId, "John", "Dart", Map.of("score", 50));

        // when
        customerAdapter.save(updatedCustomer);

        // then
        Customer result = customerAdapter.findByTenantIdAndPublicId(tenantId, publicId).orElseThrow();
        assertThat(result.getLastName()).isEqualTo("Dart");
        assertThat(result.getGenericFields()).containsEntry("score", 50);
    }

    @Test
    void shouldReturnTrueWhenCustomerExists() {
        // given
        customerAdapter.save(Customer.rehydrate("tenant_1", "cus_123", "John", "Doe", Map.of()));

        // when
        boolean exists = customerAdapter.existsByTenantIdAndPublicId("tenant_1", "cus_123");

        // then
        assertThat(exists).isTrue();
    }

    @Test
    void shouldReturnFalseWhenCustomerDoesNotExist() {
        // when
        boolean exists = customerAdapter.existsByTenantIdAndPublicId("tenant_1", "cus_unknown");

        // then
        assertThat(exists).isFalse();
    }
}