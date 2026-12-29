package com.pfa.sirh.controller;

import com.pfa.sirh.dto.poste.PosteCreateDTO;
import com.pfa.sirh.dto.poste.PosteDTO;
import com.pfa.sirh.dto.poste.PosteUpdateDTO;
import com.pfa.sirh.service.PosteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/postes")
@RequiredArgsConstructor
public class PosteController {

    private final PosteService posteService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<PosteDTO> creer(@Valid @RequestBody PosteCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(posteService.creer(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<PosteDTO> modifier(@PathVariable Long id, @Valid @RequestBody PosteUpdateDTO dto) {
        return ResponseEntity.ok(posteService.modifier(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        posteService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER', 'RECRUTEUR', 'EMPLOYE')")
    public ResponseEntity<PosteDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(posteService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER', 'RECRUTEUR', 'EMPLOYE')")
    public ResponseEntity<List<PosteDTO>> getAll() {
        return ResponseEntity.ok(posteService.getAll());
    }

    @GetMapping("/departement/{departementId}")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER', 'RECRUTEUR')")
    public ResponseEntity<List<PosteDTO>> getByDepartement(@PathVariable Long departementId) {
        return ResponseEntity.ok(posteService.getByDepartement(departementId));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER', 'RECRUTEUR')")
    public ResponseEntity<List<PosteDTO>> rechercher(@RequestParam String keyword) {
        return ResponseEntity.ok(posteService.rechercher(keyword));
    }

    @GetMapping("/{id}/nb-employes")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'MANAGER')")
    public ResponseEntity<Long> compterEmployes(@PathVariable Long id) {
        return ResponseEntity.ok(posteService.compterEmployes(id));
    }
}