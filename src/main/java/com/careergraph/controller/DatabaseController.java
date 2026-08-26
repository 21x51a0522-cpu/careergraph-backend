package com.careergraph.controller;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DatabaseController {

    private final Driver driver;

    public DatabaseController(Driver driver) {
        this.driver = driver;
    }

    @GetMapping("/api/health/database")
    public String testDatabaseConnection() {

        try (Session session = driver.session()) {

            String result = session
                    .run("RETURN 'CognoDB connection successful' AS message")
                    .single()
                    .get("message")
                    .asString();

            return result;
        }
    }
}