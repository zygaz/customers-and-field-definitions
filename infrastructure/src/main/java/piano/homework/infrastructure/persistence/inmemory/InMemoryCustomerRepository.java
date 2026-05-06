package piano.homework.infrastructure.persistence.inmemory;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import piano.homework.application.CustomerRepository;
import piano.homework.domain.Customer;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
@Profile("in_memory")
public class InMemoryCustomerRepository implements CustomerRepository {

    private final Map<String, Customer> store = new ConcurrentHashMap<>();

    private String generateKey(String tenantId, String publicId) {
        return tenantId + "::" + publicId;
    }

    @Override
    public void save(Customer customer) {
        store.put(generateKey(customer.getTenantId(), customer.getPublicId()), customer);
    }

    @Override
    public Optional<Customer> findByTenantIdAndPublicId(String tenantId, String publicId) {
        return Optional.ofNullable(store.get(generateKey(tenantId, publicId)));
    }

    @Override
    public boolean existsByTenantIdAndPublicId(String tenantId, String publicId) {
        return store.containsKey(generateKey(tenantId, publicId));
    }

    @Override
    public void delete(String tenantId, String publicId) {
        store.remove(generateKey(tenantId, publicId));
    }
}