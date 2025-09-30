package br.com.hackathon.userservice.application.port.in;

import br.com.hackathon.userservice.application.dto.UserRequestDTO;
import br.com.hackathon.userservice.application.dto.UserResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserUseCase {
    Page<UserResponseDTO> list(Pageable pageable);

    UserResponseDTO get(Long id);

    UserResponseDTO create(UserRequestDTO dto);

    UserResponseDTO update(Long id, UserRequestDTO dto);

    void delete(Long id);
}

