package com.careergraph.service;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.careergraph.service.CypherService;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Service
public class SeedService {

    private final CypherService cypherService;

    public SeedService(CypherService cypherService) {
        this.cypherService = cypherService;
    }

    public int seedDatabase() {

        String resourcePath = "database/seed.cypher.txt";

        try {
            ClassPathResource resource = new ClassPathResource(resourcePath);

            if (!resource.exists()) {
                throw new RuntimeException(
                        "Seed file not found in application resources: " + resourcePath
                );
            }

            String script;

            try (InputStream inputStream = resource.getInputStream()) {
                script = new String(
                        inputStream.readAllBytes(),
                        StandardCharsets.UTF_8
                );
            }

            String[] statements = script.split(";");

            int executed = 0;

            for (String statement : statements) {

                String cleaned = statement.trim();

                if (cleaned.isEmpty()) {
                    continue;
                }

                // Remove Cypher comment lines
                StringBuilder cypher = new StringBuilder();

                for (String line : cleaned.split("\\R")) {

                    String trimmed = line.trim();

                    if (!trimmed.startsWith("//") && !trimmed.isEmpty()) {
                        cypher.append(line).append("\n");
                    }
                }

                String finalCypher = cypher.toString().trim();

                if (finalCypher.isEmpty()) {
                    continue;
                }

                cypherService.execute(finalCypher);
                executed++;
            }

            return executed;

        } catch (Exception e) {

            throw new RuntimeException(
                    "Seed failed: " + e.getMessage(),
                    e
            );
        }
    }
}