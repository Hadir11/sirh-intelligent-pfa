package com.pfa.sirh;

import com.pfa.sirh.entity.*;
import com.pfa.sirh.entity.enums.*;
import com.pfa.sirh.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final UtilisateurRepository    utilisateurRepo;
    private final DepartementRepository    departementRepo;
    private final GradeRepository          gradeRepo;
    private final CompetenceRepository     competenceRepo;
    private final PosteRepository          posteRepo;
    private final EmployeRepository        employeRepo;
    private final CandidatRepository       candidatRepo;
    private final OffreEmploiRepository    offreRepo;
    private final CandidatureRepository    candidatureRepo;
    private final EntretienRepository      entretienRepo;

    @Override
    public void run(String... args) {

        if (utilisateurRepo.count() > 0) {
            log.info("Donnees deja presentes - DataLoader ignore.");
            return;
        }

        log.info("Chargement des données de test...");

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // ── UTILISATEURS ─────────────────────────────────────
        Utilisateur uAdmin = utilisateurRepo.save(
            Utilisateur.builder()
                .email("admin@sirh.com")
                .motDePasse(encoder.encode("admin123"))
                .role(Role.ADMIN_RH)
                .actif(true)
                .build()
        );

        Utilisateur uManager = utilisateurRepo.save(
            Utilisateur.builder()
                .email("manager@sirh.com")
                .motDePasse(encoder.encode("manager123"))
                .role(Role.MANAGER)
                .actif(true)
                .build()
        );

        Utilisateur uRecruteur = utilisateurRepo.save(
            Utilisateur.builder()
                .email("recruteur@sirh.com")
                .motDePasse(encoder.encode("recruteur123"))
                .role(Role.RECRUTEUR)
                .actif(true)
                .build()
        );

        Utilisateur uCandidat = utilisateurRepo.save(
            Utilisateur.builder()
                .email("candidat@gmail.com")
                .motDePasse(encoder.encode("candidat123"))
                .role(Role.CANDIDAT)
                .actif(true)
                .build()
        );

        // ── DEPARTEMENTS ─────────────────────────────────────
        Departement dIT = departementRepo.save(
            Departement.builder()
                .nom("Informatique")
                .description("Département IT")
                .service("Technique")
                .build()
        );

        Departement dRH = departementRepo.save(
            Departement.builder()
                .nom("Ressources Humaines")
                .description("Département RH")
                .service("Administratif")
                .build()
        );

        // ── GRADES (échelon fusionné directement dedans) ─────
        Grade gIngenieur = gradeRepo.save(
            Grade.builder()
                .libelle("Ingénieur d'État")
                .echelon(2)
                .indice(400.0)
                .valeurPoint(45.0)
                .salaireBase(18000.0)
                .build()
        );

        Grade gTechnicien = gradeRepo.save(
            Grade.builder()
                .libelle("Technicien Supérieur")
                .echelon(1)
                .indice(300.0)
                .valeurPoint(35.0)
                .salaireBase(12000.0)
                .build()
        );

        // ── COMPETENCES ───────────────────────────────────────
        Competence cJava = competenceRepo.save(
            Competence.builder()
                .libelle("Java")
                .type(TypeCompetence.TECHNIQUE)
                .source(SourceCompetence.MANUELLE)
                .build()
        );

        Competence cSpring = competenceRepo.save(
            Competence.builder()
                .libelle("Spring Boot")
                .type(TypeCompetence.TECHNIQUE)
                .source(SourceCompetence.MANUELLE)
                .build()
        );

        Competence cAngular = competenceRepo.save(
            Competence.builder()
                .libelle("Angular")
                .type(TypeCompetence.TECHNIQUE)
                .source(SourceCompetence.MANUELLE)
                .build()
        );

        Competence cDocker = competenceRepo.save(
            Competence.builder()
                .libelle("Docker")
                .type(TypeCompetence.TECHNIQUE)
                .source(SourceCompetence.MANUELLE)
                .build()
        );

        Competence cPython = competenceRepo.save(
            Competence.builder()
                .libelle("Python")
                .type(TypeCompetence.TECHNIQUE)
                .source(SourceCompetence.MANUELLE)
                .build()
        );

        Competence cKubernetes = competenceRepo.save(
            Competence.builder()
                .libelle("Kubernetes")
                .type(TypeCompetence.TECHNIQUE)
                .source(SourceCompetence.MANUELLE)
                .build()
        );

        // ── POSTES ────────────────────────────────────────────
        Poste pDevFullStack = posteRepo.save(
            Poste.builder()
                .intitule("Développeur Full Stack")
                .niveau("Senior")
                .typeContrat("CDI")
                .statut(StatutPoste.OUVERT)
                .departement(dIT)
                .competencesRequises(Set.of(cJava, cSpring, cAngular))
                .build()
        );

        Poste pChefProjet = posteRepo.save(
            Poste.builder()
                .intitule("Chef de Projet IT")
                .niveau("Senior")
                .typeContrat("CDI")
                .statut(StatutPoste.OUVERT)
                .departement(dIT)
                .competencesRequises(Set.of(cJava, cDocker, cKubernetes))
                .build()
        );

        Poste pRHGeneraliste = posteRepo.save(
            Poste.builder()
                .intitule("RH Généraliste")
                .niveau("Junior")
                .typeContrat("CDI")
                .statut(StatutPoste.FERME)
                .departement(dRH)
                .build()
        );

        // ── EMPLOYES ──────────────────────────────────────────
        Employe admin = employeRepo.save(
            Employe.builder()
                .matricule("EMP001")
                .nom("Benali").prenom("Sara")
                .dateNaissance(LocalDate.of(1985, 3, 15))
                .dateEmbauche(LocalDate.of(2015, 9, 1))
                .telephone("0555123456")
                .situationFamiliale("Mariée")
                .utilisateur(uAdmin)
                .departement(dRH)
                .poste(pRHGeneraliste)
                .grade(gIngenieur)
                .competences(Set.of(cJava, cSpring))
                .build()
        );

        Employe manager = employeRepo.save(
            Employe.builder()
                .matricule("EMP002")
                .nom("Meziane").prenom("Karim")
                .dateNaissance(LocalDate.of(1980, 7, 22))
                .dateEmbauche(LocalDate.of(2010, 1, 15))
                .telephone("0555654321")
                .situationFamiliale("Marié")
                .utilisateur(uManager)
                .departement(dIT)
                .poste(pChefProjet)
                .grade(gIngenieur)
                .competences(Set.of(cJava, cSpring, cDocker, cKubernetes))
                .build()
        );

        Employe recruteur = employeRepo.save(
            Employe.builder()
                .matricule("EMP003")
                .nom("Hammadi").prenom("Nadia")
                .dateNaissance(LocalDate.of(1990, 11, 5))
                .dateEmbauche(LocalDate.of(2018, 4, 1))
                .telephone("0555789012")
                .situationFamiliale("Célibataire")
                .utilisateur(uRecruteur)
                .departement(dRH)
                .poste(pRHGeneraliste)
                .grade(gTechnicien)
                .build()
        );

        // ── CANDIDAT ──────────────────────────────────────────
        Candidat candidat = candidatRepo.save(
            Candidat.builder()
                .nom("Cherif").prenom("Mohamed")
                .email("candidat@gmail.com")
                .telephone("0666123456")
                .datePostulation(LocalDate.now())
                .utilisateur(uCandidat)
                .build()
        );

        // ── OFFRE EMPLOI ──────────────────────────────────────
        OffreEmploi offre = offreRepo.save(
            OffreEmploi.builder()
                .titre("Développeur Full Stack Java/Angular")
                .description("Nous recherchons un développeur expérimenté.")
                .datePublication(LocalDate.now())
                .dateExpiration(LocalDate.now().plusDays(30))
                .statut(StatutOffre.OUVERTE)
                .genereeParIA(false)
                .poste(pDevFullStack)
                .recruteur(recruteur)
                .build()
        );

        // ── CANDIDATURE ───────────────────────────────────────
        Candidature candidature = candidatureRepo.save(
            Candidature.builder()
                .dateSoumission(LocalDateTime.now())
                .statut(StatutCandidature.EN_ATTENTE)
                .scoreMatchingNLP(85.5)
                .surqualifie(false)
                .commentaireIA("Profil bien aligné avec le poste.")
                .offre(offre)
                .candidat(candidat)
                .build()
        );

        // ── ENTRETIEN ─────────────────────────────────────────
        entretienRepo.save(
            Entretien.builder()
                .dateHeure(LocalDateTime.now().plusDays(7))
                .lieu("Salle de réunion A")
                .type(TypeEntretien.RH)
                .statut(StatutEntretien.PLANIFIE)
                .candidature(candidature)
                .build()
        );

        log.info("Données de test chargées avec succès !");
        log.info("Admin     → admin@sirh.com      / admin123");
        log.info("Manager   → manager@sirh.com    / manager123");
        log.info("Recruteur → recruteur@sirh.com  / recruteur123");
        log.info("Candidat  → candidat@gmail.com  / candidat123");
    }
}