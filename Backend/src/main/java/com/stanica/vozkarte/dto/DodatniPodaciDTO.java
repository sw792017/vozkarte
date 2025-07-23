package com.stanica.vozkarte.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DodatniPodaciDTO {
    private Long ticketId;
    private String firstName;
    private String lastName;
    private Date birthDate;
    private String email;
    private String phone;
}
