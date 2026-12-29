package com.pfa.sirh.dto.candidat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Set;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CandidatDTO {
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private LocalDate datePostulation;
    private String cvPath;
    private boolean cvDisponible;
    private Long utilisateurId;
    private Set<String> competences;
    private String situationFamiliale;
    private Integer anneesExperience;
    private String photoPath;
    private boolean photoDisponible;
}