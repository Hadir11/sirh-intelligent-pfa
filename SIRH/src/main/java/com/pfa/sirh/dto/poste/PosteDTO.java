package com.pfa.sirh.dto.poste;

import com.pfa.sirh.entity.enums.StatutPoste;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PosteDTO {
    private Long id;
    private String intitule;
    private String niveau;
    private String typeContrat;
    private StatutPoste statut;
    private Long departementId;
    private String departementNom;
    private Set<String> competences;
    private Integer nombreEmployes;
    private Integer nombreCandidatsNecessaires;
}