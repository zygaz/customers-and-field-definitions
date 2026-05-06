package piano.homework.application;

import piano.homework.domain.Customer;

import java.util.Optional;

public interface CustomerRepository {

    void save(Customer customer);
    Optional<Customer> findByTenantIdAndPublicId(String tenantId, String publicId);
    boolean existsByTenantIdAndPublicId(String tenantId, String publicId);
    void delete(String tenantId, String publicId);
}
