package com.pfa.sirh.service;

import com.pfa.sirh.entity.Candidat;
import com.pfa.sirh.entity.Candidature;
import com.pfa.sirh.entity.Employe;
import com.pfa.sirh.repository.CandidatRepository;
import com.pfa.sirh.repository.CandidatureRepository;
import com.pfa.sirh.repository.EmployeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ChatbotService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final EmployeRepository employeRepo;
    private final CandidatRepository candidatRepo;
    private final CandidatureRepository candidatureRepo;
    private final GpecService gpecService;

    @Value("${sirh.ia.base-url:http://localhost:8000}")
    private String iaBaseUrl;

    private final RestTemplate restTemplate = creerRestTemplate();

    private static RestTemplate creerRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(45000);
        return new RestTemplate(factory);
    }

    public Map<String, Object> repondre(String question, String emailUtilisateur) {
        Map<String, Object> analyse = appellerAnalyse(question);
        String type = (String) analyse.getOrDefault("type", "inconnu");

        Map<String, Object> resultat = new HashMap<>();
        resultat.put("type", type);

        if (analyse.get("reponse") != null) {
            resultat.put("reponse", analyse.get("reponse"));
            if (analyse.get("sources") != null) {
                resultat.put("sources", analyse.get("sources"));
            }
            if (analyse.get("confidence") != null) {
                resultat.put("confidence", analyse.get("confidence"));
            }
            return resultat;
        }

        Employe employe = employeRepo.findByUtilisateurEmail(emailUtilisateur).orElse(null);
        if (employe != null) {
            resultat.put("reponse", repondrePourEmploye(type, employe));
            return resultat;
        }

        Candidat candidat = candidatRepo.findByUtilisateurEmail(emailUtilisateur)
            .or(() -> candidatRepo.findByEmail(emailUtilisateur))
            .orElse(null);
        if (candidat != null) {
            resultat.put("reponse", repondrePourCandidat(type, candidat));
        } else {
            resultat.put("reponse",
                "Votre compte n'est rattaché ni à un dossier employé ni à un dossier candidat. "
              + "Vous pouvez toutefois me poser des questions sur les procédures RH (congés, télétravail, formations...).");
        }
        return resultat;
    }

    private String repondrePourEmploye(String type, Employe e) {
        return switch (type) {
            case "mon_poste" -> construireReponsePoste(e);
            case "mes_competences" -> construireReponseCompetences(e);
            case "competences_manquantes" -> construireReponseManquantes(e);
            case "mon_manager" -> construireReponseManager(e);
            case "mon_equipe" -> construireReponseEquipe(e);
            case "mon_grade" -> construireReponseGrade(e);
            case "mon_age" -> construireReponseAge(e);
            case "mes_informations" -> construireReponseInfos(e);
            default -> "Je n'ai pas compris votre question. Reformulez-la ou contactez le service RH.";
        };
    }

    private String construireReponsePoste(Employe e) {
        if (e.getPoste() == null) {
            return "Aucun poste ne vous est actuellement assigné dans le système.";
        }
        return "Vous occupez actuellement le poste de **" + e.getPoste().getIntitule() + "**"
            + (e.getDepartement() != null ? ", au sein du département " + e.getDepartement().getNom() + "." : ".");
    }

    private String construireReponseCompetences(Employe e) {
        if (e.getCompetences().isEmpty()) {
            return "Aucune compétence n'est actuellement enregistrée dans votre profil. "
                 + "Contactez le service RH pour mettre à jour votre dossier.";
        }
        String liste = e.getCompetences().stream()
            .map(c -> c.getLibelle())
            .collect(Collectors.joining(", "));
        return "Voici les compétences enregistrées dans votre profil : " + liste + ".";
    }

    @SuppressWarnings("unchecked")
    private String construireReponseManquantes(Employe e) {
        if (e.getPoste() == null) {
            return "Vous n'avez pas de poste assigné, impossible de calculer les compétences manquantes.";
        }

        Map<String, Object> result = gpecService.getCompetencesManquantesPourEmploye(e.getId());
        Object manquantesObj = result.get("manquantes");
        List<Map<String, Object>> manquantes = manquantesObj instanceof List
            ? (List<Map<String, Object>>) manquantesObj
            : new ArrayList<>();

        if (manquantes.isEmpty()) {
            return "Bonne nouvelle ! Votre profil couvre déjà toutes les compétences requises pour votre poste actuel ("
                + e.getPoste().getIntitule() + ").";
        }

        String liste = manquantes.stream()
            .map(m -> String.valueOf(m.get("libelle")))
            .collect(Collectors.joining(", "));

        return "Pour votre poste de " + e.getPoste().getIntitule()
            + ", il vous manquerait les compétences suivantes : " + liste
            + ". Une formation dans ces domaines pourrait renforcer votre profil.";
    }

    private String construireReponseManager(Employe e) {
        if (e.getEquipe() == null || e.getEquipe().getManager() == null) {
            return "Aucun manager n'est actuellement désigné pour votre équipe. Contactez le service RH.";
        }
        var m = e.getEquipe().getManager();
        return "Votre manager est **" + m.getPrenom() + " " + m.getNom()
            + "**, responsable de l'équipe " + e.getEquipe().getNom() + ".";
    }

    private String construireReponseEquipe(Employe e) {
        if (e.getEquipe() == null) {
            return "Vous n'êtes actuellement affecté(e) à aucune équipe. "
                 + (e.getDepartement() != null
                    ? "Vous faites partie du département " + e.getDepartement().getNom() + "."
                    : "Contactez le service RH pour plus d'informations.");
        }
        return "Vous faites partie de l'équipe **" + e.getEquipe().getNom() + "**"
            + (e.getDepartement() != null ? ", au sein du département " + e.getDepartement().getNom() + "." : ".");
    }

    private String construireReponseGrade(Employe e) {
        if (e.getGrade() == null) {
            return "Aucun grade ne vous est actuellement assigné.";
        }
        String reponse = "Votre grade actuel est **" + e.getGrade().getLibelle() + "**, échelon "
            + e.getGrade().getEchelon();
        if (e.getGrade().getSalaireBase() != null) {
            reponse += ", avec un salaire de base de "
                + String.format(Locale.FRANCE, "%.2f", e.getGrade().getSalaireBase()) + " TND";
        }
        return reponse + ".";
    }

    private String construireReponseAge(Employe e) {
        if (e.getDateNaissance() == null) {
            return "Votre date de naissance n'est pas renseignée dans votre dossier RH. "
                 + "Contactez le service RH pour la mettre à jour.";
        }
        long age = Period.between(e.getDateNaissance(), LocalDate.now()).getYears();
        return "Vous avez " + age + " ans (date de naissance : " + e.getDateNaissance().format(DATE_FORMAT) + ").";
    }

    private String construireReponseInfos(Employe e) {
        StringBuilder sb = new StringBuilder("Voici toutes les informations enregistrées dans votre dossier RH :\n");
        sb.append("- Nom complet : ").append(e.getPrenom()).append(" ").append(e.getNom()).append("\n");
        sb.append("- Matricule : ").append(e.getMatricule() != null ? e.getMatricule() : "Non renseigné").append("\n");
        sb.append("- Email : ").append(
            e.getUtilisateur() != null && e.getUtilisateur().getEmail() != null
                ? e.getUtilisateur().getEmail() : "Non renseigné").append("\n");

        if (e.getDateNaissance() != null) {
            long age = Period.between(e.getDateNaissance(), LocalDate.now()).getYears();
            sb.append("- Âge : ").append(age).append(" ans (né(e) le ").append(e.getDateNaissance().format(DATE_FORMAT)).append(")\n");
        } else {
            sb.append("- Date de naissance : Non renseignée\n");
        }

        sb.append("- Téléphone : ").append(e.getTelephone() != null ? e.getTelephone() : "Non renseigné").append("\n");
        sb.append("- Adresse : ").append(e.getAdresse() != null ? e.getAdresse() : "Non renseignée").append("\n");
        sb.append("- Situation familiale : ").append(e.getSituationFamiliale() != null ? e.getSituationFamiliale() : "Non renseignée").append("\n");
        sb.append("- Date d'embauche : ").append(e.getDateEmbauche() != null ? e.getDateEmbauche().format(DATE_FORMAT) : "Non renseignée").append("\n");
        sb.append("- Poste : ").append(e.getPoste() != null ? e.getPoste().getIntitule() : "Aucun poste assigné").append("\n");
        sb.append("- Département : ").append(e.getDepartement() != null ? e.getDepartement().getNom() : "Non renseigné").append("\n");
        sb.append("- Équipe : ").append(e.getEquipe() != null ? e.getEquipe().getNom() : "Non rattachée à une équipe").append("\n");
        sb.append("- Grade : ").append(e.getGrade() != null
            ? e.getGrade().getLibelle() + " (échelon " + e.getGrade().getEchelon() + ")" : "Aucun grade assigné").append("\n");

        String competences = e.getCompetences() != null && !e.getCompetences().isEmpty()
            ? e.getCompetences().stream().map(c -> c.getLibelle()).collect(Collectors.joining(", "))
            : "Aucune compétence enregistrée";
        sb.append("- Compétences : ").append(competences);

        return sb.toString();
    }

    private String repondrePourCandidat(String type, Candidat c) {
        return switch (type) {
            case "mes_informations" -> construireInfosCandidat(c);
            case "mes_competences" -> construireCompetencesCandidat(c);
            case "mon_poste" -> construirePosteCandidat(c);
            case "mon_age" ->
                "La date de naissance n'est pas renseignée dans un dossier candidat : elle est enregistrée "
              + "dans la fiche du personnel uniquement à l'embauche. Vous pouvez me demander vos informations "
              + "personnelles, vos compétences ou consulter vos candidatures dans votre espace.";
            case "mon_grade" ->
                "En tant que candidat(e), vous n'avez pas encore de grade : le grade et l'échelon sont attribués "
              + "lors de l'embauche selon le poste et l'expérience. Je peux vous donner le détail de vos candidatures ou de vos informations personnelles.";
            case "mon_manager" ->
                "En tant que candidat(e), vous n'avez pas encore de manager. Durant le processus de recrutement, "
              + "votre dossier est suivi par le service Recrutement / RH d'ArabSoft. Vous pouvez suivre l'avancement dans « Mes candidatures ».";
            case "mon_equipe" ->
                "En tant que candidat(e), vous n'êtes rattaché(e) à aucune équipe pour le moment : "
              + "l'affectation à une équipe et à un département s'effectue à l'embauche.";
            case "competences_manquantes" ->
                "L'analyse GPEC des compétences manquantes concerne les salariés en poste. Pour votre profil candidat, "
              + "consultez « Mes candidatures » (score de compatibilité IA et commentaire sur chaque offre) ou « Offres disponibles » "
              + "pour comparer vos compétences avec les compétences requises de chaque poste.";
            default ->
                "Je peux vous renseigner sur vos informations personnelles, vos compétences, vos candidatures "
              + "ou les procédures RH d'ArabSoft (congés, télétravail, formations...).";
        };
    }

    private String construireCompetencesCandidat(Candidat c) {
        if (c.getCompetences() == null || c.getCompetences().isEmpty()) {
            return "Aucune compétence n'est encore enregistrée sur votre dossier candidat. "
                 + "Les compétences sont extraites automatiquement de votre CV lorsque vous postulez à une offre.";
        }
        String liste = c.getCompetences().stream()
            .map(comp -> comp.getLibelle())
            .sorted()
            .collect(Collectors.joining(", "));
        return "Voici les compétences enregistrées dans votre profil candidat : **" + liste + "**.";
    }

    private String construirePosteCandidat(Candidat c) {
        List<Candidature> candidatures = candidatureRepo.findByCandidatId(c.getId());
        StringBuilder sb = new StringBuilder(
            "Vous êtes actuellement dans l'espace **candidat** : vous n'occupez pas encore de poste en interne chez ArabSoft.");
        if (candidatures.isEmpty()) {
            sb.append("\nVous n'avez pas encore postulé à une offre. Consultez « Offres disponibles » pour découvrir les postes ouverts.");
        } else {
            sb.append("\nVoici les postes pour lesquels vous avez candidaté :");
            for (Candidature cand : candidatures) {
                sb.append("\n- ").append(libelleOffre(cand)).append(" — statut : ").append(libelleStatut(cand));
            }
        }
        return sb.toString();
    }

    private String construireInfosCandidat(Candidat c) {
        List<Candidature> candidatures = candidatureRepo.findByCandidatId(c.getId());

        StringBuilder sb = new StringBuilder("Voici toutes les informations enregistrées dans votre dossier candidat :\n");
        sb.append("- Statut : Candidat(e)\n");
        sb.append("- Nom complet : ").append(c.getPrenom()).append(" ").append(c.getNom()).append("\n");
        sb.append("- Email : ").append(
            c.getUtilisateur() != null && c.getUtilisateur().getEmail() != null
                ? c.getUtilisateur().getEmail() : c.getEmail()).append("\n");
        sb.append("- Téléphone : ").append(c.getTelephone() != null ? c.getTelephone() : "Non renseigné").append("\n");
        sb.append("- Situation familiale : ").append(c.getSituationFamiliale() != null ? c.getSituationFamiliale() : "Non renseignée").append("\n");
        sb.append("- Années d'expérience : ").append(c.getAnneesExperience() != null ? c.getAnneesExperience() + " an(s)" : "Non renseigné").append("\n");
        sb.append("- Date de première postulation : ").append(c.getDatePostulation() != null ? c.getDatePostulation().format(DATE_FORMAT) : "Non renseignée").append("\n");
        sb.append("- CV déposé : ").append(c.getCvPath() != null && !c.getCvPath().isBlank() ? "Oui" : "Non").append("\n");

        String competences = c.getCompetences() != null && !c.getCompetences().isEmpty()
            ? c.getCompetences().stream().map(comp -> comp.getLibelle()).sorted().collect(Collectors.joining(", "))
            : "Aucune compétence enregistrée";
        sb.append("- Compétences : ").append(competences).append("\n");

        if (candidatures.isEmpty()) {
            sb.append("- Candidatures : aucune candidature pour le moment");
        } else {
            sb.append("- Candidatures (").append(candidatures.size()).append(") :");
            for (Candidature cand : candidatures) {
                sb.append("\n  • ").append(libelleOffre(cand)).append(" — ").append(libelleStatut(cand));
                if (cand.getScoreMatchingNLP() != null) {
                    sb.append(" (score IA : ")
                      .append(String.format(Locale.FRANCE, "%.1f", cand.getScoreMatchingNLP()))
                      .append(" %)");
                }
            }
        }
        return sb.toString();
    }

    private String libelleOffre(Candidature cand) {
        return cand.getOffre() != null ? cand.getOffre().getTitre() : "Offre";
    }

    private String libelleStatut(Candidature cand) {
        return cand.getStatut() != null ? cand.getStatut().name() : "EN_ATTENTE";
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> appellerAnalyse(String question) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, Object> body = new HashMap<>();
            body.put("question", question);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(
                iaBaseUrl + "/chatbot/analyser", request, Map.class);

            return response.getBody() != null ? response.getBody() : new HashMap<>();

        } catch (Exception e) {
            log.warn("Microservice IA non disponible pour le chatbot : {}", e.getMessage());
            Map<String, Object> fallback = new HashMap<>();
            fallback.put("type", "inconnu");
            fallback.put("reponse",
                "Le service d'assistant intelligent est momentanément indisponible. "
              + "Contactez directement le service RH pour votre demande.");
            return fallback;
        }
    }
}
