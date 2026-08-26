package com.careergraph.controller;

import com.careergraph.service.SeedService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class SeedController {

    private final SeedService seedService;

    public SeedController(SeedService seedService) {
        this.seedService = seedService;
    }

    @PostMapping("/seed")
    public ResponseEntity<String> seedDatabase() {

        try {
            int executed = seedService.seedDatabase();

            return ResponseEntity.ok(
                    "Seed completed successfully. Cypher statements executed: "
                            + executed
            );

        } catch (Exception e) {

            return ResponseEntity
                    .internalServerError()
                    .body("Seed failed: " + e.getMessage());
        }
    }
}