package com.pfa.sirh.controller;

import com.pfa.sirh.dto.entretien.EntretienCreateDTO;
import com.pfa.sirh.dto.entretien.EntretienDTO;
import com.pfa.sirh.dto.entretien.EntretienUpdateDTO;
import com.pfa.sirh.service.EntretienService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/entretiens")
@RequiredArgsConstructor
public class EntretienController {

    private final EntretienService entretienService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<EntretienDTO> planifier(@Valid @RequestBody EntretienCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(entretienService.planifier(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<EntretienDTO> modifier(@PathVariable Long id, @RequestBody EntretienUpdateDTO dto) {
        return ResponseEntity.ok(entretienService.modifier(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        entretienService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<EntretienDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(entretienService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<List<EntretienDTO>> getAll() {
        return ResponseEntity.ok(entretienService.getAll());
    }

    @GetMapping("/candidature/{candidatureId}")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<List<EntretienDTO>> getByCandidature(@PathVariable Long candidatureId) {
        return ResponseEntity.ok(entretienService.getByCandidature(candidatureId));
    }
}