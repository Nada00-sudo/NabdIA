package com.nabdia.users.controller;

import jakarta.persistence.EntityManager;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class HealthController {
    private final EntityManager em;

    @GetMapping("/health")
    Map<String,String> health() {
        em.createNativeQuery("select 1").getSingleResult();
        return Map.of("status","UP");
    }
}
