package com.pfa.sirh.dto.candidature;

import com.pfa.sirh.entity.enums.StatutCandidature;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CandidatureDTO {
    private Long id;
    private LocalDateTime dateSoumission;
    private StatutCandidature statut;
    private Double scoreMatchingNLP;
    private Boolean surqualifie;
    private String commentaireIA;
    private boolean issuDuMatching;
    // Offre
    private Long offreId;
    private String offreTitre;
    // Candidat
    private Long candidatId;
    private String candidatNomComplet;
    private String candidatEmail;
    private boolean candidatCvDisponible;
    // Entretiens liés
    private Integer nombreEntretiens;
    private String candidatSituationFamiliale;

    private Integer candidatAnneesExperience;

    private Boolean candidatPhotoDisponible;
}