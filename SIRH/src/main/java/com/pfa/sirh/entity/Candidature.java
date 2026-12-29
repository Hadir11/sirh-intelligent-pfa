package com.pfa.sirh.entity;

import com.pfa.sirh.entity.enums.ReponseSelection;
import com.pfa.sirh.entity.enums.StatutCandidature;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "candidatures")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dateSoumission;

    @Enumerated(EnumType.STRING)
    private StatutCandidature statut;

    private Double scoreMatchingNLP;

    @Builder.Default
    private Boolean surqualifie = false;

    @Column(columnDefinition = "TEXT")
    private String commentaireIA;

    // ── Classement & sélection ─────────────────────────────
    private Double scoreFinal;
    private Integer rangClassement;

    @Builder.Default
    private Boolean selectionne = false;

    private String tokenConfirmation;

    private LocalDateTime confirmationEnvoyeeAt;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ReponseSelection reponse = ReponseSelection.EN_ATTENTE;

    private LocalDateTime dateReponse;

    // ── Relations ──────────────────────────────────────────
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "offre_id", nullable = false)
    private OffreEmploi offre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidat_id", nullable = false)
    private Candidat candidat;
}