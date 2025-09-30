package br.com.hackathon.userservice.application.port.out;

import br.com.hackathon.userservice.domain.model.User;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LoadUserPort {
    boolean existsByEmailIgnoreCase(String email);

    boolean existsByDocumentIgnoreCase(String document);

    Optional<User> findById(Long id);

    Page<User> list(Pageable pageable);
}

