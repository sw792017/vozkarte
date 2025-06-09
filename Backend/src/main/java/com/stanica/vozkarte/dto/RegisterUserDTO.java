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
public class RegisterUserDTO {
    //id se automatcki pravi

    private String email;
    private String password;  // raw lozinka

    //role ne odredjuje on

    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String phone;
}
