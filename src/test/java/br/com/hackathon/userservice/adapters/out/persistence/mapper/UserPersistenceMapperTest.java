package br.com.hackathon.userservice.adapters.out.persistence.mapper;

import br.com.hackathon.userservice.adapters.out.persistence.entity.UserEntity;
import br.com.hackathon.userservice.domain.model.User;
import br.com.hackathon.userservice.domain.model.UserType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class UserPersistenceMapperTest {

    @Test
    void toDomain_and_toEntity_shouldMapBothWays() {
        var created = OffsetDateTime.now().minusDays(1);
        var updated = OffsetDateTime.now();

        var entity = UserEntity.builder()
                .id(5L).type(UserType.PATIENT).name("Ana").document("123")
                .email("a@a.com").phone("111").birthDate(LocalDate.parse("2000-10-20"))
                .specialty("CLINICO").notes("n")
                .createdAt(created).lastModifiedAt(updated)
                .build();

        var d = UserPersistenceMapper.toDomain(entity);
        assertThat(d.getId()).isEqualTo(5L);
        assertThat(d.getType()).isEqualTo(UserType.PATIENT);
        assertThat(d.getBirthDate()).hasToString("2000-10-20");

        var e2 = UserPersistenceMapper.toEntity(d);
        assertThat(e2.getName()).isEqualTo("Ana");
        assertThat(e2.getCreatedAt()).isEqualTo(created);
        assertThat(UserPersistenceMapper.toDomain(null)).isNull();
        assertThat(UserPersistenceMapper.toEntity(null)).isNull();
    }
}
