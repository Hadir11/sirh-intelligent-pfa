package com.pfa.sirh.dto.entretien;

import com.pfa.sirh.entity.enums.StatutEntretien;
import com.pfa.sirh.entity.enums.TypeEntretien;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EntretienDTO {
    private Long id;
    private LocalDateTime dateHeure;
    private String lieu;
    private TypeEntretien type;
    private StatutEntretien statut;
    private Double noteGlobale;
    private Long candidatureId;
    private String candidatNomComplet;
    private String offreTitre;
}