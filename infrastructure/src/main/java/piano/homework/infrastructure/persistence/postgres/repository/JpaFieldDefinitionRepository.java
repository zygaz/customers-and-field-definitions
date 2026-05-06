package piano.homework.infrastructure.persistence.postgres.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import piano.homework.infrastructure.persistence.postgres.entity.FieldDefinitionEntity;

import java.util.List;

public interface JpaFieldDefinitionRepository extends JpaRepository<FieldDefinitionEntity, Long> {
    List<FieldDefinitionEntity> findByTenantId(String tenantId);
    boolean existsByTenantIdAndName(String tenantId, String name);
}
