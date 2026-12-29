package com.pfa.sirh.dto.competence;

import com.pfa.sirh.entity.enums.TypeCompetence;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompetenceCreateDTO {

    @NotBlank(message = "Le libellé de la compétence est obligatoire")
    private String libelle;

    @NotNull(message = "Le type est obligatoire")
    private TypeCompetence type;
}