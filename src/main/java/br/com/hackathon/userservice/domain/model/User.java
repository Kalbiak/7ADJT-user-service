package br.com.hackathon.userservice.domain.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    private Long id;
    private UserType type;
    private String name;
    private String document;
    private String email;
    private String phone;
    private LocalDate birthDate;
    private String specialty;
    private String notes;
    private OffsetDateTime createdAt;
    private OffsetDateTime lastModifiedAt;
}
