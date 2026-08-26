package com.careergraph.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.neo4j.driver.Record;
import org.springframework.stereotype.Service;

@Service
public class CypherService {

    private final Driver driver;

    public CypherService(Driver driver) {
        this.driver = driver;
    }

    // Existing method - keep this for schema/seed operations
    public void execute(String cypher) {
        try (Session session = driver.session()) {
            session.run(cypher).consume();
        }
    }

    // New method - used for career matching
    public List<Map<String, Object>> findCareerMatches(String personId) {

        String cypher = """
                MATCH (p:Person {id: $personId})
                MATCH (j:Job)-[:REQUIRES]->(required:Skill)

                WITH p, j, collect(DISTINCT required) AS requiredSkills

                OPTIONAL MATCH (p)-[:HAS_SKILL]->(matched:Skill)<-[:REQUIRES]-(j)

                WITH
                    p,
                    j,
                    requiredSkills,
                    collect(DISTINCT matched.name) AS matchedSkills

                OPTIONAL MATCH (j)-[:AT_COMPANY]->(c:Company)

                RETURN
                    p.id AS personId,
                    p.name AS personName,
                    j.id AS jobId,
                    j.title AS job,
                    c.id AS companyId,
                    c.name AS company,
                    matchedSkills,
                    size(requiredSkills) AS requiredSkillCount,
                    size(matchedSkills) AS matchedSkillCount,
                    CASE
                        WHEN size(requiredSkills) = 0 THEN 0
                        ELSE round(
                            100.0 * size(matchedSkills) / size(requiredSkills),
                            1
                        )
                    END AS matchScore

                ORDER BY matchScore DESC
                """;

        try (Session session = driver.session()) {

            return session.run(
                    cypher,
                    Map.of("personId", personId)
            ).list(record -> {

                Map<String, Object> result = new LinkedHashMap<>();

                result.put("personId",
                        record.get("personId").asString());

                result.put("personName",
                        record.get("personName").asString());

                result.put("jobId",
                        record.get("jobId").asString());

                result.put("job",
                        record.get("job").asString());

                result.put("companyId",
                        record.get("companyId").isNull()
                                ? null
                                : record.get("companyId").asString());

                result.put("company",
                        record.get("company").isNull()
                                ? null
                                : record.get("company").asString());

                result.put("matchedSkills",
                        record.get("matchedSkills").asList());

                result.put("requiredSkillCount",
                        record.get("requiredSkillCount").asInt());

                result.put("matchedSkillCount",
                        record.get("matchedSkillCount").asInt());

                result.put("matchScore",
                        record.get("matchScore").asDouble());

                return result;
            });
        }
    }
}