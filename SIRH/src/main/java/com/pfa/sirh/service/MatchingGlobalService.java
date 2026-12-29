package com.pfa.sirh.service;

import com.pfa.sirh.entity.Candidat;
import com.pfa.sirh.entity.Candidature;
import com.pfa.sirh.entity.OffreEmploi;
import com.pfa.sirh.entity.enums.StatutOffre;
import com.pfa.sirh.repository.CandidatRepository;
import com.pfa.sirh.repository.CandidatureRepository;
import com.pfa.sirh.repository.OffreEmploiRepository;
import com.pfa.sirh.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MatchingGlobalService {

    private final CandidatRepository    candidatRepo;
    private final OffreEmploiRepository offreRepo;
    private final CandidatureRepository candidatureRepo;
    private final EmailService          emailService;
    private final UtilisateurRepository utilisateurRepo;

    @Value("${sirh.ia.base-url:http://localhost:8000}")
    private String iaBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    // ── Calculer le matching global ───────────────────────
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public Map<String, Object> calculerMatchingGlobal() {

        // Tous les candidats avec CV et compétences
        List<Candidat> candidats = candidatRepo.findAll().stream()
            .filter(c -> c.getCvPath() != null && !c.getCompetences().isEmpty())
            .collect(Collectors.toList());

        // Toutes les offres ouvertes avec un poste et des compétences requises
        List<OffreEmploi> offres = offreRepo.findByStatut(StatutOffre.OUVERTE).stream()
            .filter(o -> o.getPoste() != null
                      && !o.getPoste().getCompetencesRequises().isEmpty())
            .collect(Collectors.toList());

        if (candidats.isEmpty() || offres.isEmpty()) {
            return Map.of(
                "parCandidat", new ArrayList<>(),
                "parOffre", new ArrayList<>(),
                "message", "Aucun candidat avec compétences ou aucune offre ouverte."
            );
        }

        // Construire le payload Python
        List<Map<String, Object>> candidatsPayload = candidats.stream().map(c -> {
            Map<String, Object> m = new HashMap<>();
            m.put("candidatId", c.getId());
            m.put("candidatNom", c.getPrenom() + " " + c.getNom());
            m.put("candidatEmail", c.getEmail());
            m.put("competences", c.getCompetences().stream().map(comp -> {
                Map<String, Object> cm = new HashMap<>();
                cm.put("id", comp.getId());
                cm.put("libelle", comp.getLibelle());
                return cm;
            }).collect(Collectors.toList()));
            return m;
        }).collect(Collectors.toList());

        List<Map<String, Object>> offresPayload = offres.stream().map(o -> {
            // Candidats déjà en candidature sur cette offre
            List<Long> dejaCandidats = candidatureRepo.findByOffreId(o.getId()).stream()
                .map(c -> c.getCandidat().getId())
                .collect(Collectors.toList());

            Map<String, Object> m = new HashMap<>();
            m.put("offreId", o.getId());
            m.put("offreTitre", o.getTitre());
            m.put("posteIntitule", o.getPoste().getIntitule());
            m.put("competencesPoste", o.getPoste().getCompetencesRequises().stream().map(comp -> {
                Map<String, Object> cm = new HashMap<>();
                cm.put("id", comp.getId());
                cm.put("libelle", comp.getLibelle());
                return cm;
            }).collect(Collectors.toList()));
            m.put("candidatsExistants", dejaCandidats);
            return m;
        }).collect(Collectors.toList());

        Map<String, Object> body = new HashMap<>();
        body.put("candidats", candidatsPayload);
        body.put("offres", offresPayload);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(
                iaBaseUrl + "/matching-global", request, Map.class);
            return response.getBody() != null ? response.getBody() : new HashMap<>();
        } catch (Exception e) {
            log.error("Erreur matching global : {}", e.getMessage());
            return Map.of("error", "Microservice IA non disponible : " + e.getMessage());
        }
    }

    // ── Approuver et envoyer les propositions ─────────────
    public void envoyerPropositions(List<Map<String, Object>> propositions) {
        for (Map<String, Object> p : propositions) {
            Long candidatId = Long.valueOf(p.get("candidatId").toString());
            Long offreId    = Long.valueOf(p.get("offreId").toString());
            double score    = Double.parseDouble(p.get("score").toString());

            Candidat candidat = candidatRepo.findById(candidatId).orElse(null);
            OffreEmploi offre = offreRepo.findById(offreId).orElse(null);

            if (candidat == null || offre == null) continue;

            // Générer un token de réponse
            String token = UUID.randomUUID().toString();

            // Stocker le token (on réutilise le champ tokenConfirmation d'une candidature temporaire)
            // On crée d'abord la candidature en statut spécial EN_ATTENTE
            Candidature candidature = candidatureRepo
                .findByOffreIdAndCandidatId(offreId, candidatId)
                .orElse(null);

            if (candidature != null) {
                log.info("Candidat {} a déjà une candidature sur l'offre {}", candidatId, offreId);
                continue;
            }

            try {
                emailService.envoyerEmailPropositionMatching(candidat, offre, token, score);
                log.info("Proposition matching envoyée à {} pour l'offre '{}'",
                    candidat.getEmail(), offre.getTitre());
            } catch (Exception e) {
                log.error("Erreur envoi email proposition : {}", e.getMessage());
            }
        }
    }
}