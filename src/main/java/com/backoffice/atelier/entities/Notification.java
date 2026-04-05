package com.backoffice.atelier.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String message;

    @Column(name = "dateenvoi")
    private LocalDateTime date;

    @Column(nullable = false)
    private Boolean lue = false;

    @Column(name = "typenotif", nullable = false)
    private String typeNotif;

    @ManyToOne
    @JoinColumn(name = "utilisateurid", nullable = false)
    private Utilisateur utilisateur;
}