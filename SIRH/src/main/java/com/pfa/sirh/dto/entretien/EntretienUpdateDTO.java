package com.pfa.sirh.dto.entretien;

import com.pfa.sirh.entity.enums.StatutEntretien;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EntretienUpdateDTO {
    private LocalDateTime dateHeure;
    private String lieu;
    private StatutEntretien statut;
    private Double noteGlobale;
}