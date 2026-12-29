package com.pfa.sirh.dto.formation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class FormationDTO {
    private Long id;
    private String titre;
    private Integer dureeHeures;
    private String lieu;
    private String niveau;
    private Boolean recommandeeParIA;
    private Set<String> competencesCiblees;
}