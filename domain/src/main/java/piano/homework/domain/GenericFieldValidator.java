package piano.homework.domain;

import piano.homework.domain.exception.InvalidFieldTypeException;
import piano.homework.domain.exception.UnregisteredFieldException;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class GenericFieldValidator {

    private final Map<String, FieldDefinition> allowedDefinitions;

    public GenericFieldValidator(List<FieldDefinition> allowedDefinitions) {
        this.allowedDefinitions = allowedDefinitions == null ? Map.of() :
                allowedDefinitions.stream()
                        .collect(Collectors.toMap(FieldDefinition::name, Function.identity()));
    }

    public void validate(Map<String, Object> incomingFields) {
        if (incomingFields == null || incomingFields.isEmpty()) {
            return;
        }

        for (Map.Entry<String, Object> entry : incomingFields.entrySet()) {
            String fieldName = entry.getKey();
            Object value = entry.getValue();

            if (value == null) {
                continue;
            }

            FieldDefinition fieldDefinition = allowedDefinitions.get(fieldName);
            if (fieldDefinition == null) {
                throw new UnregisteredFieldException(fieldName);
            }

            validateType(fieldName, value, fieldDefinition.type());
        }
    }

    private void validateType(String fieldName, Object value, FieldType expectedType) {
        boolean isValid = switch (expectedType) {
            case BOOLEAN -> value instanceof Boolean;
            case INTEGER -> value instanceof Integer || value instanceof Long;
            case STRING ->  value instanceof String;
            case DATETIME -> isValidDateTime(value);
        };

        if (!isValid) {
            throw new InvalidFieldTypeException(fieldName, expectedType);
        }
    }

    private boolean isValidDateTime(Object value) {
        if (!(value instanceof String stringValue)) return false;
        try {
            DateTimeFormatter.ISO_DATE_TIME.parse(stringValue);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
