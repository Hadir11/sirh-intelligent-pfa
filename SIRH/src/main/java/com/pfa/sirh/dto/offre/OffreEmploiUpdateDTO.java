package com.pfa.sirh.dto.offre;

import com.pfa.sirh.entity.enums.StatutOffre;
import lombok.Data;

import java.time.LocalDate;

@Data
public class OffreEmploiUpdateDTO {
    private String titre;
    private String description;
    private LocalDate dateExpiration;
    private StatutOffre statut;
    private Integer nombreCandidatsNecessaires;
}