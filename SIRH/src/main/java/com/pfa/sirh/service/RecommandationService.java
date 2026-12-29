package com.pfa.sirh.service;

import com.pfa.sirh.entity.*;
import com.pfa.sirh.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommandationService {

    private final EmployeRepository employeRepo;
    private final PosteRepository posteRepo;
    private final FormationRepository formationRepo;
    private final IAService iaService;

    @Transactional(readOnly = true)
    public Map<String, Object> getRecommandationsPourEmploye(String email) {

        Employe employe = employeRepo.findByUtilisateurEmail(email)
            .orElseThrow(() -> new RuntimeException("Profil employé introuvable pour " + email));

        Map<String, Object> result = new LinkedHashMap<>();

        // Copie défensive des compétences pendant que la session Hibernate est ouverte
        Set<Competence> competencesEmploye = new HashSet<>(employe.getCompetences());
        Long posteActuelId = employe.getPoste() != null ? employe.getPoste().getId() : null;

        // ── Postes recommandés ─────────────────────────────
        List<Poste> tousPostes = posteRepo.findAll();

        List<Map<String, Object>> postesRecommandes = new ArrayList<>();
        for (Poste p : tousPostes) {
            if (posteActuelId != null && p.getId().equals(posteActuelId)) continue;
            Set<Competence> competencesPoste = new HashSet<>(p.getCompetencesRequises());
            if (competencesPoste.isEmpty()) continue;

            try {
                Map<String, Object> gpecResult = iaService.getCompetencesManquantes(
                    competencesPoste, competencesEmploye, p.getIntitule());

                Object scoreObj = gpecResult.get("score");
                if (scoreObj == null) continue;
                double score = ((Number) scoreObj).doubleValue();
                if (score < 60.0) continue;

                Map<String, Object> item = new LinkedHashMap<>();
                item.put("posteId", p.getId());
                item.put("posteIntitule", p.getIntitule());
                item.put("score", score);
                postesRecommandes.add(item);
            } catch (Exception e) {
                log.warn("Erreur calcul score pour poste {} : {}", p.getId(), e.getMessage());
            }
        }

        postesRecommandes.sort((a, b) ->
            Double.compare((double) b.get("score"), (double) a.get("score")));
        result.put("postesRecommandes",
            postesRecommandes.size() > 5 ? postesRecommandes.subList(0, 5) : postesRecommandes);

        // ── Compétences manquantes + formations recommandées ──
        if (employe.getPoste() != null) {
            Poste posteActuel = employe.getPoste();
            Set<Competence> competencesPosteActuel = new HashSet<>(posteActuel.getCompetencesRequises());

            try {
                Map<String, Object> gpec = iaService.getCompetencesManquantes(
                    competencesPosteActuel, competencesEmploye, posteActuel.getIntitule());

                @SuppressWarnings("unchecked")
                List<Map<String, Object>> manquantes =
                    (List<Map<String, Object>>) gpec.getOrDefault("manquantes", new ArrayList<>());

                result.put("competencesManquantes", manquantes);
                result.put("commentaireGpec", gpec.get("commentaire"));

                Set<String> libellesManquants = manquantes.stream()
                    .map(m -> (String) m.get("libelle"))
                    .collect(Collectors.toSet());

                List<Formation> toutesFormations = formationRepo.findAll();
                List<Map<String, Object>> formationsRecommandees = new ArrayList<>();
                for (Formation f : toutesFormations) {
                    boolean match = f.getCompetencesCiblees().stream()
                        .anyMatch(c -> libellesManquants.contains(c.getLibelle()));
                    if (match) {
                        Map<String, Object> item = new LinkedHashMap<>();
                        item.put("formationId", f.getId());
                        item.put("titre", f.getTitre());
                        item.put("dureeHeures", f.getDureeHeures());
                        item.put("niveau", f.getNiveau());
                        formationsRecommandees.add(item);
                    }
                }
                result.put("formationsRecommandees", formationsRecommandees);

            } catch (Exception e) {
                log.warn("Erreur GPEC pour employé {} : {}", employe.getId(), e.getMessage());
                result.put("competencesManquantes", new ArrayList<>());
                result.put("formationsRecommandees", new ArrayList<>());
            }
        } else {
            result.put("competencesManquantes", new ArrayList<>());
            result.put("formationsRecommandees", new ArrayList<>());
        }

        return result;
    }
}