package com.pfa.sirh.controller;

import com.pfa.sirh.dto.candidature.CandidatureCreateDTO;
import com.pfa.sirh.dto.candidature.CandidatureDTO;
import com.pfa.sirh.entity.Candidature;
import com.pfa.sirh.entity.Competence;
import com.pfa.sirh.service.CandidatService;
import com.pfa.sirh.service.CandidatureService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;

@RestController
@RequestMapping("/api/candidatures")
@RequiredArgsConstructor
public class CandidatureController {

    private final CandidatureService candidatureService;
    private final CandidatService candidatService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR', 'CANDIDAT')")
    public ResponseEntity<CandidatureDTO> soumettre(@Valid @RequestBody CandidatureCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(candidatureService.soumettre(dto));
    }

    @PutMapping("/{id}/valider")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<CandidatureDTO> valider(@PathVariable Long id) {
        return ResponseEntity.ok(candidatureService.valider(id));
    }

    @PutMapping("/{id}/rejeter")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<CandidatureDTO> rejeter(@PathVariable Long id) {
        return ResponseEntity.ok(candidatureService.rejeter(id));
    }

    @PostMapping("/{id}/transformer")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<String> transformerEnEmploye(@PathVariable Long id) {
        return ResponseEntity.ok(candidatureService.transformerEnEmploye(id));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<CandidatureDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(candidatureService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<List<CandidatureDTO>> getAll() {
        return ResponseEntity.ok(candidatureService.getAll());
    }

    @GetMapping("/offre/{offreId}")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<List<CandidatureDTO>> getByOffre(@PathVariable Long offreId) {
        return ResponseEntity.ok(candidatureService.getByOffre(offreId));
    }

    @GetMapping("/candidat/{candidatId}")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR', 'CANDIDAT')")
    public ResponseEntity<List<CandidatureDTO>> getByCandidat(@PathVariable Long candidatId, Authentication authentication) {
        boolean isCandidatOnly = authentication.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_CANDIDAT"))
            && authentication.getAuthorities().stream()
            .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN_RH") || a.getAuthority().equals("ROLE_RECRUTEUR"));
        if (isCandidatOnly) {
            Long monId = candidatService.getMonProfil(authentication.getName()).getId();
            if (!monId.equals(candidatId)) {
                throw new AccessDeniedException("Accès refusé aux candidatures d'un autre candidat.");
            }
        }
        return ResponseEntity.ok(candidatureService.getByCandidat(candidatId));
    }
    // GET /api/candidatures/{id}/gpec
    @GetMapping("/{id}/gpec")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<java.util.Map<String, Object>> getGPEC(@PathVariable Long id) {
        return ResponseEntity.ok(candidatureService.getGPEC(id));
    }
}