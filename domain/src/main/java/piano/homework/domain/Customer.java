package piano.homework.domain;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

public class Customer {

    @Getter
    private final String tenantId;
    @Getter
    private final String publicId;
    @Getter
    private String firstName;
    @Getter
    private String lastName;
    private final Map<String, Object> genericFields;

    private Customer(String tenantId,
                     String publicId,
                     String firstName,
                     String lastName,
                     Map<String, Object> genericFields) {
        if (publicId == null || publicId.isBlank()) {
            throw new IllegalArgumentException("Public ID cannot be null or empty");
        }
        if (tenantId == null || tenantId.isBlank()) {
            throw new IllegalArgumentException("Tenant ID cannot be null or empty");
        }

        this.tenantId = tenantId;
        this.publicId = publicId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.genericFields = genericFields != null ? new HashMap<>(genericFields) : new HashMap<>();
    }

    public static Customer create(String tenantId, String publicId, String firstName, String lastName, Map<String, Object> genericFields, GenericFieldValidator validator) {
        validator.validate(genericFields);
        return new Customer(tenantId, publicId, firstName, lastName, genericFields);
    }

    public static Customer rehydrate(String tenantId, String publicId, String firstName, String lastName, Map<String, Object> genericFields) {
        return new Customer(tenantId, publicId, firstName, lastName, genericFields);
    }

    public void update(String newFirstName,
                       String newLastName,
                       Map<String, Object> incomingFields,
                       GenericFieldValidator validator) {
        validator.validate(incomingFields);

        if (newFirstName != null) {
            this.firstName = newFirstName;
        }
        if (newLastName != null) {
            this.lastName = newLastName;
        }

        if (incomingFields != null) {
            incomingFields.forEach((key, value) -> {
                if (value == null) {
                    this.genericFields.remove(key);
                } else {
                    this.genericFields.put(key, value);
                }
            });
        }
    }

    public Map<String, Object> getGenericFields() {
        return Map.copyOf(genericFields);
    }

}
