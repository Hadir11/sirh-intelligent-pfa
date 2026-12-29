package com.pfa.sirh.entity;

import com.pfa.sirh.entity.enums.StatutPoste;
import jakarta.persistence.*;
import lombok.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "postes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Poste {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String intitule;

    private String niveau;

    private String typeContrat;

    @Enumerated(EnumType.STRING)
    private StatutPoste statut;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departement_id")
    private Departement departement;
    
    @ManyToMany
    @JoinTable(
        name = "poste_competence",
        joinColumns = @JoinColumn(name = "poste_id"),
        inverseJoinColumns = @JoinColumn(name = "competence_id")
    )
    @Builder.Default
    private Set<Competence> competencesRequises = new HashSet<>();
}