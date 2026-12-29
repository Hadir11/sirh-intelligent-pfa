package com.pfa.sirh.dto.public_;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PostulerResponseDTO {
    private Long candidatureId;
    private String message;
    private String candidatEmail;
    private boolean compteCreee;
    private String motDePasseTemporaire;
}