package piano.homework.infrastructure.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

public record UpdateCustomerRequest(
        @JsonProperty("first_name") String firstName,
        @JsonProperty("last_name") String lastName,
        @JsonProperty("generic_fields") Map<String, Object> genericFields
) {
}
