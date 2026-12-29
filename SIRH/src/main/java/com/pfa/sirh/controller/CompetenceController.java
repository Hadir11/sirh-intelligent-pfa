package com.pfa.sirh.controller;

import com.pfa.sirh.dto.competence.CompetenceCreateDTO;
import com.pfa.sirh.dto.competence.CompetenceDTO;
import com.pfa.sirh.dto.competence.CompetenceUpdateDTO;
import com.pfa.sirh.service.CompetenceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/competences")
@RequiredArgsConstructor
public class CompetenceController {

    private final CompetenceService competenceService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<CompetenceDTO> creer(@Valid @RequestBody CompetenceCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(competenceService.creer(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<CompetenceDTO> modifier(@PathVariable Long id, @Valid @RequestBody CompetenceUpdateDTO dto) {
        return ResponseEntity.ok(competenceService.modifier(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        competenceService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER', 'RECRUTEUR', 'EMPLOYE')")
    public ResponseEntity<CompetenceDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(competenceService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER', 'RECRUTEUR', 'EMPLOYE')")
    public ResponseEntity<List<CompetenceDTO>> getAll() {
        return ResponseEntity.ok(competenceService.getAll());
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER', 'RECRUTEUR')")
    public ResponseEntity<List<CompetenceDTO>> rechercher(@RequestParam String keyword) {
        return ResponseEntity.ok(competenceService.rechercher(keyword));
    }
}