package piano.homework.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CustomerTest {
    private GenericFieldValidator validator;

    @BeforeEach
    void setUp() {
        validator = new GenericFieldValidator(List.of(
                new FieldDefinition("tenant_1", "score", FieldType.INTEGER),
                new FieldDefinition("tenant_1", "dob", FieldType.DATETIME),
                new FieldDefinition("tenant_1", "vip", FieldType.BOOLEAN)
        ));
    }

    @Test
    void shouldCreateCustomerWithValidData() {
        // given
        Map<String, Object> initialFields = Map.of("score", 100);

        // when
        Customer customer = Customer.create("tenant_1", "cus_123", "John", "Doe", initialFields, validator);

        // then
        assertThat(customer.getTenantId()).isEqualTo("tenant_1");
        assertThat(customer.getPublicId()).isEqualTo("cus_123");
        assertThat(customer.getFirstName()).isEqualTo("John");
        assertThat(customer.getLastName()).isEqualTo("Doe");
        assertThat(customer.getGenericFields()).containsEntry("score", 100);
    }

    @Test
    void shouldThrowExceptionWhenPublicIdIsBlank() {
        assertThatThrownBy(() -> Customer.create("tenant_1", "", "John", "Doe", Map.of(), validator))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Public ID cannot be null or empty");
    }

    @Test
    void shouldUpdateBasicFields() {
        // given
        Customer customer = Customer.create("tenant_1", "cus_123", "John", "Doe", Map.of(), validator);

        // when
        customer.update("Jane", "Smith", null, validator);

        // then
        assertThat(customer.getFirstName()).isEqualTo("Jane");
        assertThat(customer.getLastName()).isEqualTo("Smith");
    }

    @Test
    void shouldAddAndUpdateGenericFields() {
        // given
        Map<String, Object> initial = Map.of("score", 100);
        Customer customer = Customer.create("tenant_1", "cus_123", "John", "Doe", initial, validator);

        // when
        Map<String, Object> updates = Map.of(
                "score", 200,
                "vip", true
        );
        customer.update(null, null, updates, validator);

        // then
        assertThat(customer.getGenericFields())
                .containsEntry("score", 200)
                .containsEntry("vip", true);
    }

    @Test
    void shouldRemoveGenericFieldWhenNullValueProvided() {
        // given
        Map<String, Object> initial = Map.of("score", 100, "vip", false);
        Customer customer = Customer.create("tenant_1", "cus_123", "John", "Doe", initial, validator);

        // when
        Map<String, Object> updates = new HashMap<>();
        updates.put("score", null);
        customer.update(null, null, updates, validator);

        // then
        assertThat(customer.getGenericFields())
                .doesNotContainKey("score")
                .containsEntry("vip", false);
    }

    @Test
    void shouldReturnUnmodifiableMap() {
        // given
        Customer customer = Customer.create("tenant_1", "cus_123", "John", "Doe", Map.of("score", 100), validator);

        // when & then
        Map<String, Object> fields = customer.getGenericFields();
        assertThatThrownBy(() -> fields.put("key", "value"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void shouldThrowExceptionWhenTenantIdIsNull() {
        assertThatThrownBy(() -> Customer.create(null, "cus_1", "John", "Doe", Map.of(), validator))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Tenant ID cannot be null or empty");
    }

    @Test
    void shouldThrowExceptionWhenTenantIdIsEmpty() {
        assertThatThrownBy(() -> Customer.create("", "cus_1", "John", "Doe", Map.of(), validator))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Tenant ID cannot be null or empty");
    }
}
