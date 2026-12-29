package com.pfa.sirh.dto.entretien;

import com.pfa.sirh.entity.enums.TypeEntretien;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EntretienCreateDTO {

    @NotNull(message = "La candidature est obligatoire")
    private Long candidatureId;

    @NotNull(message = "La date et heure sont obligatoires")
    private LocalDateTime dateHeure;

    private String lieu;

    @NotNull(message = "Le type est obligatoire")
    private TypeEntretien type;
}