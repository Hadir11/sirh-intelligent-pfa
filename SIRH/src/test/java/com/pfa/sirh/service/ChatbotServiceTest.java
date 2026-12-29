package com.pfa.sirh.service;

import com.pfa.sirh.entity.Candidat;
import com.pfa.sirh.entity.Candidature;
import com.pfa.sirh.entity.Competence;
import com.pfa.sirh.entity.Employe;
import com.pfa.sirh.entity.Grade;
import com.pfa.sirh.entity.OffreEmploi;
import com.pfa.sirh.entity.Poste;
import com.pfa.sirh.entity.enums.StatutCandidature;
import com.pfa.sirh.repository.CandidatRepository;
import com.pfa.sirh.repository.CandidatureRepository;
import com.pfa.sirh.repository.EmployeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatbotServiceTest {

    @Mock
    private EmployeRepository employeRepo;
    @Mock
    private CandidatRepository candidatRepo;
    @Mock
    private CandidatureRepository candidatureRepo;
    @Mock
    private GpecService gpecService;
    @Mock
    private RestTemplate restTemplate;

    private ChatbotService chatbotService;

    @BeforeEach
    void setUp() {
        chatbotService = new ChatbotService(employeRepo, candidatRepo, candidatureRepo, gpecService);
        ReflectionTestUtils.setField(chatbotService, "iaBaseUrl", "http://localhost:8000");
        ReflectionTestUtils.setField(chatbotService, "restTemplate", restTemplate);
    }

    @Test
    void returnsRagAnswerWhenPythonProvidesIt() {
        when(restTemplate.postForEntity(anyString(), any(), eq(Map.class)))
                .thenReturn(org.springframework.http.ResponseEntity.ok(
                        Map.of("type", "rag", "reponse", "Politique conges...", "sources", java.util.List.of("doc.txt"))));

        Map<String, Object> result = chatbotService.repondre("Combien de jours de conges ai-je ?", "emp@sirh.com");

        assertEquals("rag", result.get("type"));
        assertEquals("Politique conges...", result.get("reponse"));
        assertNotNull(result.get("sources"));
        verifyNoInteractions(employeRepo);
    }

    @Test
    void returnsPersonalAnswerForGradeWithSalary() {
        when(restTemplate.postForEntity(anyString(), any(), eq(Map.class)))
                .thenReturn(org.springframework.http.ResponseEntity.ok(Map.of("type", "mon_grade")));

        Grade grade = new Grade();
        grade.setLibelle("Ingénieur");
        grade.setEchelon(3);
        grade.setSalaireBase(2500.0);
        Employe employe = new Employe();
        employe.setGrade(grade);
        when(employeRepo.findByUtilisateurEmail("emp@sirh.com")).thenReturn(Optional.of(employe));

        Map<String, Object> result = chatbotService.repondre("Quel est mon salaire e", "emp@sirh.com");

        String reponse = (String) result.get("reponse");
        assertTrue(reponse.contains("Ingénieur"));
        assertTrue(reponse.contains("échelon 3"));
        assertTrue(reponse.contains("2500"));
        assertTrue(reponse.contains("TND"));
    }

    @Test
    void returnsPersonalPosteAnswer() {
        when(restTemplate.postForEntity(anyString(), any(), eq(Map.class)))
                .thenReturn(org.springframework.http.ResponseEntity.ok(Map.of("type", "mon_poste")));

        Poste poste = new Poste();
        poste.setIntitule("Développeur Full Stack");
        Employe employe = new Employe();
        employe.setPoste(poste);
        when(employeRepo.findByUtilisateurEmail("emp@sirh.com")).thenReturn(Optional.of(employe));

        Map<String, Object> result = chatbotService.repondre("Quel est mon poste e", "emp@sirh.com");

        assertTrue(((String) result.get("reponse")).contains("Développeur Full Stack"));
    }

    @Test
    void returnsFallbackWhenIaDown() {
        when(restTemplate.postForEntity(anyString(), any(), eq(Map.class)))
                .thenThrow(new RuntimeException("connexion refusee"));

        Map<String, Object> result = chatbotService.repondre("Question", "emp@sirh.com");

        assertEquals("inconnu", result.get("type"));
        assertTrue(((String) result.get("reponse")).contains("indisponible"));
    }

    @Test
    void returnsCandidateCompetencesWhenUserIsCandidat() {
        when(restTemplate.postForEntity(anyString(), any(), eq(Map.class)))
                .thenReturn(org.springframework.http.ResponseEntity.ok(Map.of("type", "mes_competences")));

        Competence java = new Competence();
        java.setLibelle("Java");
        Candidat candidat = new Candidat();
        candidat.setCompetences(Set.of(java));
        when(employeRepo.findByUtilisateurEmail("cand@sirh.com")).thenReturn(Optional.empty());
        when(candidatRepo.findByUtilisateurEmail("cand@sirh.com")).thenReturn(Optional.of(candidat));

        Map<String, Object> result = chatbotService.repondre("Quelles sont mes compétences ?", "cand@sirh.com");

        assertTrue(((String) result.get("reponse")).contains("Java"));
        verifyNoInteractions(gpecService);
    }

    @Test
    void returnsCandidatePosteExplanationWithApplications() {
        when(restTemplate.postForEntity(anyString(), any(), eq(Map.class)))
                .thenReturn(org.springframework.http.ResponseEntity.ok(Map.of("type", "mon_poste")));

        Candidat candidat = new Candidat();
        candidat.setId(10L);
        OffreEmploi offre = new OffreEmploi();
        offre.setTitre("Offre Java Senior");
        Candidature cand = new Candidature();
        cand.setOffre(offre);
        cand.setStatut(StatutCandidature.EN_ATTENTE);

        when(employeRepo.findByUtilisateurEmail("cand@sirh.com")).thenReturn(Optional.empty());
        when(candidatRepo.findByUtilisateurEmail("cand@sirh.com")).thenReturn(Optional.of(candidat));
        when(candidatureRepo.findByCandidatId(10L)).thenReturn(List.of(cand));

        Map<String, Object> result = chatbotService.repondre("Quel est mon poste ?", "cand@sirh.com");

        String reponse = (String) result.get("reponse");
        assertTrue(reponse.contains("candidat"));
        assertTrue(reponse.contains("Offre Java Senior"));
    }
}
