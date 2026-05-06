package piano.homework.application;

import piano.homework.domain.FieldDefinition;

import java.util.List;

public interface FieldDefinitionRepository {
    void save(FieldDefinition fieldDefinition);
    List<FieldDefinition> findByTenantId(String tenantId);
    boolean existsByTenantIdAndName(String tenantId, String name);
}
