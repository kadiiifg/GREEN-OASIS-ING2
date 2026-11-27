package fr.greenoasis.service;

import fr.greenoasis.controller.dto.HealthDto;
import fr.greenoasis.repository.MessageRepository;
import java.time.OffsetDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class HealthService {

    private final MessageRepository repository;
    private final String environment;

    public HealthService(MessageRepository repository, @Value("${app.environment}") String environment) {
        this.repository = repository;
        this.environment = environment;
    }

    public HealthDto check() {
        String database;
        try {
            repository.count();
            database = "UP";
        } catch (RuntimeException e) {
            database = "DOWN";
        }
        return new HealthDto("UP", environment, database, OffsetDateTime.now().toString());
    }
}
