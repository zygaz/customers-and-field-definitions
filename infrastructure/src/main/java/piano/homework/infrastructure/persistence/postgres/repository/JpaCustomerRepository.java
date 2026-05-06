package piano.homework.infrastructure.persistence.postgres.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import piano.homework.infrastructure.persistence.postgres.entity.CustomerEntity;

import java.util.Optional;

public interface JpaCustomerRepository extends JpaRepository<CustomerEntity, Long> {
    Optional<CustomerEntity> findByTenantIdAndPublicId(String tenantId, String publicId);
    boolean existsByTenantIdAndPublicId(String tenantId, String publicId);
    void deleteByTenantIdAndPublicId(String tenantId, String publicId);
}
