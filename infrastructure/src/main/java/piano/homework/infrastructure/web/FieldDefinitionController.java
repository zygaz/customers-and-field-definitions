package piano.homework.infrastructure.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import piano.homework.application.usecase.FieldDefinitionService;
import piano.homework.domain.FieldDefinition;
import piano.homework.infrastructure.request.RegisterFieldRequest;

@RestController
@RequestMapping("/api/tenants/{tenantId}/generic-fields")
@RequiredArgsConstructor
public class FieldDefinitionController {

    private final FieldDefinitionService fieldDefinitionService;

    @PostMapping
    public ResponseEntity<FieldDefinition> registerField(
            @PathVariable String tenantId,
            @RequestBody RegisterFieldRequest request) {

        FieldDefinition definition = fieldDefinitionService.registerField(tenantId, request.name(), request.type());
        return ResponseEntity.status(HttpStatus.CREATED).body(definition);
    }
}
