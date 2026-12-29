package com.pfa.sirh.service;

import com.pfa.sirh.entity.Candidat;
import com.pfa.sirh.entity.Candidature;
import com.pfa.sirh.entity.Employe;
import com.pfa.sirh.entity.Entretien;
import com.pfa.sirh.entity.OffreEmploi;
import com.pfa.sirh.entity.Poste;
import com.pfa.sirh.entity.enums.TypeEntretien;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${spring.mail.from:${spring.mail.username}}")
    private String fromEmail;

    @Value("${sirh.app.base-url:http://localhost:8082}")
    private String baseUrl;

    @Value("${sirh.app.front-url:http://localhost:4200}")
    private String frontUrl;

    private boolean smtpConfigure(String destinataire) {
        if (mailUsername == null || mailUsername.isBlank()) {
            log.warn("SMTP non configuré (MAIL_USERNAME vide) — email ignoré pour {}", destinataire);
            return false;
        }
        return true;
    }

    private boolean envoyerMessage(String destinataire, String sujet, String corps, String typeEmail) {
        if (!smtpConfigure(destinataire)) return false;
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(destinataire);
            message.setSubject(sujet);
            message.setText(corps);
            mailSender.send(message);
            log.info("Email {} envoyé à {}", typeEmail, destinataire);
            return true;
        } catch (Exception e) {
            log.warn("Erreur envoi email {} à {} (action métier conservée) : {}", typeEmail, destinataire, e.getMessage());
            return false;
        }
    }

    public boolean envoyerEmailConfirmation(Candidature candidature, OffreEmploi offre, String token) {
        Candidat candidat = candidature.getCandidat();
        String acceptUrl = baseUrl + "/api/selection/confirmer?token=" + token + "&reponse=ACCEPTE";
        String refuseUrl = baseUrl + "/api/selection/confirmer?token=" + token + "&reponse=REFUSE";
        String posteLabel = offre.getPoste() != null ? offre.getPoste().getIntitule() : offre.getTitre();

        String body = String.format(
            "Bonjour %s %s,%n%n" +
            "Nous avons le plaisir de vous informer que vous avez été sélectionné(e) " +
            "à l'issue du processus de recrutement pour le poste de : %s.%n%n" +
            "Votre score final : %.1f / 100%n" +
            "Rang dans le classement : %d%n%n" +
            "Vous disposez de 4 jours pour confirmer votre intérêt.%n%n" +
            "✅ Accepter l'offre : %s%n%n" +
            "❌ Décliner l'offre : %s%n%n" +
            "Sans réponse de votre part dans ce délai, votre candidature sera " +
            "considérée comme abandonnée et l'offre sera proposée au candidat suivant.%n%n" +
            "Cordialement,%n" +
            "L'équipe RH — ArabSoft",
            candidat.getPrenom(),
            candidat.getNom(),
            posteLabel,
            candidature.getScoreFinal() != null ? candidature.getScoreFinal() : 0.0,
            candidature.getRangClassement() != null ? candidature.getRangClassement() : 0,
            acceptUrl,
            refuseUrl
        );

        return envoyerMessage(candidat.getEmail(),
            "✅ Sélection - " + offre.getTitre() + " | SIRH ArabSoft", body, "confirmation");
    }

    public boolean envoyerEmailRefus(Candidature candidature, OffreEmploi offre) {
        Candidat candidat = candidature.getCandidat();
        String poste = offre.getPoste() != null ? offre.getPoste().getIntitule() : offre.getTitre();
        String scoreInfo = candidature.getScoreFinal() != null
            ? String.format("Votre score final : %.1f / 100%n", candidature.getScoreFinal())
            : "";

        String body = String.format(
            "Bonjour %s %s,%n%n" +
            "Nous vous remercions de l'intérêt que vous portez à ArabSoft " +
            "et de votre participation au processus de recrutement " +
            "pour le poste de : %s.%n%n" +
            "%s" +
            "Après examen approfondi de l'ensemble des candidatures " +
            "et suite aux entretiens, nous avons le regret de vous informer " +
            "que votre candidature n'a pas été retenue pour cette offre.%n%n" +
            "Nous conservons votre dossier et n'hésiterons pas à vous " +
            "recontacter si une opportunité correspondant à votre profil " +
            "se présente.%n%n" +
            "Nous vous souhaitons plein succès dans vos recherches.%n%n" +
            "Cordialement,%n" +
            "L'équipe RH — ArabSoft",
            candidat.getPrenom(),
            candidat.getNom(),
            poste,
            scoreInfo
        );

        return envoyerMessage(candidat.getEmail(),
            "Résultat de votre candidature — " + offre.getTitre() + " | ArabSoft", body, "refus");
    }

    public boolean envoyerEmailCandidatureRecue(
            Candidat candidat, OffreEmploi offre,
            String motDePasseTemp, boolean compteCreee) {
        StringBuilder body = new StringBuilder();
        body.append(String.format("Bonjour %s %s,%n%n", candidat.getPrenom(), candidat.getNom()));
        body.append(String.format(
            "Nous avons bien reçu votre candidature pour le poste : %s.%n%n" +
            "Votre dossier est en cours d'examen. " +
            "Nous vous contacterons prochainement pour la suite du processus.%n%n",
            offre.getPoste() != null ? offre.getPoste().getIntitule() : offre.getTitre()));

        if (compteCreee && motDePasseTemp != null) {
            body.append(String.format(
                "─────────────────────────────────%n" +
                "Votre espace candidat a été créé :%n" +
                "  Email    : %s%n" +
                "  Mot de passe temporaire : %s%n" +
                "  Connexion : %s/login%n%n" +
                "Nous vous recommandons de changer ce mot de passe à votre première connexion.%n" +
                "─────────────────────────────────%n%n",
                candidat.getEmail(), motDePasseTemp, frontUrl));
        }

        body.append("Cordialement,\nL'équipe RH — ArabSoft");

        return envoyerMessage(candidat.getEmail(),
            "📋 Candidature reçue — " + offre.getTitre() + " | ArabSoft", body.toString(), "candidature");
    }

    public boolean envoyerEmailPropositionMatching(
            Candidat candidat, OffreEmploi offre, String token, double score) {
        String acceptUrl = baseUrl + "/api/matching/repondre?token=" + token + "&reponse=OUI&offreId=" + offre.getId() + "&candidatId=" + candidat.getId();
        String refusUrl = baseUrl + "/api/matching/repondre?token=" + token + "&reponse=NON";
        String poste = offre.getPoste() != null ? offre.getPoste().getIntitule() : offre.getTitre();

        String body = String.format(
            "Bonjour %s %s,%n%n" +
            "Notre système d'analyse de profils a identifié une opportunité " +
            "qui correspond très bien à vos compétences.%n%n" +
            "─────────────────────────────────%n" +
            "  Poste      : %s%n" +
            "  Offre      : %s%n" +
            "  Score de compatibilité : %.0f / 100%n" +
            "─────────────────────────────────%n%n" +
            "Êtes-vous intéressé(e) par cette opportunité ?%n%n" +
            "✅ Oui, je suis intéressé(e) : %s%n%n" +
            "❌ Non, merci : %s%n%n" +
            "Cette proposition est valable 7 jours.%n%n" +
            "Cordialement,%n" +
            "L'équipe RH — ArabSoft",
            candidat.getPrenom(), candidat.getNom(),
            poste, offre.getTitre(), score,
            acceptUrl, refusUrl
        );

        return envoyerMessage(candidat.getEmail(),
            "💼 Opportunité correspondant à votre profil — " + offre.getTitre() + " | ArabSoft", body, "matching");
    }

    public boolean envoyerEmailPropositionMobilite(Employe employe, Poste posteSuggere, String token, double score) {
        String acceptUrl = baseUrl + "/api/mobilite/repondre?token=" + token + "&reponse=OUI";
        String refuseUrl = baseUrl + "/api/mobilite/repondre?token=" + token + "&reponse=NON";

        String body = String.format(
            "Bonjour %s %s,%n%n" +
            "Notre analyse GPEC a identifié que vos compétences correspondent " +
            "fortement à un poste différent de celui que vous occupez actuellement.%n%n" +
            "─────────────────────────────────%n" +
            "  Poste actuel   : %s%n" +
            "  Poste suggéré  : %s%n" +
            "  Score de compatibilité : %.0f / 100%n" +
            "─────────────────────────────────%n%n" +
            "Seriez-vous intéressé(e) par une mobilité interne vers ce poste ?%n%n" +
            "✅ Oui, je suis intéressé(e) : %s%n%n" +
            "❌ Non, je reste sur mon poste actuel : %s%n%n" +
            "Cordialement,%n" +
            "L'équipe RH — ArabSoft",
            employe.getPrenom(), employe.getNom(),
            employe.getPoste() != null ? employe.getPoste().getIntitule() : "Non défini",
            posteSuggere.getIntitule(), score,
            acceptUrl, refuseUrl
        );

        String email = employe.getUtilisateur().getEmail();
        return envoyerMessage(email,
            "🚀 Opportunité de mobilité interne — " + posteSuggere.getIntitule() + " | ArabSoft", body, "mobilité");
    }

    public boolean envoyerEmailRecommandationFormation(Employe employe, String posteIntitule, List<String> manquantes) {
        String listeManquantes = String.join(", ", manquantes);

        String body = String.format(
            "Bonjour %s %s,%n%n" +
            "Dans le cadre de notre analyse GPEC, nous avons identifié quelques " +
            "compétences qui renforceraient votre profil pour le poste de %s :%n%n" +
            "  → %s%n%n" +
            "Nous vous encourageons à vous rapprocher du service RH pour " +
            "discuter des formations disponibles sur ces thématiques.%n%n" +
            "Cordialement,%n" +
            "L'équipe RH — ArabSoft",
            employe.getPrenom(), employe.getNom(), posteIntitule, listeManquantes
        );

        String email = employe.getUtilisateur().getEmail();
        return envoyerMessage(email, "📚 Recommandation de formation | ArabSoft", body, "formation");
    }

    public boolean envoyerEmailEntretien(Candidat candidat, OffreEmploi offre, Entretien entretien) {
        String typeLabel = entretien.getType() == TypeEntretien.RH ? "Ressources Humaines" : "Technique";

        String body = String.format(
            "Bonjour %s %s,%n%n" +
            "Suite à l'examen de votre candidature pour le poste : %s,%n" +
            "nous avons le plaisir de vous convoquer à un entretien.%n%n" +
            "─────────────────────────────────%n" +
            "  Type      : Entretien %s%n" +
            "  Date      : %s%n" +
            "  Heure     : %s%n" +
            "  Lieu      : %s%n" +
            "─────────────────────────────────%n%n" +
            "Merci de confirmer votre présence en répondant à cet email.%n%n" +
            "Cordialement,%n" +
            "L'équipe RH — ArabSoft",
            candidat.getPrenom(), candidat.getNom(),
            offre.getPoste() != null ? offre.getPoste().getIntitule() : offre.getTitre(),
            typeLabel,
            entretien.getDateHeure().toLocalDate(),
            entretien.getDateHeure().toLocalTime(),
            entretien.getLieu() != null ? entretien.getLieu() : "À préciser"
        );

        return envoyerMessage(candidat.getEmail(),
            "📅 Convocation à un entretien — " + offre.getTitre() + " | ArabSoft", body, "entretien");
    }
}
