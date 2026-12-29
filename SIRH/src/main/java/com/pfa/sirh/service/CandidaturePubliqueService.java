package com.pfa.sirh.service;

import com.pfa.sirh.dto.public_.PostulerDTO;
import com.pfa.sirh.dto.public_.PostulerResponseDTO;
import com.pfa.sirh.entity.Candidat;
import com.pfa.sirh.entity.Candidature;
import com.pfa.sirh.entity.Competence;
import com.pfa.sirh.entity.OffreEmploi;
import com.pfa.sirh.entity.Utilisateur;
import com.pfa.sirh.entity.enums.ReponseSelection;
import com.pfa.sirh.entity.enums.Role;
import com.pfa.sirh.entity.enums.StatutCandidature;
import com.pfa.sirh.entity.enums.StatutOffre;
import com.pfa.sirh.repository.CandidatRepository;
import com.pfa.sirh.repository.CandidatureRepository;
import com.pfa.sirh.repository.CompetenceRepository;
import com.pfa.sirh.repository.OffreEmploiRepository;
import com.pfa.sirh.repository.UtilisateurRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CandidaturePubliqueService {

    private final UtilisateurRepository utilisateurRepo;
    private final CandidatRepository candidatRepo;
    private final CandidatureRepository candidatureRepo;
    private final OffreEmploiRepository offreRepo;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final IAService iaService;
    private final CompetenceRepository competenceRepo;

    @Value("${sirh.upload.cv-dir:uploads/cvs}")
    private String cvUploadDir;

    public PostulerResponseDTO postuler(PostulerDTO dto, MultipartFile cvFile, MultipartFile photoFile) throws IOException {

        // 1. Vérifier que l'offre existe et est ouverte
        OffreEmploi offre = offreRepo.findById(dto.getOffreId())
            .orElseThrow(() -> new EntityNotFoundException("Offre introuvable"));

        if (offre.getStatut() != StatutOffre.OUVERTE) {
            throw new RuntimeException("Cette offre n'est plus ouverte aux candidatures.");
        }

        long placesAcceptees = candidatureRepo.findByOffreId(offre.getId())
            .stream()
            .filter(c -> c.getReponse() == ReponseSelection.ACCEPTE)
            .count();

        int postes = offre.getNombrePostesVacants() != null
            ? offre.getNombrePostesVacants()
            : 1;

        if (placesAcceptees >= postes) {
            throw new RuntimeException("Cette offre ne recrute plus — tous les postes ont été pourvus.");
        }

        // 2. Valider le CV
        if (cvFile == null || cvFile.isEmpty()) {
            throw new RuntimeException("Le CV est obligatoire.");
        }
        String filename = cvFile.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".pdf")) {
            throw new RuntimeException("Seuls les fichiers PDF sont acceptés pour le CV.");
        }

        // 3. Créer ou récupérer l'Utilisateur
        boolean compteCree = false;
        String motDePasseTemporaire = null;
        Utilisateur utilisateur;

        if (utilisateurRepo.existsByEmail(dto.getEmail())) {
            utilisateur = utilisateurRepo.findByEmail(dto.getEmail()).orElseThrow();
        } else {
            motDePasseTemporaire = genererMotDePasse();
            utilisateur = utilisateurRepo.save(
                Utilisateur.builder()
                    .email(dto.getEmail())
                    .motDePasse(passwordEncoder.encode(motDePasseTemporaire))
                    .role(Role.CANDIDAT)
                    .actif(true)
                    .build()
            );
            compteCree = true;
        }

        // 4. Créer ou récupérer le Candidat
        Candidat candidat;
        if (candidatRepo.existsByEmail(dto.getEmail())) {
            candidat = candidatRepo.findByEmail(dto.getEmail()).orElseThrow();
            if (candidat.getUtilisateur() == null) {
                candidat.setUtilisateur(utilisateur);
            }
        } else {
            candidat = candidatRepo.save(
                Candidat.builder()
                    .nom(dto.getNom())
                    .prenom(dto.getPrenom())
                    .email(dto.getEmail())
                    .telephone(dto.getTelephone())
                    .datePostulation(LocalDate.now())
                    .utilisateur(utilisateur)
                    .build()
            );
        }

        // 5. Vérifier doublon candidature
        candidatureRepo.findByOffreIdAndCandidatId(offre.getId(), candidat.getId())
            .ifPresent(c -> {
                throw new RuntimeException(
                    "Vous avez déjà postulé à cette offre. Votre candidature est en cours de traitement.");
            });

        candidat.setSituationFamiliale(dto.getSituationFamiliale());
        candidat.setAnneesExperience(dto.getAnneesExperience());

        if (photoFile != null && !photoFile.isEmpty()) {
            Path uploadPhotoPath = Paths.get("uploads/photos");
            if (!Files.exists(uploadPhotoPath)) Files.createDirectories(uploadPhotoPath);
            String photoFilename = "candidat_" + candidat.getId() + "_photo.jpg";
            Path photoDest = uploadPhotoPath.resolve(photoFilename);
            Files.write(photoDest, photoFile.getBytes());
            candidat.setPhotoPath(photoDest.toString());
        }

        // 6. Sauvegarder le CV
        Path uploadPath = Paths.get(cvUploadDir);
        if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);
        String cvFilename = "candidat_" + candidat.getId() + "_offre_" + offre.getId() + "_cv.pdf";
        Path cvPath = uploadPath.resolve(cvFilename);
        Files.write(cvPath, cvFile.getBytes());
        candidat.setCvPath(cvPath.toString());

        // 7. Extraire les compétences du CV avant de créer la candidature
        extraireCompetencesDepuisCv(candidat, cvFile, filename);

        candidatRepo.save(candidat);

        // 8. Créer la candidature
        Candidature candidature = Candidature.builder()
            .dateSoumission(LocalDateTime.now())
            .statut(StatutCandidature.EN_ATTENTE)
            .surqualifie(false)
            .offre(offre)
            .candidat(candidat)
            .build();

        Candidature saved = candidatureRepo.save(candidature);

        // 9. Calculer le score NLP
        calculerScoreMatching(candidat, offre, saved);

        if (saved.getScoreMatchingNLP() != null && saved.getScoreMatchingNLP() == 0.0) {
            saved.setStatut(StatutCandidature.REJETEE);
            saved.setReponse(ReponseSelection.REFUSE);
            saved.setCommentaireIA("Profil non compatible avec les exigences du poste.");
            candidatureRepo.save(saved);
            emailService.envoyerEmailRefus(saved, offre);
            log.info("Candidature {} rejetée automatiquement (score NLP = 0)", saved.getId());
        }

        // 10. Envoyer l'email de confirmation (non bloquant)
        boolean emailEnvoye = emailService.envoyerEmailCandidatureRecue(
            candidat, offre, motDePasseTemporaire, compteCree);

        String messageRetour = "Votre candidature a bien été enregistrée ! ";
        String motDePasseFallback = null;
        if (compteCree) {
            if (emailEnvoye) {
                messageRetour += "Vos identifiants de connexion vous ont été envoyés par email.";
            } else {
                messageRetour += "L'email d'identifiants n'a pas pu être envoyé. "
                    + "Conservez le mot de passe temporaire affiché ci-dessous pour vous connecter.";
                motDePasseFallback = motDePasseTemporaire;
            }
        }

        log.info("Candidature {} créée pour {} à l'offre '{}'",
            saved.getId(), dto.getEmail(), offre.getTitre());

        return PostulerResponseDTO.builder()
            .candidatureId(saved.getId())
            .message(messageRetour)
            .candidatEmail(dto.getEmail())
            .compteCreee(compteCree)
            .motDePasseTemporaire(motDePasseFallback)
            .build();
    }

    @SuppressWarnings("unchecked")
    private void extraireCompetencesDepuisCv(Candidat candidat, MultipartFile cvFile, String filename) {
        try {
            Set<Competence> toutesCompetences = new HashSet<>(competenceRepo.findAll());
            Map<String, Object> extraction = iaService.extraireCompetencesCV(
                cvFile.getBytes(), filename, toutesCompetences);

            List<Map<String, Object>> detectees = (List<Map<String, Object>>)
                extraction.getOrDefault("competencesDetectees", new ArrayList<>());

            if (!detectees.isEmpty()) {
                Set<Long> ids = detectees.stream()
                    .map(m -> Long.valueOf(m.get("id").toString()))
                    .collect(Collectors.toSet());
                candidat.getCompetences().addAll(competenceRepo.findAllById(ids));
                log.info("{} compétence(s) extraites du CV de {}", detectees.size(), candidat.getEmail());
            }
        } catch (Exception e) {
            log.warn("Extraction compétences CV non effectuée : {}", e.getMessage());
        }
    }

    private void calculerScoreMatching(Candidat candidat, OffreEmploi offre, Candidature saved) {
        try {
            Set<Competence> competencesPoste = offre.getPoste() != null
                ? offre.getPoste().getCompetencesRequises()
                : new HashSet<>();

            Map<String, Object> scoreResult = iaService.calculerScoreMatching(
                competencesPoste,
                candidat.getCompetences(),
                offre.getPoste() != null ? offre.getPoste().getIntitule() : "",
                offre.getPoste() != null ? offre.getPoste().getNiveau() : "",
                candidat.getAnneesExperience()
            );

            Object scoreObj = scoreResult.get("score");
            if (scoreObj instanceof Number number) {
                saved.setScoreMatchingNLP(number.doubleValue());
            }
            Object surqualifie = scoreResult.get("surqualifie");
            saved.setSurqualifie(surqualifie instanceof Boolean b && b);
            saved.setCommentaireIA((String) scoreResult.getOrDefault("commentaireIA", ""));
            candidatureRepo.save(saved);

            log.info("Score NLP calculé pour candidature {} : {}", saved.getId(), saved.getScoreMatchingNLP());
        } catch (Exception e) {
            log.warn("Score NLP non calculé : {}", e.getMessage());
        }
    }

    private String genererMotDePasse() {
        String chars = "ABCDEFGHJKMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789@#$";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        return sb.toString();
    }
}
