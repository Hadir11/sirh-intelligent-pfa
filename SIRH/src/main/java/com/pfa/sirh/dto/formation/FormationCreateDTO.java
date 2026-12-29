package com.pfa.sirh.dto.formation;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Set;

@Data
public class FormationCreateDTO {

    @NotBlank(message = "Le titre est obligatoire")
    private String titre;

    private Integer dureeHeures;
    private String lieu;
    private String niveau;
    private Set<Long> competenceIds;
}