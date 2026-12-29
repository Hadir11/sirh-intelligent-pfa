package com.pfa.sirh.dto.selection;

import com.pfa.sirh.entity.enums.ReponseSelection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ClassementDTO {
    private Long candidatureId;
    private Long candidatId;
    private String candidatNomComplet;
    private String candidatEmail;
    private Integer rang;
    private Double scoreNLP;
    private Double scoreMoyenEntretiens;  // sur 20
    private Double scoreNormalise;        // sur 100 (notesMoy * 5)
    private Double scoreFinal;            // sur 100 (combiné)
    private ReponseSelection reponse;
    private Boolean selectionne;
    private Boolean cvDisponible;
    // Indique si ce candidat occupe une place qui doit être pourvue
    private Boolean dansListePrincipale;
}