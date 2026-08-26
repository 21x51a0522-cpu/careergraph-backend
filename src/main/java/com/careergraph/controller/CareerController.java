package com.careergraph.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.careergraph.service.CareerGraphService;

@RestController
@RequestMapping("/api/career")
public class CareerController {

    private final CareerGraphService careerGraphService;

    public CareerController(CareerGraphService careerGraphService) {
        this.careerGraphService = careerGraphService;
    }

    @GetMapping("/match/{personId}")
    public ResponseEntity<?> matchCareer(
            @PathVariable String personId) {

        try {

            List<Map<String, Object>> matches =
                    careerGraphService.getCareerMatches(personId);

            return ResponseEntity.ok(matches);

        } catch (Exception e) {

            return ResponseEntity
                    .internalServerError()
                    .body(Map.of(
                            "error", "Career matching failed",
                            "message", e.getMessage()
                    ));
        }
    }
}