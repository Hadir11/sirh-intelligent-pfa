package com.pfa.sirh.service;

import com.pfa.sirh.dto.candidat.CandidatCreateDTO;
import com.pfa.sirh.dto.candidat.CandidatDTO;
import com.pfa.sirh.entity.Candidat;
import com.pfa.sirh.entity.Competence;
import com.pfa.sirh.entity.Utilisateur;
import com.pfa.sirh.repository.CandidatRepository;
import com.pfa.sirh.repository.CompetenceRepository;
import com.pfa.sirh.repository.UtilisateurRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CandidatService {

    private final CandidatRepository candidatRepo;
    private final UtilisateurRepository utilisateurRepo;
    private final CompetenceRepository competenceRepo;
    private final IAService iaService;
    @Value("${sirh.upload.cv-dir:uploads/cvs}")
    private String cvUploadDir;

    public CandidatDTO creer(CandidatCreateDTO dto) {
        if (candidatRepo.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Un candidat avec l'email '" + dto.getEmail() + "' existe déjà");
        }

        Utilisateur utilisateur = utilisateurRepo.findById(dto.getUtilisateurId())
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));

        Candidat candidat = Candidat.builder()
            .nom(dto.getNom())
            .prenom(dto.getPrenom())
            .email(dto.getEmail())
            .telephone(dto.getTelephone())
            .datePostulation(dto.getDatePostulation() != null ? dto.getDatePostulation() : LocalDate.now())
            .utilisateur(utilisateur)
            .build();

        return toDTO(candidatRepo.save(candidat));
    }

    // ── UPLOAD CV ────────────────────────────────────────────
    public CandidatDTO uploadCV(Long candidatId, MultipartFile file) throws IOException {

        Candidat candidat = candidatRepo.findById(candidatId)
            .orElseThrow(() -> new EntityNotFoundException("Candidat introuvable : " + candidatId));

        if (file.isEmpty()) {
            throw new RuntimeException("Le fichier CV est vide");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".pdf")) {
            throw new RuntimeException("Seuls les fichiers PDF sont acceptés");
        }

        // Créer le dossier si nécessaire
        Path uploadPath = Paths.get(cvUploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Sauvegarder le fichier
        String filename = "candidat_" + candidatId + "_cv.pdf";
        Path filePath = uploadPath.resolve(filename);
        Files.write(filePath, file.getBytes());

        candidat.setCvPath(filePath.toString());
        candidatRepo.save(candidat);

        log.info("CV uploadé pour le candidat {} : {}", candidatId, filePath);

// ── Extraction des compétences depuis le CV via IA ────────────────────
try {
    Set<Competence> toutesCompetences = new HashSet<>(competenceRepo.findAll());

    Map<String, Object> extraction = iaService.extraireCompetencesCV(
        file.getBytes(),
        filename,
        toutesCompetences
    );

    @SuppressWarnings("unchecked")
    List<Map<String, Object>> detectees =
        (List<Map<String, Object>>) extraction.getOrDefault(
            "competencesDetectees",
            new ArrayList<>()
        );

    if (!detectees.isEmpty()) {

        Set<Long> ids = detectees.stream()
            .map(m -> Long.valueOf(m.get("id").toString()))
            .collect(Collectors.toSet());

        Set<Competence> competencesDetectees =
            new HashSet<>(competenceRepo.findAllById(ids));

        candidat.getCompetences().addAll(competencesDetectees);

        candidatRepo.save(candidat);

        log.info("{} compétence(s) extraites du CV du candidat {}",
                detectees.size(),
                candidatId);
    }

} catch (Exception e) {
    log.warn("Extraction compétences CV non effectuée : {}", e.getMessage());
}
        return toDTO(candidat);
    }

    // ── ASSOCIER COMPÉTENCES (appelé par le futur microservice) ──
    public void associerCompetences(Long candidatId, Set<Long> competenceIds) {
        Candidat candidat = candidatRepo.findById(candidatId)
            .orElseThrow(() -> new EntityNotFoundException("Candidat introuvable : " + candidatId));

        Set<Competence> competences = new HashSet<>(competenceRepo.findAllById(competenceIds));
        candidat.setCompetences(competences);
        candidatRepo.save(candidat);
    }

    public CandidatDTO getMonProfil(String email) {
        Candidat candidat = candidatRepo.findByUtilisateurEmail(email)
            .or(() -> candidatRepo.findByEmail(email))
            .orElseThrow(() -> new EntityNotFoundException("Profil candidat introuvable pour : " + email));
        if (candidat.getUtilisateur() == null) {
            utilisateurRepo.findByEmail(email).ifPresent(u -> {
                candidat.setUtilisateur(u);
                candidatRepo.save(candidat);
            });
        }
        return toDTO(candidat);
    }

    @Transactional(readOnly = true)
    public CandidatDTO getById(Long id) {
        return toDTO(candidatRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Candidat introuvable : " + id)));
    }

    @Transactional(readOnly = true)
    public List<CandidatDTO> getAll() {
        return candidatRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CandidatDTO> rechercher(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return getAll();
        return candidatRepo.searchByKeyword(keyword.trim()).stream().map(this::toDTO).collect(Collectors.toList());
    }

    public void supprimer(Long id) {
        if (!candidatRepo.existsById(id)) {
            throw new EntityNotFoundException("Candidat introuvable : " + id);
        }
        candidatRepo.deleteById(id);
    }

    private CandidatDTO toDTO(Candidat c) {
        return CandidatDTO.builder()
            .id(c.getId())
            .nom(c.getNom())
            .prenom(c.getPrenom())
            .email(c.getEmail())
            .telephone(c.getTelephone())
            .datePostulation(c.getDatePostulation())
            .cvPath(c.getCvPath())
            .cvDisponible(c.getCvPath() != null && !c.getCvPath().isBlank())
            .utilisateurId(c.getUtilisateur() != null ? c.getUtilisateur().getId() : null)
            .competences(c.getCompetences() != null
                ? c.getCompetences().stream().map(Competence::getLibelle).collect(Collectors.toSet())
                : new HashSet<>())
            .situationFamiliale(c.getSituationFamiliale())
            .anneesExperience(c.getAnneesExperience())
            .photoPath(c.getPhotoPath())
            .photoDisponible(c.getPhotoPath() != null)
                .build();
    }
}