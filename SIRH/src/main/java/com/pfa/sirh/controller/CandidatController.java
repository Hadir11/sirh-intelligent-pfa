package com.pfa.sirh.controller;

import com.pfa.sirh.dto.candidat.CandidatCreateDTO;
import com.pfa.sirh.dto.candidat.CandidatDTO;
import com.pfa.sirh.service.CandidatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/candidats")
@RequiredArgsConstructor
public class CandidatController {

    private final CandidatService candidatService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR', 'CANDIDAT')")
    public ResponseEntity<CandidatDTO> creer(@Valid @RequestBody CandidatCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(candidatService.creer(dto));
    }

    @PostMapping("/{id}/upload-cv")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR', 'CANDIDAT')")
    public ResponseEntity<CandidatDTO> uploadCV(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(candidatService.uploadCV(id, file));
    }

    @GetMapping("/moi")
    @PreAuthorize("hasAnyRole('CANDIDAT', 'ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<CandidatDTO> getMonProfil(Authentication authentication) {
        return ResponseEntity.ok(candidatService.getMonProfil(authentication.getName()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<CandidatDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(candidatService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<List<CandidatDTO>> getAll() {
        return ResponseEntity.ok(candidatService.getAll());
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN_RH', 'RECRUTEUR')")
    public ResponseEntity<List<CandidatDTO>> rechercher(@RequestParam String keyword) {
        return ResponseEntity.ok(candidatService.rechercher(keyword));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_RH')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        candidatService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}