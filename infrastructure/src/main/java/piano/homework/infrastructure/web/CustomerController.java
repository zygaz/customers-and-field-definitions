package piano.homework.infrastructure.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import piano.homework.application.usecase.CustomerService;
import piano.homework.domain.Customer;
import piano.homework.infrastructure.request.CreateCustomerRequest;
import piano.homework.infrastructure.request.UpdateCustomerRequest;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<Customer> createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        Customer customer = customerService.createCustomer(
                request.tenantId(),
                request.id(),
                request.firstName(),
                request.lastName(),
                request.genericFields()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(customer);
    }

    @PatchMapping("/{tenantId}/{publicId}")
    public ResponseEntity<Customer> updateCustomer(
            @PathVariable String tenantId,
            @PathVariable String publicId,
            @RequestBody UpdateCustomerRequest request) {
        Customer customer = customerService.updateCustomer(
                tenantId,
                publicId,
                request.firstName(),
                request.lastName(),
                request.genericFields()
        );
        return ResponseEntity.ok(customer);
    }

    @GetMapping("/{tenantId}/{publicId}")
    public ResponseEntity<Customer> getCustomer(
            @PathVariable String tenantId,
            @PathVariable String publicId) {
        return ResponseEntity.ok(customerService.getCustomer(tenantId, publicId));
    }

    @DeleteMapping("/{tenantId}/{publicId}")
    public ResponseEntity<Void> deleteCustomer(
            @PathVariable String tenantId,
            @PathVariable String publicId) {
        customerService.deleteCustomer(tenantId, publicId);
        return ResponseEntity.noContent().build();
    }

}
