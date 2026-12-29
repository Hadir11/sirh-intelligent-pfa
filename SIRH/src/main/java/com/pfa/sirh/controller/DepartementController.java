package com.pfa.sirh.controller;

import com.pfa.sirh.dto.departement.DepartementCreateDTO;
import com.pfa.sirh.dto.departement.DepartementDTO;
import com.pfa.sirh.dto.departement.DepartementUpdateDTO;
import com.pfa.sirh.service.DepartementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departements")
@RequiredArgsConstructor
public class DepartementController {

    private final DepartementService departementService;

    // ── CRÉER ─────────────────────────────────────────────────────────────
    @PostMapping
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<DepartementDTO> creer(@Valid @RequestBody DepartementCreateDTO dto) {
        DepartementDTO created = departementService.creer(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ── MODIFIER ──────────────────────────────────────────────────────────
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<DepartementDTO> modifier(
            @PathVariable Long id,
            @Valid @RequestBody DepartementUpdateDTO dto) {
        DepartementDTO updated = departementService.modifier(id, dto);
        return ResponseEntity.ok(updated);
    }

    // ── SUPPRIMER ─────────────────────────────────────────────────────────
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        departementService.supprimer(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    // ── LIRE UN ───────────────────────────────────────────────────────────
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER', 'RECRUTEUR', 'EMPLOYE')")
    public ResponseEntity<DepartementDTO> getById(@PathVariable Long id) {
        DepartementDTO departement = departementService.getById(id);
        return ResponseEntity.ok(departement);
    }

    // ── LIRE TOUS ─────────────────────────────────────────────────────────
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER', 'RECRUTEUR', 'EMPLOYE')")
    public ResponseEntity<List<DepartementDTO>> getAll() {
        List<DepartementDTO> departements = departementService.getAll();
        return ResponseEntity.ok(departements);
    }

    // ── RECHERCHE ─────────────────────────────────────────────────────────
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER', 'RECRUTEUR')")
    public ResponseEntity<List<DepartementDTO>> rechercher(@RequestParam String keyword) {
        List<DepartementDTO> resultats = departementService.rechercher(keyword);
        return ResponseEntity.ok(resultats);
    }

    // ── COMPTER LES EMPLOYÉS D'UN DÉPARTEMENT ────────────────────────────
    @GetMapping("/{id}/nb-employes")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER')")
    public ResponseEntity<Long> compterEmployes(@PathVariable Long id) {
        Long nombre = departementService.compterEmployes(id);
        return ResponseEntity.ok(nombre);
    }
}