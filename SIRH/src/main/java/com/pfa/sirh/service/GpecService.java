package com.pfa.sirh.service;

import com.pfa.sirh.entity.Employe;
import com.pfa.sirh.entity.Poste;
import com.pfa.sirh.repository.EmployeRepository;
import com.pfa.sirh.repository.PosteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class GpecService {

    private final EmployeRepository employeRepo;
    private final PosteRepository   posteRepo;
    private final EmailService emailService;

    @Value("${sirh.ia.base-url:http://localhost:8000}")
    private String iaBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    public String notifierFormation(Long employeId, String posteIntitule, List<String> manquantes) {
        Employe employe = employeRepo.findById(employeId)
            .orElseThrow(() -> new RuntimeException("Employé introuvable"));

        emailService.envoyerEmailRecommandationFormation(employe, posteIntitule, manquantes);
        employe.setFormationNotifieeAt(java.time.LocalDateTime.now());
        employeRepo.save(employe);

        return "Notification envoyée à " + employe.getPrenom() + " " + employe.getNom();
    }
    // ── COMPÉTENCES MANQUANTES ────────────────────────────
    public List<Map<String, Object>> analyserCompetencesManquantes() {
        List<Employe> employes = employeRepo.findAll().stream()
            .filter(e -> e.getPoste() != null)
            .collect(Collectors.toList());

        List<Map<String, Object>> payload = employes.stream()
            .map(this::toEmployePayload)
            .collect(Collectors.toList());

        List<Map<String, Object>> resultat = appellerIA("/gpec/competences-manquantes",
            Map.of("employes", payload));

        // Enrichir avec le statut de notification formation
        for (Map<String, Object> item : resultat) {
            Long empId = Long.valueOf(item.get("employeId").toString());
            employes.stream()
                .filter(e -> e.getId().equals(empId))
                .findFirst()
                .ifPresent(e -> item.put("formationNotifieeAt",
                    e.getFormationNotifieeAt() != null ? e.getFormationNotifieeAt().toString() : null));
        }

        return resultat;
    }

    // ── TALENTS CACHÉS ────────────────────────────────────
    public List<Map<String, Object>> detecterTalentsCaches() {
    List<Employe> employes = employeRepo.findAll();
    List<Poste> postes = posteRepo.findAll();

    List<Map<String, Object>> empPayload = employes.stream()
        .map(this::toEmployePayload)
        .collect(Collectors.toList());

    List<Map<String, Object>> postePayload = postes.stream()
        .map(this::toPostePayload)
        .collect(Collectors.toList());

    return appellerIA(
        "/gpec/talents-caches",
        Map.of(
            "employes", empPayload,
            "postes", postePayload
        )
    );
}

    // ── MATCHING INTERNE ──────────────────────────────────
    public List<Map<String, Object>> matchingInterne(Long posteId) {
        Poste poste = posteRepo.findById(posteId)
            .orElseThrow(() -> new RuntimeException("Poste introuvable"));

        List<Employe> employes = employeRepo.findAll();

        List<Map<String, Object>> empPayload = employes.stream()
            .map(this::toEmployePayload).collect(Collectors.toList());

        return appellerIA("/gpec/matching-interne",
            Map.of("employes", empPayload, "poste", toPostePayload(poste)));
    }

    // ── HELPERS ───────────────────────────────────────────
    private Map<String, Object> toEmployePayload(Employe e) {
        Map<String, Object> map = new HashMap<>();
        map.put("employeId", e.getId());
        map.put("employeNom", e.getPrenom() + " " + e.getNom());
        map.put("posteActuelId", e.getPoste() != null ? e.getPoste().getId() : null);
        map.put("posteIntitule", e.getPoste() != null ? e.getPoste().getIntitule() : "");
        map.put("competences", e.getCompetences().stream().map(c -> {
            Map<String, Object> cm = new HashMap<>();
            cm.put("id", c.getId());
            cm.put("libelle", c.getLibelle());
            return cm;
        }).collect(Collectors.toList()));
        map.put("competencesPoste", e.getPoste() != null
            ? e.getPoste().getCompetencesRequises().stream().map(c -> {
                Map<String, Object> cm = new HashMap<>();
                cm.put("id", c.getId());
                cm.put("libelle", c.getLibelle());
                return cm;
              }).collect(Collectors.toList())
            : new ArrayList<>());
        return map;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getCompetencesManquantesPourEmploye(Long employeId) {
        Employe employe = employeRepo.findById(employeId)
            .orElseThrow(() -> new RuntimeException("Employé introuvable"));

        if (employe.getPoste() == null) {
            return Map.of("manquantes", new ArrayList<>(), "score", 100.0, "commentaire", "Aucun poste assigné.");
        }

        return appellerIACommeMap("/competences-manquantes", Map.of(
            "competencesPoste", employe.getPoste().getCompetencesRequises().stream().map(c -> {
                Map<String, Object> m = new HashMap<>();
                m.put("id", c.getId());
                m.put("libelle", c.getLibelle());
                return m;
            }).collect(Collectors.toList()),
            "competencesEmploye", employe.getCompetences().stream().map(c -> {
                Map<String, Object> m = new HashMap<>();
                m.put("id", c.getId());
                m.put("libelle", c.getLibelle());
                return m;
            }).collect(Collectors.toList()),
            "intitulePoste", employe.getPoste().getIntitule()
        ));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> appellerIACommeMap(String endpoint, Map<String, Object> body) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(
                iaBaseUrl + endpoint, request, Map.class);
            return response.getBody() != null ? response.getBody() : new HashMap<>();
        } catch (Exception e) {
            log.warn("Microservice IA non disponible pour {} : {}", endpoint, e.getMessage());
            return new HashMap<>();
        }
    }
    
    private Map<String, Object> toPostePayload(Poste p) {
        Map<String, Object> map = new HashMap<>();
        map.put("posteId", p.getId());
        map.put("posteIntitule", p.getIntitule());
        map.put("competences", p.getCompetencesRequises().stream().map(c -> {
            Map<String, Object> cm = new HashMap<>();
            cm.put("id", c.getId());
            cm.put("libelle", c.getLibelle());
            return cm;
        }).collect(Collectors.toList()));
        return map;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> appellerIA(String endpoint, Map<String, Object> body) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<List> response = restTemplate.postForEntity(
                iaBaseUrl + endpoint, request, List.class);

            log.debug("Appel IA {} terminé ({} éléments)",
                endpoint, response.getBody() != null ? response.getBody().size() : 0);

            return response.getBody() != null ? response.getBody() : new ArrayList<>();
        } catch (Exception e) {
            log.warn("Microservice IA non disponible pour {} : {}", endpoint, e.getMessage());
            return new ArrayList<>();
        }
    }
}