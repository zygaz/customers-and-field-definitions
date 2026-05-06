package piano.homework.application.usecase;

import lombok.RequiredArgsConstructor;
import piano.homework.application.FieldDefinitionRepository;
import piano.homework.application.exception.ResourceAlreadyExistsException;
import piano.homework.domain.FieldDefinition;
import piano.homework.domain.FieldType;

@RequiredArgsConstructor
public class FieldDefinitionService {

    private final FieldDefinitionRepository fieldDefinitionRepository;

    public FieldDefinition registerField(String tenantId, String name, FieldType type) {
        if (fieldDefinitionRepository.existsByTenantIdAndName(tenantId, name)) {
            throw new ResourceAlreadyExistsException(type.name(), name);
        }

        FieldDefinition definition = new FieldDefinition(tenantId, name, type);
        fieldDefinitionRepository.save(definition);
        return definition;
    }
}
