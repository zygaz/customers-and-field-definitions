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
import piano.homework.domain.FieldDefinition;
import piano.homework.domain.FieldType;
import piano.homework.infrastructure.persistence.postgres.adapter.PostgresFieldDefinitionAdapter;
import piano.homework.infrastructure.persistence.postgres.repository.JpaFieldDefinitionRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("postgres")
@Testcontainers
class PostgresFieldDefinitionAdapterIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @Autowired
    private PostgresFieldDefinitionAdapter fieldDefinitionAdapter;

    @Autowired
    private JpaFieldDefinitionRepository jpaFieldDefinitionRepository;

    @BeforeEach
    void cleanUp() {
        jpaFieldDefinitionRepository.deleteAll();
    }

    @Test
    void shouldSaveAndRetrieveFieldDefinitionsForTenant() {
        // given
        String tenantId = "tenant_A";
        fieldDefinitionAdapter.save(new FieldDefinition(tenantId, "age", FieldType.INTEGER));
        fieldDefinitionAdapter.save(new FieldDefinition(tenantId, "isActive", FieldType.BOOLEAN));

        fieldDefinitionAdapter.save(new FieldDefinition("tenant_B", "score", FieldType.INTEGER));

        // when
        List<FieldDefinition> tenantAFields = fieldDefinitionAdapter.findByTenantId(tenantId);

        // then
        assertThat(tenantAFields)
                .hasSize(2)
                .extracting(FieldDefinition::name)
                .containsExactlyInAnyOrder("age", "isActive");
    }

    @Test
    void shouldReturnTrueWhenFieldExistsForTenant() {
        // given
        String tenantId = "tenant_A";
        fieldDefinitionAdapter.save(new FieldDefinition(tenantId, "age", FieldType.INTEGER));

        // when
        boolean exists = fieldDefinitionAdapter.existsByTenantIdAndName(tenantId, "age");

        // then
        assertThat(exists).isTrue();
    }

    @Test
    void shouldReturnFalseWhenFieldExistsForDifferentTenant() {
        // given
        fieldDefinitionAdapter.save(new FieldDefinition("tenant_A", "age", FieldType.INTEGER));

        // when
        boolean exists = fieldDefinitionAdapter.existsByTenantIdAndName("tenant_B", "age");

        // then
        assertThat(exists).isFalse();
    }

    @Test
    void shouldReturnFalseWhenFieldDoesNotExist() {
        // when
        boolean exists = fieldDefinitionAdapter.existsByTenantIdAndName("tenant_A", "ghost_field");

        // then
        assertThat(exists).isFalse();
    }
}
