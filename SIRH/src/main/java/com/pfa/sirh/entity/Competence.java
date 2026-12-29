package com.pfa.sirh.entity;

import com.pfa.sirh.entity.enums.SourceCompetence;
import com.pfa.sirh.entity.enums.TypeCompetence;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "competences")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Competence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String libelle;

    @Enumerated(EnumType.STRING)
    private TypeCompetence type;

    @Enumerated(EnumType.STRING)
    private SourceCompetence source;
}