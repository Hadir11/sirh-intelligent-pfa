package com.pfa.sirh.dto.employe;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

@Data
public class EmployeCreateDTO {

    @NotBlank(message = "Le matricule est obligatoire")
    private String matricule;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    private LocalDate dateNaissance;
    private LocalDate dateEmbauche;
    private String telephone;
    private String adresse;
    private String situationFamiliale;
    private String photo;

    @NotNull(message = "L'utilisateur est obligatoire")
    private Long utilisateurId;

    private Long departementId;
    private Long posteId;
    private Long gradeId;
    

    // IDs des compétences à associer
    private Set<Long> competenceIds;
}