package com.pfa.sirh.dto.grade;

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
public class GradeUpdateDTO {

    @Size(min = 2, max = 100, message = "Le libellé doit contenir entre 2 et 100 caractères")
    private String libelle;

    @Positive(message = "L'échelon doit être positif")
    private Integer echelon;

    private Double indice;
    private Double valeurPoint;
    private Double salaireBase;
}