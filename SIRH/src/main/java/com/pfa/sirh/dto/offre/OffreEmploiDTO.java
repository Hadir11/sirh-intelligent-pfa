package com.pfa.sirh.dto.offre;

import com.pfa.sirh.entity.enums.StatutOffre;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class OffreEmploiDTO {
    private Long id;
    private String titre;
    private String description;
    private LocalDate datePublication;
    private LocalDate dateExpiration;
    private StatutOffre statut;
    private Boolean genereeParIA;
    private Long posteId;
    private String posteIntitule;
    private Long recruteurId;
    private String recruteurNomComplet;
    private Long nombreCandidatures;
    private Integer nombreCandidatsNecessaires;
}