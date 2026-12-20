package fr.greenoasis;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "API Green Oasis", version = "v1"))
public class GreenOasisApplication {

    public static void main(String[] args) {
        SpringApplication.run(GreenOasisApplication.class, args);
    }
}
