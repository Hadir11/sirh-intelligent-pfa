package com.pfa.sirh.dto.offre;

import com.pfa.sirh.entity.enums.StatutOffre;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class OffreEmploiCreateDTO {

    private Integer nombrePostesVacants = 1;

    @NotBlank(message = "Le titre est obligatoire")
    private String titre;

    private String description;

    @NotNull(message = "La date de publication est obligatoire")
    private LocalDate datePublication;

    private LocalDate dateExpiration;

    @NotNull(message = "Le statut est obligatoire")
    private StatutOffre statut;

    @NotNull(message = "Le poste est obligatoire")
    private Long posteId;

    @NotNull(message = "Le recruteur est obligatoire")
    private Long recruteurId;
    @NotNull(message = "Le nombre de candidats est obligatoire")
    
    private Integer nombreCandidatsNecessaires = 1;
}