package piano.homework.infrastructure.persistence.postgres.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import piano.homework.application.FieldDefinitionRepository;
import piano.homework.domain.FieldDefinition;
import piano.homework.infrastructure.persistence.postgres.entity.FieldDefinitionEntity;
import piano.homework.infrastructure.persistence.postgres.repository.JpaFieldDefinitionRepository;

import java.util.List;

@Primary
@Profile("postgres")
@Repository
@RequiredArgsConstructor
public class PostgresFieldDefinitionAdapter implements FieldDefinitionRepository {

    private final JpaFieldDefinitionRepository jpaFieldDefinitionRepository;

    @Override
    public void save(FieldDefinition fieldDefinition) {
        FieldDefinitionEntity entity = new FieldDefinitionEntity();
        entity.setTenantId(fieldDefinition.tenantId());
        entity.setName(fieldDefinition.name());
        entity.setType(fieldDefinition.type());
        jpaFieldDefinitionRepository.save(entity);
    }

    @Override
    public List<FieldDefinition> findByTenantId(String tenantId) {
        return jpaFieldDefinitionRepository.findByTenantId(tenantId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public boolean existsByTenantIdAndName(String tenantId, String name) {
        return jpaFieldDefinitionRepository.existsByTenantIdAndName(tenantId, name);
    }

    private FieldDefinition toDomain(FieldDefinitionEntity entity) {
        return new FieldDefinition(
                entity.getTenantId(),
                entity.getName(),
                entity.getType());
    }
}
