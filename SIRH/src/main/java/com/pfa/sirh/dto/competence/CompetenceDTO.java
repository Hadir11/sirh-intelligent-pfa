package com.pfa.sirh.dto.competence;

import com.pfa.sirh.entity.enums.SourceCompetence;
import com.pfa.sirh.entity.enums.TypeCompetence;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompetenceDTO {
    private Long id;
    private String libelle;
    private TypeCompetence type;
    private SourceCompetence source;
    private Integer nombreEmployes;
    private Integer nombrePostes;
}