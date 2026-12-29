package com.pfa.sirh.dto.employe;

import com.pfa.sirh.entity.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeDTO {

    private Long id;
    private String matricule;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private LocalDate dateEmbauche;
    private String telephone;
    private String adresse;
    private String situationFamiliale;
    private String photo;

    // Infos liées (IDs + labels — pas d'entités imbriquées)
    private Long utilisateurId;
    private String email;
    private Role role;

    private Long departementId;
    private String departementNom;

    private Long posteId;
    private String posteIntitule;

    private Long gradeId;
    private String gradeLibelle;
    private Integer gradeEchelon;

    // Compétences (labels uniquement)
    private Set<String> competences;
    private Long equipeId;
    private String equipeNom;
}