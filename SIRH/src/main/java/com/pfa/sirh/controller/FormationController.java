package com.pfa.sirh.controller;

import com.pfa.sirh.dto.formation.FormationCreateDTO;
import com.pfa.sirh.dto.formation.FormationDTO;
import com.pfa.sirh.dto.formation.FormationUpdateDTO;
import com.pfa.sirh.service.FormationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/formations")
@RequiredArgsConstructor
public class FormationController {

    private final FormationService formationService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<FormationDTO> creer(@Valid @RequestBody FormationCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(formationService.creer(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<FormationDTO> modifier(@PathVariable Long id,
                                                 @RequestBody FormationUpdateDTO dto) {
        return ResponseEntity.ok(formationService.modifier(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        formationService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_RH','MANAGER','EMPLOYE')")
    public ResponseEntity<FormationDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(formationService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN_RH','MANAGER','EMPLOYE')")
    public ResponseEntity<List<FormationDTO>> getAll() {
        return ResponseEntity.ok(formationService.getAll());
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN_RH','MANAGER')")
    public ResponseEntity<List<FormationDTO>> rechercher(@RequestParam String keyword) {
        return ResponseEntity.ok(formationService.rechercher(keyword));
    }
}