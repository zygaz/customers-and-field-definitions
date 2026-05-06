package piano.homework.domain.exception;

import piano.homework.domain.FieldType;

public class InvalidFieldTypeException extends DomainException {
    public InvalidFieldTypeException(String fieldName, FieldType expectedType) {
        super(String.format("Invalid type for field '%s'. Expected %s", fieldName, expectedType));
    }
}
