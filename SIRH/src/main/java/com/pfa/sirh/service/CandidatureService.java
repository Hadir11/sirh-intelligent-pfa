package com.pfa.sirh.service;

import com.pfa.sirh.dto.candidature.CandidatureCreateDTO;
import com.pfa.sirh.dto.candidature.CandidatureDTO;
import com.pfa.sirh.entity.*;
import com.pfa.sirh.entity.enums.Role;
import com.pfa.sirh.entity.enums.StatutCandidature;
import com.pfa.sirh.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CandidatureService {

    private final CandidatureRepository candidatureRepo;
    private final OffreEmploiRepository offreRepo;
    private final CandidatRepository candidatRepo;
    private final EmployeRepository employeRepo;
    private final UtilisateurRepository utilisateurRepo;
    private final EntretienRepository entretienRepo;
    private final IAService iaService;
    
    public CandidatureDTO soumettre(CandidatureCreateDTO dto) {

        OffreEmploi offre = offreRepo.findById(dto.getOffreId())
            .orElseThrow(() -> new EntityNotFoundException("Offre introuvable"));

        Candidat candidat = candidatRepo.findById(dto.getCandidatId())
            .orElseThrow(() -> new EntityNotFoundException("Candidat introuvable"));

        // Vérifier doublon
        candidatureRepo.findByOffreIdAndCandidatId(dto.getOffreId(), dto.getCandidatId())
            .ifPresent(c -> { throw new RuntimeException("Ce candidat a déjà postulé à cette offre"); });

        Candidature candidature = Candidature.builder()
            .dateSoumission(LocalDateTime.now())
            .statut(StatutCandidature.EN_ATTENTE)
            .surqualifie(false)
            .offre(offre)
            .candidat(candidat)
            .build();

        Candidature saved = candidatureRepo.save(candidature);
// Calcul du score NLP via microservice Python (asynchrone — ne bloque pas si IA hors ligne)
try {
    Set<Competence> competencesPoste = offre.getPoste() != null
        ? offre.getPoste().getCompetencesRequises() : new HashSet<>();
    Set<Competence> competencesCandidat = candidat.getCompetences();

    Map<String, Object> scoreResult = iaService.calculerScoreMatching(
        competencesPoste,
        competencesCandidat,
        offre.getPoste() != null ? offre.getPoste().getIntitule() : "",
        offre.getPoste() != null ? offre.getPoste().getNiveau() : "",
        candidat.getAnneesExperience()
    );

    Object scoreObj = scoreResult.get("score");
    if (scoreObj != null) {
        saved.setScoreMatchingNLP(((Number) scoreObj).doubleValue());
    }
    saved.setSurqualifie((Boolean) scoreResult.getOrDefault("surqualifie", false));
    saved.setCommentaireIA((String) scoreResult.getOrDefault("commentaireIA", ""));
    candidatureRepo.save(saved);

} catch (Exception e) {
    log.warn("Score NLP non calculé pour candidature {} : {}", saved.getId(), e.getMessage());
}
        return toDTO(saved);
    }

    // ── VALIDER ───────────────────────────────────────────────
    public CandidatureDTO valider(Long id) {
        Candidature c = getCandidatureOrThrow(id);
        c.setStatut(StatutCandidature.VALIDEE);
        return toDTO(candidatureRepo.save(c));
    }

    // ── REJETER ───────────────────────────────────────────────
    public CandidatureDTO rejeter(Long id) {
        Candidature c = getCandidatureOrThrow(id);
        c.setStatut(StatutCandidature.REJETEE);
        return toDTO(candidatureRepo.save(c));
    }

    // ── TRANSFORMER CANDIDAT EN EMPLOYÉ ───────────────────────
    public String transformerEnEmploye(Long candidatureId) {

        Candidature candidature = getCandidatureOrThrow(candidatureId);

        if (candidature.getStatut() != StatutCandidature.VALIDEE) {
            throw new RuntimeException("La candidature doit être VALIDÉE avant transformation");
        }

        Candidat candidat = candidature.getCandidat();

        // Vérifier qu'il n'est pas déjà employé
        if (employeRepo.findByUtilisateurId(candidat.getUtilisateur().getId()).isPresent()) {
            throw new RuntimeException("Ce candidat est déjà employé dans le système");
        }

        // Générer un matricule automatique
        long count = employeRepo.count();
        String matricule = "EMP" + String.format("%03d", count + 1);

        Employe employe = Employe.builder()
            .matricule(matricule)
            .nom(candidat.getNom())
            .prenom(candidat.getPrenom())
            .telephone(candidat.getTelephone())
            .dateEmbauche(LocalDate.now())
            .utilisateur(candidat.getUtilisateur())
            .poste(candidature.getOffre().getPoste())
            .departement(candidature.getOffre().getPoste() != null
                ? candidature.getOffre().getPoste().getDepartement() : null)
            .candidatOrigine(candidat.getId())
            .competences(candidat.getCompetences())
            .build();

        // Changer le rôle Utilisateur de CANDIDAT → EMPLOYE
        Utilisateur utilisateur = candidat.getUtilisateur();
        utilisateur.setRole(Role.EMPLOYE);
        utilisateurRepo.save(utilisateur);

        employeRepo.save(employe);

        log.info("Candidat {} transformé en employé {}", candidat.getId(), matricule);

        return "Candidat " + candidat.getPrenom() + " " + candidat.getNom()
            + " transformé en employé avec le matricule " + matricule;
    }

    @Transactional(readOnly = true)
    public CandidatureDTO getById(Long id) {
        return toDTO(getCandidatureOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<CandidatureDTO> getAll() {
        return candidatureRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CandidatureDTO> getByOffre(Long offreId) {
        return candidatureRepo.findByOffreIdOrderByScoreDesc(offreId)
            .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CandidatureDTO> getByCandidat(Long candidatId) {
        return candidatureRepo.findByCandidatId(candidatId)
            .stream().map(this::toDTO).collect(Collectors.toList());
    }

    private Candidature getCandidatureOrThrow(Long id) {
        return candidatureRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Candidature introuvable : " + id));
    }

    private CandidatureDTO toDTO(Candidature c) {
        long nbEntretiens = entretienRepo.findByCandidatureId(c.getId()).size();
        boolean issuDuMatching = c.getCommentaireIA() != null && c.getCommentaireIA().contains("[MATCHING_IA]");
        return CandidatureDTO.builder()
            .id(c.getId())
            .dateSoumission(c.getDateSoumission())
            .statut(c.getStatut())
            .scoreMatchingNLP(c.getScoreMatchingNLP())
            .surqualifie(c.getSurqualifie())
            .commentaireIA(c.getCommentaireIA())
            .issuDuMatching(issuDuMatching)
            .offreId(c.getOffre() != null ? c.getOffre().getId() : null)
            .offreTitre(c.getOffre() != null ? c.getOffre().getTitre() : null)
            .candidatId(c.getCandidat() != null ? c.getCandidat().getId() : null)
            .candidatNomComplet(c.getCandidat() != null
                ? c.getCandidat().getPrenom() + " " + c.getCandidat().getNom() : null)
            .candidatEmail(c.getCandidat() != null ? c.getCandidat().getEmail() : null)
            .candidatCvDisponible(c.getCandidat() != null && c.getCandidat().getCvPath() != null)
            .nombreEntretiens((int) nbEntretiens)
            .candidatSituationFamiliale(c.getCandidat() != null ? c.getCandidat().getSituationFamiliale() : null)
            .candidatAnneesExperience(c.getCandidat() != null ? c.getCandidat().getAnneesExperience() : null)
            .candidatPhotoDisponible(c.getCandidat() != null && c.getCandidat().getPhotoPath() != null)
            .build();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getGPEC(Long candidatureId) {
        Candidature c = getCandidatureOrThrow(candidatureId);

        Set<Competence> competencesPoste = c.getOffre().getPoste() != null
            ? c.getOffre().getPoste().getCompetencesRequises() : new HashSet<>();
        Set<Competence> competencesCandidat = c.getCandidat().getCompetences();

        return iaService.getCompetencesManquantes(
            competencesPoste,
            competencesCandidat,
            c.getOffre().getPoste() != null ? c.getOffre().getPoste().getIntitule() : ""
        );
    }
}