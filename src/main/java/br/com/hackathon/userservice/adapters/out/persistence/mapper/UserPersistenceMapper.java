package br.com.hackathon.userservice.adapters.out.persistence.mapper;

import br.com.hackathon.userservice.adapters.out.persistence.entity.UserEntity;
import br.com.hackathon.userservice.domain.model.User;

public final class UserPersistenceMapper {

    private UserPersistenceMapper() {}

    public static User toDomain(UserEntity e) {
        if (e == null) return null;
        return User.builder()
                .id(e.getId())
                .type(e.getType())
                .name(e.getName())
                .document(e.getDocument())
                .email(e.getEmail())
                .phone(e.getPhone())
                .birthDate(e.getBirthDate())
                .specialty(e.getSpecialty())
                .notes(e.getNotes())
                .createdAt(e.getCreatedAt())
                .lastModifiedAt(e.getLastModifiedAt())
                .build();
    }

    public static UserEntity toEntity(User d) {
        if (d == null) return null;
        return UserEntity.builder()
                .id(d.getId())
                .type(d.getType())
                .name(d.getName())
                .document(d.getDocument())
                .email(d.getEmail())
                .phone(d.getPhone())
                .birthDate(d.getBirthDate())
                .specialty(d.getSpecialty())
                .notes(d.getNotes())
                .createdAt(d.getCreatedAt())
                .lastModifiedAt(d.getLastModifiedAt())
                .build();
    }
}
