package com.pfa.sirh.dto.candidature;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CandidatureCreateDTO {

    @NotNull(message = "L'offre est obligatoire")
    private Long offreId;

    @NotNull(message = "Le candidat est obligatoire")
    private Long candidatId;

    private Boolean viaMatchingIA;
}