package br.com.hackathon.userservice.application.usecase.impl;

import br.com.hackathon.userservice.application.dto.UserRequestDTO;
import br.com.hackathon.userservice.application.dto.UserResponseDTO;
import br.com.hackathon.userservice.application.mapper.UserMapper;
import br.com.hackathon.userservice.application.port.out.LoadUserPort;
import br.com.hackathon.userservice.application.port.out.SaveUserPort;
import br.com.hackathon.userservice.domain.exception.BusinessException;
import br.com.hackathon.userservice.domain.exception.NotFoundException;
import br.com.hackathon.userservice.domain.model.User;
import br.com.hackathon.userservice.domain.model.UserType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserUseCaseImplTest {

    private LoadUserPort load;
    private SaveUserPort save;
    private UserUseCaseImpl useCase;

    @BeforeEach
    void setup() {
        load = mock(LoadUserPort.class);
        save = mock(SaveUserPort.class);
        useCase = new UserUseCaseImpl(load, save);
    }

    private UserRequestDTO dto(String email, String document) {
        return new UserRequestDTO(
                "PATIENT",
                "John Doe",
                document,
                email,
                "+55 11 99999-0000",
                LocalDate.of(1990,1,1),
                "Cardiology",
                "Notes"
        );
    }

    private User domain(Long id, String email, String document) {
        User u = new User();
        u.setId(id);
        u.setType(UserType.valueOf("PATIENT"));
        u.setName("John Doe");
        u.setDocument(document);
        u.setEmail(email);
        u.setPhone("+55 11 99999-0000");
        u.setBirthDate(LocalDate.of(1990,1,1));
        u.setSpecialty("Cardiology");
        u.setNotes("Notes");
        return u;
    }

    private UserResponseDTO anyResponse() {
        return mock(UserResponseDTO.class);
    }

    @Test
    void list_shouldMapPageOfUsersToResponses() {
        Pageable pageable = PageRequest.of(0, 2, Sort.by("name"));
        List<User> users = List.of(domain(1L, "a@x.com", "111"), domain(2L, "b@x.com", "222"));
        when(load.list(pageable)).thenReturn(new PageImpl<>(users, pageable, users.size()));

        try (MockedStatic<UserMapper> mocked = Mockito.mockStatic(UserMapper.class)) {
            mocked.when(() -> UserMapper.toResponse(any(User.class))).thenReturn(anyResponse());
            Page<UserResponseDTO> out = useCase.list(pageable);
            assertEquals(2, out.getContent().size());
            verify(load).list(pageable);
        }
    }

    @Test
    void get_shouldReturnMappedResponse_whenFound() {
        User u = domain(10L, "j@x.com", "999");
        when(load.findById(10L)).thenReturn(Optional.of(u));

        try (MockedStatic<UserMapper> mocked = Mockito.mockStatic(UserMapper.class)) {
            UserResponseDTO resp = anyResponse();
            mocked.when(() -> UserMapper.toResponse(u)).thenReturn(resp);
            UserResponseDTO out = useCase.get(10L);
            assertSame(resp, out);
            verify(load).findById(10L);
        }
    }

    @Test
    void get_shouldThrowNotFound_whenAbsent() {
        when(load.findById(99L)).thenReturn(Optional.empty());
        NotFoundException ex = assertThrows(NotFoundException.class, () -> useCase.get(99L));
        assertTrue(ex.getMessage().contains("99"));
        verify(load).findById(99L);
    }

    @Test
    void create_shouldSaveAndReturnResponse_whenNoDuplicates() {
        UserRequestDTO dto = dto("ok@x.com", "123");
        when(load.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(load.existsByDocumentIgnoreCase(anyString())).thenReturn(false);

        User mapped = domain(null, "ok@x.com", "123");
        User saved = domain(1L, "ok@x.com", "123");

        try (MockedStatic<UserMapper> mocked = Mockito.mockStatic(UserMapper.class)) {
            mocked.when(() -> UserMapper.toDomain(dto)).thenReturn(mapped);
            mocked.when(() -> UserMapper.toResponse(saved)).thenReturn(anyResponse());
            when(save.save(mapped)).thenReturn(saved);

            UserResponseDTO out = useCase.create(dto);

            assertNotNull(out);
            verify(load, atLeastOnce()).existsByEmailIgnoreCase(anyString());
            verify(load, atLeastOnce()).existsByDocumentIgnoreCase(anyString());
            verify(save).save(mapped);
        }
    }

    @Test
    void create_shouldThrow_whenEmailAlreadyExists() {
        UserRequestDTO dto = dto("dup@x.com", "123");
        when(load.existsByEmailIgnoreCase(anyString())).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class, () -> useCase.create(dto));
        assertTrue(ex.getMessage().toLowerCase().contains("email"));
        verify(load, atLeastOnce()).existsByEmailIgnoreCase(anyString());
        verify(load, never()).existsByDocumentIgnoreCase(anyString());
        verify(save, never()).save(any());
    }

    @Test
    void create_shouldThrow_whenDocumentAlreadyExists() {
        UserRequestDTO dto = dto("ok@x.com", "DUPDOC");
        when(load.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(load.existsByDocumentIgnoreCase(anyString())).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class, () -> useCase.create(dto));
        assertTrue(ex.getMessage().toLowerCase().contains("document"));
        verify(load, atLeastOnce()).existsByEmailIgnoreCase(anyString());
        verify(load, atLeastOnce()).existsByDocumentIgnoreCase(anyString());
        verify(save, never()).save(any());
    }

    @Test
    void update_shouldThrowNotFound_whenUserMissing() {
        UserRequestDTO dto = dto("x@x.com", "111");
        when(load.findById(7L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> useCase.update(7L, dto));
        assertTrue(ex.getMessage().contains("7"));
        verify(load).findById(7L);
    }

    @Test
    void update_shouldThrow_whenEmailChangedAndAlreadyExists() {
        User current = domain(5L, "old@x.com", "111");
        when(load.findById(5L)).thenReturn(Optional.of(current));

        when(load.existsByEmailIgnoreCase(anyString())).thenReturn(true);

        UserRequestDTO dto = dto("new@x.com", "111");

        BusinessException ex = assertThrows(BusinessException.class, () -> useCase.update(5L, dto));
        assertTrue(ex.getMessage().toLowerCase().contains("email"));
        verify(load).findById(5L);
        verify(load, atLeastOnce()).existsByEmailIgnoreCase(anyString());
        verify(save, never()).save(any());
    }

    @Test
    void update_shouldThrow_whenDocumentChangedAndAlreadyExists() {
        User current = domain(6L, "same@x.com", "OLD");
        when(load.findById(6L)).thenReturn(Optional.of(current));

        when(load.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(load.existsByDocumentIgnoreCase(anyString())).thenReturn(true);

        UserRequestDTO dto = dto("same@x.com", "NEW");

        BusinessException ex = assertThrows(BusinessException.class, () -> useCase.update(6L, dto));
        assertTrue(ex.getMessage().toLowerCase().contains("document"));
        verify(load).findById(6L);
        verify(load, atLeastOnce()).existsByDocumentIgnoreCase(anyString());
        verify(save, never()).save(any());
    }

    @Test
    void update_shouldUpdateFieldsAndSave_whenNoConflicts() {
        User current = domain(8L, "old@x.com", "OLD");
        when(load.findById(8L)).thenReturn(Optional.of(current));

        UserRequestDTO dto = mock(UserRequestDTO.class);
        when(dto.type()).thenReturn("PATIENT");
        when(dto.name()).thenReturn("John Doe");
        when(dto.document()).thenReturn("OLD");
        when(dto.email()).thenReturn("old@x.com");
        when(dto.phone()).thenReturn("+55 11 99999-0000");
        when(dto.birthDate()).thenReturn(LocalDate.of(1990, 1, 1));
        when(dto.specialty()).thenReturn("Cardiology");
        when(dto.notes()).thenReturn("Notes");

        User persisted = domain(8L, "old@x.com", "OLD");
        when(save.save(current)).thenReturn(persisted);

        try (MockedStatic<UserMapper> mocked = Mockito.mockStatic(UserMapper.class)) {
            mocked.when(() -> UserMapper.toResponse(persisted)).thenReturn(anyResponse());

            UserResponseDTO out = useCase.update(8L, dto);

            assertNotNull(out);
            assertEquals("John Doe", current.getName());
            assertEquals("old@x.com", current.getEmail());
            assertEquals("OLD", current.getDocument());
            assertEquals("+55 11 99999-0000", current.getPhone());
            assertEquals(LocalDate.of(1990, 1, 1), current.getBirthDate());
            assertEquals("Cardiology", current.getSpecialty());
            assertEquals("Notes", current.getNotes());
            assertEquals(UserType.valueOf("PATIENT"), current.getType());

            verify(load).findById(8L);
            verify(save).save(current);
        }
    }

    @Test
    void delete_shouldThrowNotFound_whenMissing() {
        when(load.findById(50L)).thenReturn(Optional.empty());
        NotFoundException ex = assertThrows(NotFoundException.class, () -> useCase.delete(50L));
        assertTrue(ex.getMessage().contains("50"));
        verify(load).findById(50L);
        verify(save, never()).deleteById(anyLong());
    }

    @Test
    void delete_shouldCallRepository_whenExists() {
        when(load.findById(51L)).thenReturn(Optional.of(domain(51L, "x@x.com", "DOC")));
        useCase.delete(51L);
        verify(load).findById(51L);
        verify(save).deleteById(51L);
    }

    @Test
    void delete_shouldRemoveUser_whenExists() {
        Long id = 123L;
        User user = domain(id, "user@test.com", "DOC123");
        when(load.findById(id)).thenReturn(Optional.of(user));

        useCase.delete(id);

        verify(load).findById(id);
        verify(save).deleteById(id);
    }

}
