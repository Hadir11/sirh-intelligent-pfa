package com.pfa.sirh.service;

import com.pfa.sirh.entity.Candidat;
import com.pfa.sirh.entity.Candidature;
import com.pfa.sirh.entity.Employe;
import com.pfa.sirh.entity.Entretien;
import com.pfa.sirh.entity.OffreEmploi;
import com.pfa.sirh.entity.Poste;
import com.pfa.sirh.entity.Utilisateur;
import com.pfa.sirh.entity.enums.TypeEntretien;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    private EmailService emailService;
    private Candidat candidat;
    private Candidature candidature;
    private OffreEmploi offre;
    private Employe employe;
    private Poste poste;
    private Entretien entretien;

    @BeforeEach
    void setUp() {
        emailService = new EmailService(mailSender);
        ReflectionTestUtils.setField(emailService, "mailUsername", "sirh@sirh.com");
        ReflectionTestUtils.setField(emailService, "fromEmail", "SIRH <sirh@sirh.com>");
        ReflectionTestUtils.setField(emailService, "baseUrl", "http://localhost:8082");
        ReflectionTestUtils.setField(emailService, "frontUrl", "http://localhost:4200");

        candidat = Candidat.builder()
            .id(1L).nom("Cherif").prenom("Mohamed").email("candidat@sirh.com")
            .build();
        candidature = Candidature.builder()
            .candidat(candidat).scoreFinal(88.5).rangClassement(1)
            .build();
        offre = new OffreEmploi();
        offre.setId(1L);
        offre.setTitre("Développeur Full Stack");

        Utilisateur user = new Utilisateur();
        user.setEmail("employe@sirh.com");
        employe = Employe.builder()
            .nom("Benali").prenom("Sara").utilisateur(user)
            .build();

        poste = new Poste();
        poste.setIntitule("Chef de Projet IT");

        entretien = Entretien.builder()
            .type(TypeEntretien.RH).dateHeure(LocalDateTime.now().plusDays(3)).lieu("Bureau RH")
            .build();
    }

    private List<Boolean> appelerToutesLesMethodes() {
        return List.of(
            emailService.envoyerEmailConfirmation(candidature, offre, "token1"),
            emailService.envoyerEmailRefus(candidature, offre),
            emailService.envoyerEmailCandidatureRecue(candidat, offre, "Temp1234", true),
            emailService.envoyerEmailPropositionMatching(candidat, offre, "token2", 85.0),
            emailService.envoyerEmailPropositionMobilite(employe, poste, "token3", 90.0),
            emailService.envoyerEmailRecommandationFormation(employe, "Chef de Projet", List.of("Docker")),
            emailService.envoyerEmailEntretien(candidat, offre, entretien)
        );
    }

    @Test
    void envoisReussisRetournentTrue() {
        List<Boolean> resultats = appelerToutesLesMethodes();
        assertTrue(resultats.stream().allMatch(Boolean::booleanValue));
        verify(mailSender, times(7)).send(any(SimpleMailMessage.class));
    }

    @Test
    void echecSmtpNeLeveJamaisExceptionEtRetourneFalse() {
        doThrow(new MailSendException("550 Mailbox unavailable"))
            .when(mailSender).send(any(SimpleMailMessage.class));

        List<Boolean> resultats = assertDoesNotThrow(this::appelerToutesLesMethodes);
        assertTrue(resultats.stream().noneMatch(Boolean::booleanValue));
        verify(mailSender, times(7)).send(any(SimpleMailMessage.class));
    }

    @Test
    void echecAuthentificationSmtpNeLevePasException() {
        doThrow(new MailAuthenticationException("535 Username and Password not accepted"))
            .when(mailSender).send(any(SimpleMailMessage.class));

        List<Boolean> resultats = assertDoesNotThrow(this::appelerToutesLesMethodes);
        assertTrue(resultats.stream().noneMatch(Boolean::booleanValue));
    }

    @Test
    void smtpNonConfigureIgnoreLesEnvoisSansAppelerMailSender() {
        ReflectionTestUtils.setField(emailService, "mailUsername", "  ");

        List<Boolean> resultats = assertDoesNotThrow(this::appelerToutesLesMethodes);
        assertTrue(resultats.stream().noneMatch(Boolean::booleanValue));
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void motDePasseTemporaireInclusUniquementSiNouveauCompte() {
        assertTrue(emailService.envoyerEmailCandidatureRecue(candidat, offre, "Secret123", true));
        assertTrue(emailService.envoyerEmailCandidatureRecue(candidat, offre, null, false));

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(2)).send(captor.capture());
        assertTrue(captor.getAllValues().get(0).getText().contains("Secret123"));
        assertFalse(captor.getAllValues().get(1).getText().contains("Mot de passe temporaire"));
    }
}
