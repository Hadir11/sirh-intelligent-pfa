package com.pfa.sirh.controller;

import com.pfa.sirh.entity.Candidat;
import com.pfa.sirh.entity.Candidature;
import com.pfa.sirh.entity.OffreEmploi;
import com.pfa.sirh.entity.enums.StatutCandidature;
import com.pfa.sirh.repository.CandidatRepository;
import com.pfa.sirh.repository.CandidatureRepository;
import com.pfa.sirh.repository.OffreEmploiRepository;
import com.pfa.sirh.service.MatchingGlobalService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Set;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import com.pfa.sirh.service.IAService;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@RestController
@RequestMapping("/api/matching")
@RequiredArgsConstructor
public class MatchingGlobalController {

    private final MatchingGlobalService matchingService;
    private final CandidatRepository   candidatRepo;
    private final OffreEmploiRepository offreRepo;
    private final CandidatureRepository candidatureRepo;
    private final IAService iaService;

    // Calculer le matching global
    @GetMapping("/global")
    @PreAuthorize("hasAnyRole('ADMIN_RH','RECRUTEUR')")
    public ResponseEntity<Map<String, Object>> getMatchingGlobal() {
        return ResponseEntity.ok(matchingService.calculerMatchingGlobal());
    }

    // Envoyer les propositions approuvées
    @PostMapping("/envoyer-propositions")
    @PreAuthorize("hasAnyRole('ADMIN_RH','RECRUTEUR')")
    public ResponseEntity<String> envoyerPropositions(
            @RequestBody List<Map<String, Object>> propositions) {
        matchingService.envoyerPropositions(propositions);
        return ResponseEntity.ok(propositions.size() + " proposition(s) envoyée(s)");
    }

    // Réponse du candidat (lien email) — PUBLIC
    @GetMapping("/repondre")
    public ResponseEntity<String> repondre(
            @RequestParam String token,
            @RequestParam String reponse,
            @RequestParam(required = false) Long offreId,
            @RequestParam(required = false) Long candidatId) {

        if ("NON".equalsIgnoreCase(reponse)) {
            return ResponseEntity.ok(
                "Merci pour votre retour. Votre décision a bien été enregistrée.");
        }

        if (offreId == null || candidatId == null) {
            return ResponseEntity.badRequest().body("Paramètres manquants.");
        }

        // Créer la candidature automatiquement
        Candidat candidat = candidatRepo.findById(candidatId)
            .orElseThrow(() -> new EntityNotFoundException("Candidat introuvable"));
        OffreEmploi offre = offreRepo.findById(offreId)
            .orElseThrow(() -> new EntityNotFoundException("Offre introuvable"));

        // Vérifier doublon
        if (candidatureRepo.findByOffreIdAndCandidatId(offreId, candidatId).isPresent()) {
            return ResponseEntity.ok("Vous avez déjà une candidature pour cette offre.");
        }

        Candidature candidature = Candidature.builder()
            .dateSoumission(LocalDateTime.now())
            .statut(StatutCandidature.EN_ATTENTE)
            .surqualifie(false)
            .commentaireIA("Candidature créée via matching global IA.")
            .offre(offre)
            .candidat(candidat)
            .build();

        candidatureRepo.save(candidature);
        try {

    Set<com.pfa.sirh.entity.Competence> competencesPoste =
            offre.getPoste() != null
                    ? offre.getPoste().getCompetencesRequises()
                    : new java.util.HashSet<>();


    Set<com.pfa.sirh.entity.Competence> competencesCandidat =
            candidat.getCompetences();


    log.info(
            "Calcul NLP -> candidat : {} compétences | poste : {} compétences",
            competencesCandidat.size(),
            competencesPoste.size()
    );


    Map<String, Object> scoreResult =
            iaService.calculerScoreMatching(

                    competencesPoste,
                    competencesCandidat,
                    offre.getPoste() != null
                            ? offre.getPoste().getIntitule()
                            : "",

                    offre.getPoste() != null
                            ? offre.getPoste().getNiveau()
                            : "",
                            candidat.getAnneesExperience()

            );


    log.info("Résultat IA : {}", scoreResult);


    Object scoreObj = scoreResult.get("score");


    if (scoreObj != null) {

        candidature.setScoreMatchingNLP(
                ((Number) scoreObj).doubleValue()
        );

    }


    candidature.setSurqualifie(
            (Boolean) scoreResult.getOrDefault(
                    "surqualifie",
                    false
            )
    );

Candidature saved = candidatureRepo.save(candidature);
    String commentaire = (String) scoreResult.getOrDefault("commentaireIA", "");

// 🎯 Préfixez avec la balise pour repérer la candidature plus tard
saved.setCommentaireIA("[MATCHING_IA] " + commentaire); 

candidatureRepo.save(saved);


} catch (Exception e) {

    log.error(
            "Erreur calcul NLP : {}",
            e.getMessage(),
            e
    );

}
        return ResponseEntity.ok(
            "🎉 Parfait ! Votre candidature pour le poste \"" + offre.getTitre() +
            "\" a bien été enregistrée. Vous serez contacté(e) pour la suite du processus.");
    }
}