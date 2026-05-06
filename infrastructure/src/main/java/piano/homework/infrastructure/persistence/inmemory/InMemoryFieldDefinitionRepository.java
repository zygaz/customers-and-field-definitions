package piano.homework.infrastructure.persistence.inmemory;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import piano.homework.application.FieldDefinitionRepository;
import piano.homework.domain.FieldDefinition;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
@Profile("in_memory")
public class InMemoryFieldDefinitionRepository implements FieldDefinitionRepository {

    private final Map<String, FieldDefinition> store = new ConcurrentHashMap<>();

    private String generateKey(String tenantId, String name) {
        return tenantId + "::" + name;
    }

    @Override
    public void save(FieldDefinition fieldDefinition) {
        store.put(generateKey(fieldDefinition.tenantId(), fieldDefinition.name()), fieldDefinition);
    }

    @Override
    public List<FieldDefinition> findByTenantId(String tenantId) {
        return store.values().stream()
                .filter(def -> def.tenantId().equals(tenantId))
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByTenantIdAndName(String tenantId, String name) {
        return store.containsKey(generateKey(tenantId, name));
    }
}
