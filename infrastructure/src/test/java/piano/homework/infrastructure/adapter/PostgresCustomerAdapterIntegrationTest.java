package piano.homework.infrastructure.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import piano.homework.domain.Customer;
import piano.homework.infrastructure.persistence.postgres.adapter.PostgresCustomerAdapter;
import piano.homework.infrastructure.persistence.postgres.repository.JpaCustomerRepository;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("postgres")
@Testcontainers
class PostgresCustomerAdapterIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @Autowired
    private PostgresCustomerAdapter customerAdapter;

    @Autowired
    private JpaCustomerRepository jpaCustomerRepository;

    @BeforeEach
    void cleanUp() {
        jpaCustomerRepository.deleteAll();
    }

    @Test
    void shouldSaveAndRetrieveCustomerWithJsonbFields() {
        // given
        String tenantId = "tenant_99";
        String publicId = "cus_999";
        Map<String, Object> genericFields = Map.of(
                "score", 42,
                "isActive", true
        );
        Customer newCustomer = Customer.rehydrate(tenantId, publicId, "John", "Doe", genericFields);

        // when
        customerAdapter.save(newCustomer);
        Optional<Customer> retrievedCustomer = customerAdapter.findByTenantIdAndPublicId(tenantId, publicId);

        // then
        assertThat(retrievedCustomer).isPresent();
        Customer customer = retrievedCustomer.get();
        assertThat(customer.getFirstName()).isEqualTo("John");
        assertThat(customer.getGenericFields())
                .hasSize(2)
                .containsEntry("score", 42)
                .containsEntry("isActive", true);
    }

    @Test
    void shouldUpdateExistingCustomerInDatabase() {
        // given
        String tenantId = "tenant_99";
        String publicId = "cus_999";
        Customer initialCustomer = Customer.rehydrate(tenantId, publicId, "John", "Doe", Map.of("score", 10));
        customerAdapter.save(initialCustomer);

        // when
        Customer updatedCustomer = Customer.rehydrate(tenantId, publicId, "John", "Boe", Map.of("points", 50, "vip", true));
        customerAdapter.save(updatedCustomer);

        // then
        Customer result = customerAdapter.findByTenantIdAndPublicId(tenantId, publicId).orElseThrow();
        assertThat(result.getLastName()).isEqualTo("Boe");
        assertThat(result.getGenericFields())
                .hasSize(2)
                .containsEntry("points", 50)
                .containsEntry("vip", true);
        assertThat(jpaCustomerRepository.count()).isEqualTo(1);
    }

    @Test
    void shouldReturnEmptyOptionalWhenCustomerDoesNotExist() {
        // given
        String tenantId = "tenant_99";
        String nonExistentId = "ghost_123";

        // when
        Optional<Customer> result = customerAdapter.findByTenantIdAndPublicId(tenantId, nonExistentId);

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnTrueWhenCheckingExistenceOfSavedCustomer() {
        // given
        String tenantId = "tenant_99";
        String publicId = "cus_999";
        customerAdapter.save(Customer.rehydrate(tenantId, publicId, "John", "Doe", Map.of()));

        // when
        boolean exists = customerAdapter.existsByTenantIdAndPublicId(tenantId, publicId);

        // then
        assertThat(exists).isTrue();
    }

    @Test
    void shouldReturnFalseWhenCheckingExistenceOfUnknownCustomer() {
        // given
        String tenantId = "tenant_99";
        String publicId = "unknown_cus";

        // when
        boolean exists = customerAdapter.existsByTenantIdAndPublicId(tenantId, publicId);

        // then
        assertThat(exists).isFalse();
    }
}
