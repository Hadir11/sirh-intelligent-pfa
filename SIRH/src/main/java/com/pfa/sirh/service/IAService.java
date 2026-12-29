package com.pfa.sirh.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pfa.sirh.entity.Competence;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class IAService {

    @Value("${sirh.ia.base-url:http://localhost:8000}")
    private String iaBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // ── Score matching ────────────────────────────────────────
    public Map<String, Object> calculerScoreMatching(
            Set<Competence> competencesPoste,
            Set<Competence> competencesCandidat,
            String intitulePoste,
            String niveauPoste,
            Integer anneesExperience) {

        try {
            Map<String, Object> body = new HashMap<>();
            body.put("competencesPoste", toCompetenceList(competencesPoste));
            body.put("competencesCandidat", toCompetenceList(competencesCandidat));
            body.put("intitulePoste", intitulePoste);
            body.put("niveauPoste", niveauPoste);
            body.put("anneesExperienceCandidat", anneesExperience);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

ResponseEntity<Map> response = restTemplate.postForEntity(
    iaBaseUrl + "/score-matching",
    request,
    Map.class
);

return response.getBody() != null
    ? response.getBody()
    : fallbackScore();
        } catch (ResourceAccessException e) {
            log.warn("Microservice IA non disponible — score NLP ignoré : {}", e.getMessage());
            return fallbackScore();
        } catch (Exception e) {
            log.error("Erreur appel IA score-matching : {}", e.getMessage());
            return fallbackScore();
        }
    }

    // ── Extraction compétences CV ─────────────────────────────
    public Map<String, Object> extraireCompetencesCV(
            byte[] cvBytes,
            String nomFichier,
            Set<Competence> competencesConnues) {

        try {
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

            ByteArrayResource fichier = new ByteArrayResource(cvBytes) {
                @Override public String getFilename() { return nomFichier; }
            };
            body.add("cv", fichier);

            Map<String, Object> data = new HashMap<>();
            data.put("competencesConnues", toCompetenceList(competencesConnues));
            body.add("data", objectMapper.writeValueAsString(data));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                iaBaseUrl + "/extraire-competences", request, Map.class);

            return response.getBody() != null ? response.getBody() : fallbackExtraction();

        } catch (ResourceAccessException e) {
            log.warn("Microservice IA non disponible — extraction CV ignorée");
            return fallbackExtraction();
        } catch (Exception e) {
            log.error("Erreur extraction compétences CV : {}", e.getMessage());
            return fallbackExtraction();
        }
    }

    // ── Compétences manquantes ────────────────────────────────
    // ── Compétences manquantes ────────────────────────────────
    public Map<String, Object> getCompetencesManquantes(
            Set<Competence> competencesPoste,
            Set<Competence> competencesEmploye,
            String intitulePoste) {

        try {
            Map<String, Object> body = new HashMap<>();
            body.put("competencesPoste", toCompetenceList(competencesPoste));
            body.put("competencesEmploye", toCompetenceList(competencesEmploye));
            body.put("intitulePoste", intitulePoste != null ? intitulePoste : "");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                iaBaseUrl + "/competences-manquantes", request, Map.class);

            return response.getBody() != null ? response.getBody() : new HashMap<>();

        } catch (org.springframework.web.client.HttpStatusCodeException e) {
            log.error("Erreur HTTP {} de l'IA sur /competences-manquantes : {}", 
                      e.getStatusCode(), e.getResponseBodyAsString());
            return new HashMap<>();
        } catch (Exception e) {
            log.warn("Erreur appel /competences-manquantes : {}", e.getMessage());
            return new HashMap<>();
        }
    }

    // ── Vérification disponibilité ────────────────────────────
    public boolean isIADisponible() {
        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(
                iaBaseUrl + "/health", Map.class);
            return response.getStatusCode() == HttpStatus.OK;
        } catch (Exception e) {
            return false;
        }
    }

    // ── Helpers ───────────────────────────────────────────────
    private List<Map<String, Object>> toCompetenceList(Set<Competence> competences) {
        if (competences == null) return new ArrayList<>();
        return competences.stream().map(c -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", c.getId());
            map.put("libelle", c.getLibelle());
            return map;
        }).collect(Collectors.toList());
    }

    private Map<String, Object> fallbackScore() {
        Map<String, Object> fallback = new HashMap<>();
        fallback.put("score", null);
        fallback.put("surqualifie", false);
        fallback.put("commentaireIA", "Score NLP non disponible — microservice IA hors ligne.");
        fallback.put("competencesMatchees", new ArrayList<>());
        fallback.put("competencesManquantes", new ArrayList<>());
        return fallback;
    }

    private Map<String, Object> fallbackExtraction() {
        Map<String, Object> fallback = new HashMap<>();
        fallback.put("competencesDetectees", new ArrayList<>());
        fallback.put("texteExtrait", "");
        fallback.put("nbPagesLues", 0);
        return fallback;
    }
}