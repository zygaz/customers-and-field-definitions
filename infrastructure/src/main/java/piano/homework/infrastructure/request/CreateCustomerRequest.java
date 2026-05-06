package piano.homework.infrastructure.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

import java.util.Map;

public record CreateCustomerRequest(
        @NotBlank(message = "tenant_id is required") @JsonProperty("tenant_id") String tenantId,
        @NotBlank(message = "id is required") String id,
        @NotBlank(message = "first_name is required") @JsonProperty("first_name") String firstName,
        @NotBlank(message = "last_name is required") @JsonProperty("last_name") String lastName,
        @JsonProperty("generic_fields") Map<String, Object> genericFields
) {
}
