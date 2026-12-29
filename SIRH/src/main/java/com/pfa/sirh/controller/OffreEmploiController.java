package com.pfa.sirh.controller;

import com.pfa.sirh.dto.offre.OffreEmploiCreateDTO;
import com.pfa.sirh.dto.offre.OffreEmploiDTO;
import com.pfa.sirh.dto.offre.OffreEmploiUpdateDTO;
import com.pfa.sirh.service.OffreEmploiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/offres")
@RequiredArgsConstructor
public class OffreEmploiController {

    private final OffreEmploiService offreService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<OffreEmploiDTO> creer(@Valid @RequestBody OffreEmploiCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(offreService.creer(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<OffreEmploiDTO> modifier(@PathVariable Long id, @RequestBody OffreEmploiUpdateDTO dto) {
        return ResponseEntity.ok(offreService.modifier(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        offreService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR', 'MANAGER')")
    public ResponseEntity<OffreEmploiDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(offreService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR', 'MANAGER', 'EMPLOYE')")
    public ResponseEntity<List<OffreEmploiDTO>> getAll() {
        return ResponseEntity.ok(offreService.getAll());
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR', 'MANAGER')")
    public ResponseEntity<List<OffreEmploiDTO>> rechercher(@RequestParam String keyword) {
        return ResponseEntity.ok(offreService.rechercher(keyword));
    }

    @GetMapping("/recruteur/{recruteurId}")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<List<OffreEmploiDTO>> getByRecruteur(@PathVariable Long recruteurId) {
        return ResponseEntity.ok(offreService.getByRecruteur(recruteurId));
    }
}