package com.pfa.sirh.dto.equipe;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EquipeDTO {
    private Long id;
    private String nom;
    private String description;
    private Long departementId;
    private String departementNom;
    private Long managerId;
    private String managerNomComplet;
    private Integer nombreMembres;
}