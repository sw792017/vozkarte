package com.stanica.vozkarte.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "app_user") // jer je "user" rezervisana reč u nekim bazama
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

<<<<<<< Updated upstream
    private String role; // npr. USER, ADMIN
=======
    @Enumerated(EnumType.STRING) // Čuva string vrednost enum-a u bazi
    @Column(nullable = false)
    private Role role;
>>>>>>> Stashed changes

    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String phone;

    @Column(nullable = false)
    private Boolean verified = false; // podrazumevano nije potvrđen
}