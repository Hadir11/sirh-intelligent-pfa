package com.pfa.sirh.dto.employe;

import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

@Data
public class EmployeUpdateDTO {

    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private String telephone;
    private String adresse;
    private String situationFamiliale;
    private String photo;

    private Long departementId;
    private Long posteId;
    private Long gradeId;
    private Long equipeId;

    private Set<Long> competenceIds;
}