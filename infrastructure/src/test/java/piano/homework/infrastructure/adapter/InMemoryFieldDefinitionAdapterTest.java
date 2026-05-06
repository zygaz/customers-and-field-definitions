package piano.homework.infrastructure.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import piano.homework.domain.FieldDefinition;
import piano.homework.domain.FieldType;
import piano.homework.infrastructure.persistence.inmemory.InMemoryFieldDefinitionRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryFieldDefinitionAdapterTest {

    private InMemoryFieldDefinitionRepository inMemoryFieldDefinitionAdapter;

    @BeforeEach
    void setUp() {
        inMemoryFieldDefinitionAdapter = new InMemoryFieldDefinitionRepository();
    }

    @Test
    void shouldSaveAndRetrieveFieldsForSpecificTenant() {
        // given
        inMemoryFieldDefinitionAdapter.save(new FieldDefinition("tenant_A", "age", FieldType.INTEGER));
        inMemoryFieldDefinitionAdapter.save(new FieldDefinition("tenant_A", "isActive", FieldType.BOOLEAN));

        inMemoryFieldDefinitionAdapter.save(new FieldDefinition("tenant_B", "score", FieldType.INTEGER));

        // when
        List<FieldDefinition> tenantAFields = inMemoryFieldDefinitionAdapter.findByTenantId("tenant_A");

        // then
        assertThat(tenantAFields)
                .hasSize(2)
                .extracting(FieldDefinition::name)
                .containsExactlyInAnyOrder("age", "isActive");
    }

    @Test
    void shouldReturnEmptyListWhenTenantHasNoFields() {
        // when
        List<FieldDefinition> fields = inMemoryFieldDefinitionAdapter.findByTenantId("empty_tenant");

        // then
        assertThat(fields).isEmpty();
    }

    @Test
    void shouldReturnTrueWhenFieldExistsForTenant() {
        // given
        inMemoryFieldDefinitionAdapter.save(new FieldDefinition("tenant_A", "age", FieldType.INTEGER));

        // when & then
        assertThat(inMemoryFieldDefinitionAdapter.existsByTenantIdAndName("tenant_A", "age")).isTrue();
    }

    @Test
    void shouldReturnFalseWhenFieldExistsForDifferentTenant() {
        // given
        inMemoryFieldDefinitionAdapter.save(new FieldDefinition("tenant_A", "age", FieldType.INTEGER));

        // when & then
        assertThat(inMemoryFieldDefinitionAdapter.existsByTenantIdAndName("tenant_B", "age")).isFalse();
    }

    @Test
    void shouldReturnFalseWhenFieldDoesNotExist() {
        // when & then
        assertThat(inMemoryFieldDefinitionAdapter.existsByTenantIdAndName("tenant_A", "ghost_field")).isFalse();
    }
}
