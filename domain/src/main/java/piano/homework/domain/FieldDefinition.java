package piano.homework.domain;

public record FieldDefinition(
        String tenantId,
        String name,
        FieldType type) {
}
