package piano.homework.domain.exception;

public class UnregisteredFieldException extends DomainException {
    public UnregisteredFieldException(String fieldName) {
        super(String.format("Field '%s' is not registered", fieldName));
    }
}
