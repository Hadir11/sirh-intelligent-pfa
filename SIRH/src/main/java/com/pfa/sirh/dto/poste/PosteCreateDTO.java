package com.pfa.sirh.dto.poste;

import com.pfa.sirh.entity.enums.StatutPoste;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PosteCreateDTO {

    @NotBlank(message = "L'intitulé du poste est obligatoire")
    private String intitule;

    private String niveau;
    private String typeContrat;

    @NotNull(message = "Le statut est obligatoire")
    private StatutPoste statut;

    @NotNull(message = "Le département est obligatoire")
    private Long departementId;

    private Set<Long> competenceIds;

    @Builder.Default
    private Integer nombreCandidatsNecessaires = 1;
}