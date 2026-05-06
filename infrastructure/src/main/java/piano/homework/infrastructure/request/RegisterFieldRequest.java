package piano.homework.infrastructure.request;

import piano.homework.domain.FieldType;

public record RegisterFieldRequest(
        String name,
        FieldType type) {
}
