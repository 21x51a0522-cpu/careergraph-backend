package com.careergraph.controller;

import com.careergraph.service.CypherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class SchemaController {

    private final CypherService cypherService;

    public SchemaController(CypherService cypherService) {
        this.cypherService = cypherService;
    }

    @PostMapping("/schema")
    public ResponseEntity<String> createSchema() {

        try {

            cypherService.execute("""
                CREATE CONSTRAINT person_id_unique IF NOT EXISTS
                FOR (p:Person)
                REQUIRE p.id IS UNIQUE
                """);

            cypherService.execute("""
                CREATE CONSTRAINT skill_id_unique IF NOT EXISTS
                FOR (s:Skill)
                REQUIRE s.id IS UNIQUE
                """);

            cypherService.execute("""
                CREATE CONSTRAINT project_id_unique IF NOT EXISTS
                FOR (p:Project)
                REQUIRE p.id IS UNIQUE
                """);

            cypherService.execute("""
                CREATE CONSTRAINT technology_id_unique IF NOT EXISTS
                FOR (t:Technology)
                REQUIRE t.id IS UNIQUE
                """);

            cypherService.execute("""
                CREATE CONSTRAINT job_id_unique IF NOT EXISTS
                FOR (j:Job)
                REQUIRE j.id IS UNIQUE
                """);

            cypherService.execute("""
                CREATE CONSTRAINT company_id_unique IF NOT EXISTS
                FOR (c:Company)
                REQUIRE c.id IS UNIQUE
                """);

            return ResponseEntity.ok("CareerGraph schema created successfully");

        } catch (Exception e) {

            return ResponseEntity
                    .internalServerError()
                    .body("Failed to create schema: " + e.getMessage());
        }
    }
}