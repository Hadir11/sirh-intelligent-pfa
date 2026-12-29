package com.pfa.sirh.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "formations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "competencesCiblees")
@EqualsAndHashCode(exclude = "competencesCiblees")
public class Formation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    private Integer dureeHeures;

    private String lieu;

    private String niveau;

    @Builder.Default
    private Boolean recommandeeParIA = false;

    @ManyToMany
    @JoinTable(
        name = "formation_competence",
        joinColumns = @JoinColumn(name = "formation_id"),
        inverseJoinColumns = @JoinColumn(name = "competence_id")
    )
    @Builder.Default
    private Set<Competence> competencesCiblees = new HashSet<>();
}