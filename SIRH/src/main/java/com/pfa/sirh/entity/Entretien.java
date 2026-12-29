package com.pfa.sirh.entity;

import com.pfa.sirh.entity.enums.StatutEntretien;
import com.pfa.sirh.entity.enums.TypeEntretien;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "entretiens")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Entretien {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dateHeure;

    private String lieu;

    @Enumerated(EnumType.STRING)
    private TypeEntretien type;

    @Enumerated(EnumType.STRING)
    private StatutEntretien statut;

    private Double noteGlobale;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidature_id", nullable = false)
    private Candidature candidature;
}