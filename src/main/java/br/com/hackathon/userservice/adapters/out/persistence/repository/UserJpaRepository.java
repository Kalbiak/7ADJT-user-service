package br.com.hackathon.userservice.adapters.out.persistence.repository;

import br.com.hackathon.userservice.adapters.out.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserJpaRepository extends JpaRepository<UserEntity, Long> {
    boolean existsByEmailIgnoreCase(String email);

    boolean existsByDocumentIgnoreCase(String document);
}
