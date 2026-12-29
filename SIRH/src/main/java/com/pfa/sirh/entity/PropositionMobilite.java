package com.pfa.sirh.entity;

import com.pfa.sirh.entity.enums.StatutMobilite;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "propositions_mobilite")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PropositionMobilite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employe_id", nullable = false)
    private Employe employe;

    private String posteActuelLabel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poste_suggere_id", nullable = false)
    private Poste posteSuggere;

    private Double score;

    @Enumerated(EnumType.STRING)
    private StatutMobilite statut;

    private String token;

    private LocalDateTime dateProposition;
    private LocalDateTime dateReponse;
}