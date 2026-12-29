package com.pfa.sirh.controller;

import com.pfa.sirh.dto.equipe.EquipeCreateDTO;
import com.pfa.sirh.dto.equipe.EquipeDTO;
import com.pfa.sirh.dto.equipe.EquipeUpdateDTO;
import com.pfa.sirh.service.EquipeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipes")
@RequiredArgsConstructor
public class EquipeController {

    private final EquipeService equipeService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<EquipeDTO> creer(@Valid @RequestBody EquipeCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipeService.creer(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<EquipeDTO> modifier(@PathVariable Long id,
                                              @RequestBody EquipeUpdateDTO dto) {
        return ResponseEntity.ok(equipeService.modifier(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        equipeService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_RH','MANAGER')")
    public ResponseEntity<EquipeDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(equipeService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN_RH','MANAGER')")
    public ResponseEntity<List<EquipeDTO>> getAll() {
        return ResponseEntity.ok(equipeService.getAll());
    }

    @GetMapping("/departement/{departementId}")
    @PreAuthorize("hasAnyRole('ADMIN_RH','MANAGER')")
    public ResponseEntity<List<EquipeDTO>> getByDepartement(@PathVariable Long departementId) {
        return ResponseEntity.ok(equipeService.getByDepartement(departementId));
    }

    @PutMapping("/{equipeId}/affecter/{employeId}")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<Void> affecter(@PathVariable Long equipeId,
                                    @PathVariable Long employeId) {
        equipeService.affecterEmploye(equipeId, employeId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/retirer/{employeId}")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<Void> retirer(@PathVariable Long employeId) {
        equipeService.retirerEmploye(employeId);
        return ResponseEntity.ok().build();
    }
}