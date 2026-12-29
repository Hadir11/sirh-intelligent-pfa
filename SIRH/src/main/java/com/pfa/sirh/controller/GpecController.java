package com.pfa.sirh.controller;

import com.pfa.sirh.service.GpecService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/gpec")
@RequiredArgsConstructor
public class GpecController {

    private final GpecService gpecService;

    @GetMapping("/competences-manquantes")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER')")
    public ResponseEntity<List<Map<String, Object>>> competencesManquantes() {
        return ResponseEntity.ok(gpecService.analyserCompetencesManquantes());
    }

    @GetMapping("/talents-caches")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER')")
    public ResponseEntity<List<Map<String, Object>>> talentsCaches() {
        return ResponseEntity.ok(gpecService.detecterTalentsCaches());
    }

    @GetMapping("/matching-interne/{posteId}")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER')")
    public ResponseEntity<List<Map<String, Object>>> matchingInterne(@PathVariable Long posteId) {
        return ResponseEntity.ok(gpecService.matchingInterne(posteId));
    }
    @PostMapping("/notifier-formation")
    @PreAuthorize("hasAnyRole('ADMIN_RH','MANAGER')")
    public ResponseEntity<String> notifierFormation(@RequestBody Map<String, Object> body) {
        Long employeId = Long.valueOf(body.get("employeId").toString());
        String posteIntitule = (String) body.get("posteIntitule");
        @SuppressWarnings("unchecked")
        List<String> manquantes = (List<String>) body.get("competencesManquantes");
        return ResponseEntity.ok(gpecService.notifierFormation(employeId, posteIntitule, manquantes));
    }
}