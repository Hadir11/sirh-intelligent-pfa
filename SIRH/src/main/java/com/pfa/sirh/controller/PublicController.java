package com.pfa.sirh.controller;

import com.pfa.sirh.dto.offre.OffreEmploiDTO;
import com.pfa.sirh.dto.public_.PostulerDTO;
import com.pfa.sirh.dto.public_.PostulerResponseDTO;
import com.pfa.sirh.entity.Candidat;
import com.pfa.sirh.entity.enums.StatutOffre;
import com.pfa.sirh.service.CandidaturePubliqueService;
import com.pfa.sirh.service.OffreEmploiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final OffreEmploiService        offreService;
    private final CandidaturePubliqueService candidaturePubliqueService;
    private final com.pfa.sirh.repository.CandidatRepository candidatRepo;

    // Offres ouvertes — accessible sans authentification
    @GetMapping("/offres")
    public ResponseEntity<List<OffreEmploiDTO>> getOffresOuvertes() {
        return ResponseEntity.ok(
            offreService.getAll().stream()
                .filter(o -> o.getStatut() == StatutOffre.OUVERTE)
                .collect(Collectors.toList())
        );
    }

    @GetMapping("/offres/{id}")
    public ResponseEntity<OffreEmploiDTO> getOffreById(@PathVariable Long id) {
        return ResponseEntity.ok(offreService.getById(id));
    }

    // Soumettre une candidature avec CV — accessible sans authentification
    @PostMapping(value = "/postuler", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostulerResponseDTO> postuler(
            @RequestPart("data") @Valid PostulerDTO dto,
            @RequestPart("cv") MultipartFile cvFile,
            @RequestPart(value = "photo", required = false) MultipartFile photoFile) throws IOException {
        return ResponseEntity.ok(candidaturePubliqueService.postuler(dto, cvFile, photoFile));
    }
    @GetMapping("/photo/candidat/{candidatId}")
    public ResponseEntity<org.springframework.core.io.Resource> telechargerPhoto(
            @PathVariable Long candidatId) {
        try {
            Candidat candidat = candidatRepo.findById(candidatId).orElse(null);
            if (candidat == null || candidat.getPhotoPath() == null) {
                return ResponseEntity.notFound().build();
            }
            java.nio.file.Path filePath = java.nio.file.Paths.get(candidat.getPhotoPath());
            org.springframework.core.io.Resource resource =
                new org.springframework.core.io.FileSystemResource(filePath.toFile());
            if (!resource.exists()) return ResponseEntity.notFound().build();

            return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    @GetMapping("/cv/candidat/{candidatId}/offre/{offreId}")
    public ResponseEntity<org.springframework.core.io.Resource> telechargerCV(
            @PathVariable Long candidatId,
            @PathVariable Long offreId) {
        try {
            com.pfa.sirh.entity.Candidat candidat = candidatRepo.findById(candidatId)
                .orElse(null);

            if (candidat == null || candidat.getCvPath() == null) {
                return ResponseEntity.notFound().build();
            }

            java.nio.file.Path filePath = java.nio.file.Paths.get(candidat.getCvPath());
            org.springframework.core.io.Resource resource =
                new org.springframework.core.io.FileSystemResource(filePath.toFile());

            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.APPLICATION_PDF)
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                    "inline; filename=\"cv_" + candidat.getPrenom() + "_"
                        + candidat.getNom() + ".pdf\"")
                .body(resource);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}