package br.com.hackathon.userservice.application.port.out;

import br.com.hackathon.userservice.domain.model.User;

public interface SaveUserPort {
    User save(User user);

    void deleteById(Long id);
}
