package br.com.hackathon.userservice.application.usecase.impl;

import br.com.hackathon.userservice.application.dto.UserRequestDTO;
import br.com.hackathon.userservice.application.dto.UserResponseDTO;
import br.com.hackathon.userservice.application.mapper.UserMapper;
import br.com.hackathon.userservice.application.port.in.UserUseCase;
import br.com.hackathon.userservice.application.port.out.LoadUserPort;
import br.com.hackathon.userservice.application.port.out.SaveUserPort;
import br.com.hackathon.userservice.domain.exception.BusinessException;
import br.com.hackathon.userservice.domain.exception.NotFoundException;
import br.com.hackathon.userservice.domain.model.User;
import br.com.hackathon.userservice.domain.model.UserType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@Slf4j
@Transactional
public class UserUseCaseImpl implements UserUseCase {

    private final LoadUserPort load;
    private final SaveUserPort save;

    public UserUseCaseImpl(LoadUserPort load, SaveUserPort save) {
        this.load = load;
        this.save = save;
    }

    @Transactional(readOnly = true)
    public Page<UserResponseDTO> list(Pageable p) {
        return load.list(p).map(UserMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public UserResponseDTO get(Long id) {
        var user = load.findById(id).orElseThrow(() -> new NotFoundException("User not found: " + id));
        return UserMapper.toResponse(user);
    }

    public UserResponseDTO create(UserRequestDTO dto) {
        if (load.existsByEmailIgnoreCase(dto.email())) throw new BusinessException("Email already in use");
        if (load.existsByDocumentIgnoreCase(dto.document())) throw new BusinessException("Document already in use");

        var entity = UserMapper.toDomain(dto);
        var saved = save.save(entity);
        return UserMapper.toResponse(saved);
    }

    public UserResponseDTO update(Long id, UserRequestDTO dto) {
        var current = load.findById(id).orElseThrow(() -> new NotFoundException("User not found: " + id));

        if (!Objects.equals(dto.email(), current.getEmail()) &&
                load.existsByEmailIgnoreCase(dto.email())) throw new BusinessException("Email already in use");

        if (!Objects.equals(dto.document(), current.getDocument()) &&
                load.existsByDocumentIgnoreCase(dto.document())) throw new BusinessException("Document already in use");

        current.setType(UserType.valueOf(dto.type()));
        current.setName(dto.name());
        current.setDocument(dto.document());
        current.setEmail(dto.email());
        current.setPhone(dto.phone());
        current.setBirthDate(dto.birthDate());
        current.setSpecialty(dto.specialty());
        current.setNotes(dto.notes());

        var updated = save.save(current);
        return UserMapper.toResponse(updated);
    }

    public void delete(Long id) {
        if (load.findById(id).isEmpty()) throw new NotFoundException("User not found: " + id);
        save.deleteById(id);
    }

}

