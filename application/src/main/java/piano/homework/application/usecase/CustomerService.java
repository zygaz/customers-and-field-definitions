package piano.homework.application.usecase;

import lombok.RequiredArgsConstructor;
import piano.homework.application.CustomerRepository;
import piano.homework.application.FieldDefinitionRepository;
import piano.homework.application.exception.ResourceAlreadyExistsException;
import piano.homework.application.exception.ResourceNotFoundException;
import piano.homework.domain.Customer;
import piano.homework.domain.FieldDefinition;
import piano.homework.domain.GenericFieldValidator;

import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class CustomerService {


    private final CustomerRepository customerRepository;
    private final FieldDefinitionRepository fieldRepository;

    public Customer createCustomer(String tenantId, String publicId, String firstName, String lastName, Map<String, Object> genericFields) {
        if (customerRepository.existsByTenantIdAndPublicId(tenantId, publicId)) {
            throw new ResourceAlreadyExistsException("Customer", publicId);
        }

        List<FieldDefinition> allowedFields = fieldRepository.findByTenantId(tenantId);
        GenericFieldValidator validator = new GenericFieldValidator(allowedFields);

        Customer customer = Customer.create(tenantId, publicId, firstName, lastName, genericFields, validator);

        customerRepository.save(customer);
        return customer;
    }

    public Customer updateCustomer(String tenantId, String publicId, String firstName, String lastName, Map<String, Object> genericFields) {
        Customer customer = getCustomer(tenantId, publicId);

        List<FieldDefinition> allowedFields = fieldRepository.findByTenantId(tenantId);
        GenericFieldValidator validator = new GenericFieldValidator(allowedFields);

        customer.update(firstName, lastName, genericFields, validator);

        customerRepository.save(customer);
        return customer;
    }

    public Customer getCustomer(String tenantId, String publicId) {
        return customerRepository.findByTenantIdAndPublicId(tenantId, publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", publicId));
    }

    public void deleteCustomer(String tenantId, String publicId) {
        Customer customer = getCustomer(tenantId, publicId);
        customerRepository.delete(customer.getTenantId(), customer.getPublicId());
    }

}
