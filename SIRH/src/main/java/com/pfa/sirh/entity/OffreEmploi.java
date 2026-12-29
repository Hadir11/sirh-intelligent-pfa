package com.pfa.sirh.entity;

import com.pfa.sirh.entity.enums.StatutOffre;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "offres_emploi")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OffreEmploi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    private LocalDate datePublication;
    private LocalDate dateExpiration;

    @Enumerated(EnumType.STRING)
    private StatutOffre statut;
    @Builder.Default
    private Integer nombreCandidatsNecessaires = 1;
    @Builder.Default
    private Boolean genereeParIA = false;

    // Nombre de postes à pourvoir — détermine combien de candidats seront sélectionnés
    @Builder.Default
    private Integer nombrePostesVacants = 1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poste_id")
    private Poste poste;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recruteur_id")
    private Employe recruteur;
}