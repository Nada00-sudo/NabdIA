package com.nabdia.protocols.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nabdia.protocols.dto.FicheRequest;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

@Configuration
@ConditionalOnProperty(name = "NABDIA_DEMO_MODE", havingValue = "true")
public class DemoSeed {
    @Bean ApplicationRunner seed(FicheService service, ObjectMapper mapper) {
        return args -> {
            try (var stream = new ClassPathResource("demo-protocols.json").getInputStream()) {
                for (var fixture : mapper.readValue(stream, FicheRequest[].class)) service.seedTest(fixture);
            }
        };
    }
}
