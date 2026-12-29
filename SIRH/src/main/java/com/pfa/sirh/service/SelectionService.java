package com.pfa.sirh.service;

import com.pfa.sirh.dto.selection.ClassementDTO;
import com.pfa.sirh.entity.*;
import com.pfa.sirh.entity.enums.*;
import com.pfa.sirh.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SelectionService {

    private final CandidatureRepository candidatureRepo;
    private final EntretienRepository   entretienRepo;
    private final OffreEmploiRepository offreRepo;
    private final EmployeRepository     employeRepo;
    private final UtilisateurRepository utilisateurRepo;
    private final EmailService          emailService;

    @Value("${sirh.selection.nlp-weight:0.30}")
    private double nlpWeight;

    @Value("${sirh.selection.note-weight:0.70}")
    private double noteWeight;

    @Value("${sirh.selection.confirmation-days:4}")
    private int confirmationDays;

    @Transactional(readOnly = true)
public boolean tousEntretiensTermines(Long offreId) {
    List<Candidature> candidatures = candidatureRepo.findByOffreId(offreId)
        .stream()
        .filter(c -> c.getStatut() != StatutCandidature.REJETEE)
        .collect(Collectors.toList());

    if (candidatures.isEmpty()) return false;

    // Garder uniquement les candidats qui ont au moins un entretien
    List<Candidature> avecEntretiens = candidatures.stream()
        .filter(c -> !entretienRepo.findByCandidatureId(c.getId()).isEmpty())
        .collect(Collectors.toList());

    // Il faut au moins un candidat avec des entretiens
    if (avecEntretiens.isEmpty()) return false;

    for (Candidature c : avecEntretiens) {
        List<Entretien> entretiens = entretienRepo.findByCandidatureId(c.getId());

        boolean aDesEntretiensPlanifies = entretiens.stream()
            .anyMatch(e -> e.getStatut() == StatutEntretien.PLANIFIE);
        if (aDesEntretiensPlanifies) {
            log.debug("Candidature {} : entretien(s) encore planifié(s)", c.getId());
            return false;
        }

        boolean aDesNotesMisssantes = entretiens.stream()
            .filter(e -> e.getStatut() == StatutEntretien.TERMINE)
            .anyMatch(e -> e.getNoteGlobale() == null);
        if (aDesNotesMisssantes) {
            log.debug("Candidature {} : entretien(s) sans note", c.getId());
            return false;
        }
    }

    return true;
}

    // ── Calculer le classement ────────────────────────────
    @Transactional(readOnly = true)
    public List<ClassementDTO> calculerClassement(Long offreId) {

        if (!tousEntretiensTermines(offreId)) {
            throw new RuntimeException(
                "Impossible de calculer le classement : tous les entretiens doivent " +
                "être terminés et notés pour tous les candidats non rejetés.");
        }

        OffreEmploi offre = offreRepo.findById(offreId)
            .orElseThrow(() -> new EntityNotFoundException("Offre introuvable"));

        int nombrePostes = offre.getNombreCandidatsNecessaires() != null
    ? offre.getNombreCandidatsNecessaires()
    : 1;

        List<Candidature> candidatures = candidatureRepo.findByOffreId(offreId)
    .stream()
    .filter(c -> c.getStatut() != StatutCandidature.REJETEE)
    .filter(c -> !entretienRepo.findByCandidatureId(c.getId()).isEmpty())
    .collect(Collectors.toList());

        List<ClassementDTO> classement = candidatures.stream().map(c -> {
            double scoreNLP = c.getScoreMatchingNLP() != null
                ? c.getScoreMatchingNLP() : 0.0;

            List<Entretien> entretiens = entretienRepo.findByCandidatureId(c.getId());
            double avgNote = entretiens.stream()
                .filter(e -> e.getNoteGlobale() != null)
                .mapToDouble(Entretien::getNoteGlobale)
                .average().orElse(0.0);

            // Note sur 20 → normalisée sur 100
            double scoreNormalise = avgNote * 5.0;

            // Score final : 30% NLP + 70% entretiens
            double scoreFinal = (scoreNLP * nlpWeight) + (scoreNormalise * noteWeight);

            return ClassementDTO.builder()
                .candidatureId(c.getId())
                .candidatId(c.getCandidat().getId())
                .candidatNomComplet(c.getCandidat().getPrenom() + " " + c.getCandidat().getNom())
                .candidatEmail(c.getCandidat().getEmail())
                .scoreNLP(Math.round(scoreNLP * 10.0) / 10.0)
                .scoreMoyenEntretiens(Math.round(avgNote * 100.0) / 100.0)
                .scoreNormalise(Math.round(scoreNormalise * 10.0) / 10.0)
                .scoreFinal(Math.round(scoreFinal * 10.0) / 10.0)
                .reponse(c.getReponse())
                .selectionne(c.getSelectionne())
                .cvDisponible(c.getCandidat().getCvPath() != null)
                .build();
        })
        .sorted(Comparator.comparingDouble(ClassementDTO::getScoreFinal).reversed())
        .collect(Collectors.toList());

        // Assigner les rangs + marquer la liste principale
        for (int i = 0; i < classement.size(); i++) {
            classement.get(i).setRang(i + 1);
            classement.get(i).setDansListePrincipale(i < nombrePostes);
        }

        return classement;
    }

// ── Lancer la sélection ───────────────────────────────
public void lancerSelection(Long offreId) {

    OffreEmploi offre = offreRepo.findById(offreId)
        .orElseThrow(() -> new EntityNotFoundException("Offre introuvable"));

    int nombrePostes = offre.getNombreCandidatsNecessaires() != null
    ? offre.getNombreCandidatsNecessaires()
    : 1;

    List<ClassementDTO> classement = calculerClassement(offreId);

    // Vérifier qu'on n'a pas déjà lancé la sélection
    boolean dejaDemarre = classement.stream()
        .anyMatch(dto -> Boolean.TRUE.equals(dto.getSelectionne()));

    if (dejaDemarre) {
        throw new RuntimeException("La sélection a déjà été lancée pour cette offre.");
    }

    // Persister les scores et rangs pour tous les candidats
    for (ClassementDTO dto : classement) {
        Candidature c = candidatureRepo.findById(dto.getCandidatureId()).orElseThrow();
        c.setScoreFinal(dto.getScoreFinal());
        c.setRangClassement(dto.getRang());
        candidatureRepo.save(c);
    }

    // Envoyer les emails aux N premiers (liste principale)
    List<ClassementDTO> selectionnes = classement.stream()
        .limit(nombrePostes)
        .collect(Collectors.toList());

    for (ClassementDTO dto : selectionnes) {
        Candidature c = candidatureRepo.findById(dto.getCandidatureId()).orElseThrow();

        String token = UUID.randomUUID().toString();

        c.setSelectionne(true);
        c.setTokenConfirmation(token);
        c.setConfirmationEnvoyeeAt(LocalDateTime.now());
        c.setReponse(ReponseSelection.EN_ATTENTE);

        candidatureRepo.save(c);

        try {
            emailService.envoyerEmailConfirmation(c, offre, token);
        } catch (Exception e) {
            log.warn("Email confirmation non envoyé à {} : {}",
                c.getCandidat().getEmail(), e.getMessage());
        }
    }


log.info(
    "Sélection offre {} : {} candidat(s) notifié(s) — refus envoyés après confirmation finale",
    offreId,
    selectionnes.size()
);}


    public String traiterReponse(String token, String reponseStr) {

    Candidature candidature = candidatureRepo.findByTokenConfirmation(token)
        .orElseThrow(() -> new RuntimeException("Lien invalide ou expiré."));

    if (candidature.getReponse() != ReponseSelection.EN_ATTENTE) {
        return "Vous avez déjà répondu à cette invitation.";
    }

    ReponseSelection reponse;
    try {
        reponse = ReponseSelection.valueOf(reponseStr.toUpperCase());
    } catch (IllegalArgumentException e) {
        throw new RuntimeException("Réponse invalide : " + reponseStr);
    }

    candidature.setReponse(reponse);
    candidature.setDateReponse(LocalDateTime.now());

if (reponse == ReponseSelection.ACCEPTE) {

    transformerEnEmploye(candidature);
    candidatureRepo.save(candidature);

    log.info("Candidat {} a ACCEPTÉ",
        candidature.getCandidat().getEmail());

    // Retirer le candidat de ses autres candidatures
    retirerAutresCandidatures(candidature);

    // Vérifier si tous les postes sont pourvus
    verifierEtFinaliserSeulement(candidature.getOffre().getId());

    return "🎉 Félicitations ! Votre acceptation a été enregistrée. " +
           "Vous êtes maintenant intégré(e) dans notre équipe.";

}else {

        candidatureRepo.save(candidature);

        log.info("Candidat {} a REFUSÉ — proposition au suivant",
            candidature.getCandidat().getEmail());

        // Seulement en cas de refus
        proposerAuSuivant(
            candidature.getOffre().getId(),
            candidature.getRangClassement());

        return "Votre décision a bien été enregistrée. Merci pour votre participation.";
    }
}
private void retirerAutresCandidatures(Candidature candidatureAcceptee) {

    Long candidatId = candidatureAcceptee.getCandidat().getId();
    Long offreAccepteeId = candidatureAcceptee.getOffre().getId();

    List<Candidature> autres = candidatureRepo.findByCandidatId(candidatId)
            .stream()
            .filter(c -> !c.getOffre().getId().equals(offreAccepteeId))
            .filter(c -> c.getStatut() != StatutCandidature.REJETEE)
            .collect(Collectors.toList());

    for (Candidature autre : autres) {

        autre.setStatut(StatutCandidature.REJETEE);
        autre.setReponse(ReponseSelection.REFUSE);

        candidatureRepo.save(autre);

        try {

            emailService.envoyerEmailRefus(
                    autre,
                    autre.getOffre()
            );

        } catch (Exception e) {

            log.warn(
                    "Email refus (retrait autre offre) non envoyé : {}",
                    e.getMessage()
            );

        }

        log.info(
                "Candidature {} retirée automatiquement (candidat déjà accepté ailleurs)",
                autre.getId()
        );
    }
}
// ── Vérifier si tous les postes sont pourvus — sans proposer au suivant ──
private void verifierEtFinaliserSeulement(Long offreId) {

    OffreEmploi offre = offreRepo.findById(offreId).orElseThrow();

    int nombrePostes = getNombrePostes(offre);

    long placesAcceptees = candidatureRepo.findByOffreId(offreId)
        .stream()
        .filter(c -> c.getReponse() == ReponseSelection.ACCEPTE)
        .count();

    log.info(
        "Vérification finale offre {} : {}/{} postes pourvus",
        offreId,
        placesAcceptees,
        nombrePostes
    );

    if (placesAcceptees >= nombrePostes) {
        finaliserOffre(offreId, offre);
    }

    // Sinon on attend les autres réponses
}

    // ── Scheduler : confirmations expirées (toutes les heures) ──
    @Scheduled(fixedRate = 3_600_000)
    public void verifierConfirmationsExpirees() {
        LocalDateTime deadline = LocalDateTime.now().minusDays(confirmationDays);
        List<Candidature> expirees = candidatureRepo
            .findByReponseAndConfirmationEnvoyeeAtBefore(ReponseSelection.EN_ATTENTE, deadline);

        for (Candidature c : expirees) {
            log.info("Délai expiré pour candidature {} ({})",
                c.getId(), c.getCandidat().getEmail());
            c.setReponse(ReponseSelection.EXPIRE);
            candidatureRepo.save(c);
            proposerAuSuivant(c.getOffre().getId(), c.getRangClassement());
        }

        if (!expirees.isEmpty()) {
            log.info("{} confirmation(s) expirée(s) traitée(s)", expirees.size());
        }
    }

    // ── Proposer au candidat suivant ──────────────────────
    private void proposerAuSuivant(Long offreId, Integer rangActuel) {
        OffreEmploi offre = offreRepo.findById(offreId).orElseThrow();
        int nombrePostes = offre.getNombreCandidatsNecessaires() != null
    ? offre.getNombreCandidatsNecessaires()
    : 1;

        long placesOccupees = candidatureRepo.findByOffreId(offreId).stream()
            .filter(c -> c.getReponse() == ReponseSelection.ACCEPTE)
            .count();

        log.info(
    "proposerAuSuivant: offreId={}, rangActuel={}, places={}/{}",
    offreId,
    rangActuel,
    placesOccupees,
    nombrePostes
);

        if (placesOccupees >= nombrePostes) {
            verifierEtFinaliserOffre(offreId);
            return;
        }

        List<Candidature> toutes = candidatureRepo.findByOffreId(offreId);
        toutes.forEach(c ->
    log.info(
        "  Candidature id={} rang={} selectionne={} statut={} reponse={}",
        c.getId(),
        c.getRangClassement(),
        c.getSelectionne(),
        c.getStatut(),
        c.getReponse()
    )
);
        boolean suivantTrouve = toutes.stream()
            .filter(c -> c.getRangClassement() != null
                      && c.getRangClassement() > rangActuel
                      && !Boolean.TRUE.equals(c.getSelectionne())
                      && c.getStatut() != StatutCandidature.REJETEE)
            .min(Comparator.comparingInt(Candidature::getRangClassement))
            .map(next -> {
                String token = UUID.randomUUID().toString();
                next.setSelectionne(true);
                next.setTokenConfirmation(token);
                next.setConfirmationEnvoyeeAt(LocalDateTime.now());
                next.setReponse(ReponseSelection.EN_ATTENTE);
                candidatureRepo.save(next);
                emailService.envoyerEmailConfirmation(next, offre, token);
                log.info("Offre proposée au candidat rang {} : {}",
                    next.getRangClassement(), next.getCandidat().getEmail());
                return true;
            })
            .orElse(false);

        if (!suivantTrouve) {
            // Liste épuisée — envoyer les refus aux non sélectionnés restants
            log.info("Liste épuisée pour offre {} — envoi emails de refus", offreId);
            toutes.stream()
                .filter(c -> !Boolean.TRUE.equals(c.getSelectionne())&& c.getStatut() != StatutCandidature.REJETEE)
                .forEach(c -> {
                    c.setStatut(StatutCandidature.REJETEE);
                    c.setReponse(ReponseSelection.REFUSE);
                    candidatureRepo.save(c);
                    try {
                        emailService.envoyerEmailRefus(c, offre);
                    } catch (Exception ex) {
                        log.warn("Email refus non envoyé : {}", ex.getMessage());
                    }
                });
        }
    }
private void verifierEtFinaliserOffre(Long offreId) {

    OffreEmploi offre = offreRepo.findById(offreId).orElseThrow();

    int nombrePostes = getNombrePostes(offre);

    long placesAcceptees = candidatureRepo.findByOffreId(offreId)
        .stream()
        .filter(c -> c.getReponse() == ReponseSelection.ACCEPTE)
        .count();

    if (placesAcceptees >= nombrePostes) {

        finaliserOffre(offreId, offre);

    } else {

        proposerAuSuivant(offreId, 0);

    }
}
// ── Finalisation de l'offre (refus des non sélectionnés + clôture) ───────
private void finaliserOffre(Long offreId, OffreEmploi offre) {

    log.info(
        "Finalisation offre {} — envoi emails de refus aux non sélectionnés",
        offreId
    );

    candidatureRepo.findByOffreId(offreId)
        .stream()
        .filter(c -> !Boolean.TRUE.equals(c.getSelectionne())
        && c.getStatut() != StatutCandidature.REJETEE)
        .forEach(c -> {

            c.setStatut(StatutCandidature.REJETEE);
            c.setReponse(ReponseSelection.REFUSE);

            candidatureRepo.save(c);

            try {
                emailService.envoyerEmailRefus(c, offre);
            } catch (Exception e) {
                log.warn(
                    "Email refus non envoyé à {} : {}",
                    c.getCandidat().getEmail(),
                    e.getMessage()
                );
            }
        });

    offre.setStatut(StatutOffre.CLOTUREE);
    offreRepo.save(offre);
    log.info("Offre {} clôturée automatiquement", offreId);
}
private int getNombrePostes(OffreEmploi offre) {
        if (offre.getNombreCandidatsNecessaires() != null
                && offre.getNombreCandidatsNecessaires() > 0) {
            return offre.getNombreCandidatsNecessaires();
        }
        return 1;
    }
    // ── Transformer en employé ────────────────────────────
    private void transformerEnEmploye(Candidature candidature) {

        Candidat candidat = candidature.getCandidat();

        if (employeRepo.findByUtilisateurId(candidat.getUtilisateur().getId()).isPresent()) {
            log.warn("Candidat {} est déjà employé — transformation ignorée",
                candidat.getEmail());
            return;
        }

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
            .competences(new HashSet<>(candidat.getCompetences()))
            .build();

        Utilisateur utilisateur = candidat.getUtilisateur();
        utilisateur.setRole(Role.EMPLOYE);
        utilisateurRepo.save(utilisateur);
        employeRepo.save(employe);

        candidature.setStatut(StatutCandidature.VALIDEE);

        log.info("✅ Candidat {} transformé en employé {} — département : {}",
            candidat.getEmail(), matricule,
            employe.getDepartement() != null
                ? employe.getDepartement().getNom() : "non défini");
    }
}