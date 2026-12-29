package com.pfa.sirh.dto.formation;

import lombok.Data;

import java.util.Set;

@Data
public class FormationUpdateDTO {
    private String titre;
    private Integer dureeHeures;
    private String lieu;
    private String niveau;
    private Set<Long> competenceIds;
}