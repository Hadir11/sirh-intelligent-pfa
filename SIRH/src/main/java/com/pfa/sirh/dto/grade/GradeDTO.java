package com.pfa.sirh.dto.grade;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradeDTO {
    private Long id;
    private String libelle;
    private Integer echelon;
    private Double indice;
    private Double valeurPoint;
    private Double salaireBase;
    private Integer nombreEmployes;
}