package com.stanica.vozkarte.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;

    private String email;
    //private String password; //nema lozinku, zbog bezbednosti, ona se posebno salje

    private String role; // USER, ADMIN

    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String phone;

    private Boolean verified;
}
