package piano.homework.infrastructure.persistence.postgres.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import piano.homework.application.CustomerRepository;
import piano.homework.domain.Customer;
import piano.homework.infrastructure.persistence.postgres.entity.CustomerEntity;
import piano.homework.infrastructure.persistence.postgres.repository.JpaCustomerRepository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Profile("postgres")
@Primary
public class PostgresCustomerAdapter implements CustomerRepository {

    private final JpaCustomerRepository jpaCustomerRepository;

    @Override
    public void save(Customer customer) {
        CustomerEntity customerEntity = jpaCustomerRepository.findByTenantIdAndPublicId(customer.getTenantId(),
                customer.getPublicId()).orElseGet(CustomerEntity::new);

        customerEntity.setTenantId(customer.getTenantId());
        customerEntity.setPublicId(customer.getPublicId());
        customerEntity.setFirstName(customer.getFirstName());
        customerEntity.setLastName(customer.getLastName());
        customerEntity.setGenericFields(customer.getGenericFields());

        jpaCustomerRepository.save(customerEntity);
    }

    @Override
    public Optional<Customer> findByTenantIdAndPublicId(String tenantId, String publicId) {
        return jpaCustomerRepository.findByTenantIdAndPublicId(tenantId, publicId)
                .map(this::toDomain);
    }

    @Override
    public boolean existsByTenantIdAndPublicId(String tenantId, String publicId) {
        return jpaCustomerRepository.existsByTenantIdAndPublicId(tenantId, publicId);
    }

    @Override
    @Transactional
    public void delete(String tenantId, String publicId) {
        jpaCustomerRepository.deleteByTenantIdAndPublicId(tenantId, publicId);
    }

    private Customer toDomain(CustomerEntity entity) {
        return Customer.rehydrate(
                entity.getTenantId(),
                entity.getPublicId(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getGenericFields()
        );
    }
}
