package piano.homework.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import piano.homework.application.CustomerRepository;
import piano.homework.application.FieldDefinitionRepository;
import piano.homework.application.usecase.CustomerService;
import piano.homework.application.usecase.FieldDefinitionService;
import piano.homework.domain.GenericFieldValidator;

@Configuration
public class ApplicationConfig {

    @Bean
    public FieldDefinitionService fieldDefinitionService(FieldDefinitionRepository repository) {
        return new FieldDefinitionService(repository);
    }

    @Bean
    public CustomerService customerService(
            CustomerRepository customerRepository,
            FieldDefinitionRepository fieldRepository) {
        return new CustomerService(customerRepository, fieldRepository);
    }

}
