package piano.homework.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import piano.homework.domain.exception.InvalidFieldTypeException;
import piano.homework.domain.exception.UnregisteredFieldException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class GenericFieldValidatorTest {

    private List<FieldDefinition> allowedFields;

    @BeforeEach
    void setUp() {
        allowedFields = List.of(
                new FieldDefinition("tenant_1", "score", FieldType.INTEGER),
                new FieldDefinition("tenant_1", "vip", FieldType.BOOLEAN),
                new FieldDefinition("tenant_1", "dob", FieldType.DATETIME)
        );
    }

    @Test
    void shouldPassValidationWhenFieldsAreCorrect() {
        // given
        Map<String, Object> incomingFields = Map.of(
                "score", 100,
                "vip", true,
                "dob", "2024-04-18T12:00:00Z"
        );

        GenericFieldValidator validator = new GenericFieldValidator(allowedFields);

        // then
        assertThatCode(() -> validator.validate(incomingFields))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldPassValidationWhenFieldIsNull() {
        // given
        Map<String, Object> incomingFields = new HashMap<>();
        incomingFields.put("score", null);

        GenericFieldValidator validator = new GenericFieldValidator(allowedFields);

        // then
        assertThatCode(() -> validator.validate(incomingFields))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldThrowExceptionWhenFieldIsNotRegistered() {
        // given
        Map<String, Object> incomingFields = Map.of("unknownField", "someValue");

        GenericFieldValidator validator = new GenericFieldValidator(allowedFields);

        // then
        assertThatThrownBy(() -> validator.validate(incomingFields))
                .isInstanceOf(UnregisteredFieldException.class)
                .hasMessageContaining("Field 'unknownField' is not registered");
    }

    @Test
    void shouldThrowExceptionWhenFieldTypeIsWrong() {
        // given
        Map<String, Object> incomingFields = Map.of(
                "score", "100"
        );

        GenericFieldValidator validator = new GenericFieldValidator(allowedFields);

        // then
        assertThatThrownBy(() -> validator.validate(incomingFields))
                .isInstanceOf(InvalidFieldTypeException.class)
                .hasMessageContaining("Invalid type for field 'score'. Expected INTEGER");
    }

    @Test
    void shouldSilentlyReturnWhenIncomingFieldsAreNull() {
        // given
        List<FieldDefinition> definitions = List.of(new FieldDefinition("t1", "age", FieldType.INTEGER));

        GenericFieldValidator validator = new GenericFieldValidator(definitions);

        // when & then
        assertThatCode(() -> validator.validate(null))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldSilentlyReturnWhenIncomingFieldsAreEmpty() {
        // given
        List<FieldDefinition> definitions = List.of(new FieldDefinition("t1", "age", FieldType.INTEGER));

        GenericFieldValidator validator = new GenericFieldValidator(definitions);

        // when & then
        assertThatCode(() -> validator.validate(Map.of()))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldReturnFalseOnInvalidDateFormat() {
        // given
        List<FieldDefinition> definitions = List.of(new FieldDefinition("t1", "dob", FieldType.DATETIME));
        Map<String, Object> fields = Map.of("dob", "invalid-date-format");

        GenericFieldValidator validator = new GenericFieldValidator(definitions);

        // when & then
        assertThatThrownBy(() -> validator.validate(fields))
                .isInstanceOf(InvalidFieldTypeException.class)
                .hasMessageContaining("Expected DATETIME");
    }

    @Test
    void shouldValidateStringFieldCorrectly() {
        // given
        List<FieldDefinition> definitions = List.of(new FieldDefinition("t1", "city", FieldType.STRING));
        Map<String, Object> fields = Map.of("city", "Warsaw");

        GenericFieldValidator validator = new GenericFieldValidator(definitions);

        // when & then
        assertThatCode(() -> validator.validate(fields))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldThrowExceptionWhenStringFieldIsNotAString() {
        // given
        List<FieldDefinition> definitions = List.of(new FieldDefinition("t1", "city", FieldType.STRING));
        Map<String, Object> fields = Map.of("city", 123);

        GenericFieldValidator validator = new GenericFieldValidator(definitions);

        // when & then
        assertThatThrownBy(() -> validator.validate(fields))
                .isInstanceOf(InvalidFieldTypeException.class)
                .hasMessageContaining("Expected STRING");
    }

    @Test
    void shouldAllowLongValuesForIntegerFieldToSupportLargeJacksonDeserialization() {
        // given
        FieldDefinition scoreDef = new FieldDefinition("tenant_1", "score", FieldType.INTEGER);
        GenericFieldValidator validator = new GenericFieldValidator(List.of(scoreDef));

        Map<String, Object> fields = Map.of("score", 3000000000L);

        // when & then
        assertDoesNotThrow(() -> validator.validate(fields));
    }
}