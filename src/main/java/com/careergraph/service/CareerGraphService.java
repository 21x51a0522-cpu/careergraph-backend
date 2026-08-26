package com.careergraph.service;

import java.util.List;
import java.util.Map;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.springframework.stereotype.Service;

@Service
public class CareerGraphService {

    private final Driver driver;

    public CareerGraphService(Driver driver) {
        this.driver = driver;
    }

    public List<Map<String, Object>> getAllNodes() {

        String cypher = """
            MATCH (n)
            RETURN
                elementId(n) AS id,
                properties(n) AS properties,
                labels(n) AS labels
            ORDER BY labels(n)[0]
            """;

        try (Session session = driver.session()) {
            return session.run(cypher)
                    .list(record -> Map.of(
                            "id", record.get("id").asString(),
                            "properties", record.get("properties").asMap(),
                            "labels", record.get("labels").asList()
                    ));
        }
    }

    public List<Map<String, Object>> getAllRelationships() {

        String cypher = """
            MATCH (a)-[r]->(b)
            RETURN
                elementId(a) AS sourceId,
                properties(a) AS sourceProperties,
                labels(a) AS sourceLabels,
                type(r) AS relationship,
                properties(r) AS relationshipProperties,
                elementId(b) AS targetId,
                properties(b) AS targetProperties,
                labels(b) AS targetLabels
            """;

        try (Session session = driver.session()) {
            return session.run(cypher)
                    .list(record -> Map.of(
                            "sourceId", record.get("sourceId").asString(),
                            "sourceProperties", record.get("sourceProperties").asMap(),
                            "sourceLabels", record.get("sourceLabels").asList(),
                            "relationship", record.get("relationship").asString(),
                            "relationshipProperties", record.get("relationshipProperties").asMap(),
                            "targetId", record.get("targetId").asString(),
                            "targetProperties", record.get("targetProperties").asMap(),
                            "targetLabels", record.get("targetLabels").asList()
                    ));
        }
    }

    public Map<String, Object> getCompleteGraph() {

        return Map.of(
                "nodes", getAllNodes(),
                "relationships", getAllRelationships()
        );
    }

    public Map<String, Object> getGraphStats() {

        String nodeQuery = """
            MATCH (n)
            RETURN count(n) AS count
            """;

        String relationshipQuery = """
            MATCH ()-[r]->()
            RETURN count(r) AS count
            """;

        try (Session session = driver.session()) {

            long nodeCount = session.run(nodeQuery)
                    .single()
                    .get("count")
                    .asLong();

            long relationshipCount = session.run(relationshipQuery)
                    .single()
                    .get("count")
                    .asLong();

            return Map.of(
                    "nodes", nodeCount,
                    "relationships", relationshipCount
            );
        }
    }

    public List<Map<String, Object>> getCareerMatches(String personId) {

        String cypher = """
            MATCH (p:Person {id: $personId})-[:HAS_SKILL]->(s:Skill)
            MATCH (j:Job)-[:REQUIRES]->(s)
            OPTIONAL MATCH (j)-[:AT_COMPANY]->(c:Company)

            RETURN
                p.name AS person,
                j.title AS job,
                c.name AS company,
                collect(DISTINCT s.name) AS matchedSkills,
                count(DISTINCT s) AS matchedSkillCount

            ORDER BY matchedSkillCount DESC
            """;

        try (Session session = driver.session()) {

            return session.run(
                    cypher,
                    Map.of("personId", personId)
            ).list(record -> Map.of(
                    "person", record.get("person").asString(),
                    "job", record.get("job").asString(),
                    "company", record.get("company").isNull()
                            ? ""
                            : record.get("company").asString(),
                    "matchedSkills", record.get("matchedSkills").asList(),
                    "matchedSkillCount",
                    record.get("matchedSkillCount").asLong()
            ));
        }
    }
}