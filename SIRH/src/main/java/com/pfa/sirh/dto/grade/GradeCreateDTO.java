package com.pfa.sirh.dto.grade;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradeCreateDTO {

    @NotBlank(message = "Le libellé du grade est obligatoire")
    @Size(min = 2, max = 100, message = "Le libellé doit contenir entre 2 et 100 caractères")
    private String libelle;

    @NotNull(message = "L'échelon est obligatoire")
    @Positive(message = "L'échelon doit être positif")
    private Integer echelon;

    private Double indice;
    private Double valeurPoint;
    private Double salaireBase;
}