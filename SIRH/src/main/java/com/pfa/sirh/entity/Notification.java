package com.pfa.sirh.entity;

import com.pfa.sirh.entity.enums.TypeNotif;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    private TypeNotif type;
    @Builder.Default
    private Boolean lu = false;

    private LocalDateTime dateEnvoi;
    @Builder.Default
    private String canal = "RABBITMQ";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employe_id")
    private Employe employe;
}