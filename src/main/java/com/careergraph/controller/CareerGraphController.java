package com.careergraph.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.careergraph.service.CareerGraphService;

@RestController
@RequestMapping("/api/graph")
public class CareerGraphController {

    private final CareerGraphService careerGraphService;

    public CareerGraphController(CareerGraphService careerGraphService) {
        this.careerGraphService = careerGraphService;
    }

    @GetMapping("/nodes")
    public ResponseEntity<List<Map<String, Object>>> getNodes() {

        return ResponseEntity.ok(
                careerGraphService.getAllNodes()
        );
    }

    @GetMapping("/relationships")
    public ResponseEntity<List<Map<String, Object>>> getRelationships() {

        return ResponseEntity.ok(
                careerGraphService.getAllRelationships()
        );
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getGraph() {

        return ResponseEntity.ok(
                careerGraphService.getCompleteGraph()
        );
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {

        return ResponseEntity.ok(
                careerGraphService.getGraphStats()
        );
    }
}