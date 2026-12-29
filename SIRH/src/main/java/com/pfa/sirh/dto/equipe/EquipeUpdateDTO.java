package com.pfa.sirh.dto.equipe;

import lombok.Data;

@Data
public class EquipeUpdateDTO {
    private String nom;
    private String description;
    private Long managerId;
}