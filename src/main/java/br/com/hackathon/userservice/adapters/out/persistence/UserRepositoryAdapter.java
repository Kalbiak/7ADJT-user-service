package br.com.hackathon.userservice.adapters.out.persistence;

import br.com.hackathon.userservice.adapters.out.persistence.mapper.UserPersistenceMapper;
import br.com.hackathon.userservice.adapters.out.persistence.repository.UserJpaRepository;
import br.com.hackathon.userservice.application.port.out.LoadUserPort;
import br.com.hackathon.userservice.application.port.out.SaveUserPort;
import br.com.hackathon.userservice.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
class UserRepositoryAdapter implements LoadUserPort, SaveUserPort {

    private final UserJpaRepository repo;

    public boolean existsByEmailIgnoreCase(String email) {
        return repo.existsByEmailIgnoreCase(email);
    }

    public boolean existsByDocumentIgnoreCase(String doc) {
        return repo.existsByDocumentIgnoreCase(doc);
    }

    public Optional<User> findById(Long id) {
        return repo.findById(id).map(UserPersistenceMapper::toDomain);
    }

    public Page<User> list(Pageable p) {
        return repo.findAll(p).map(UserPersistenceMapper::toDomain);
    }

    public User save(User u) {
        var saved = repo.save(UserPersistenceMapper.toEntity(u));
        return UserPersistenceMapper.toDomain(saved);
    }

    public void deleteById(Long id) {
        repo.deleteById(id);
    }
}
