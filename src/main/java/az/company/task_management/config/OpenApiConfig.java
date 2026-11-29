package az.company.task_management.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "TASK-MANAGEMENT API",
                version = "1.0.0",
                description = "bu sayt task idare edilmesi ucundur",
                contact =
                @Contact(
                        name = "Nicat Hemzeyev",
                        email = "hemzeyevnicat25@gmail.com")))

public class OpenApiConfig {

}