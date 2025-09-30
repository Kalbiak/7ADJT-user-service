package br.com.hackathon.userservice.adapters.out.persistence;

import br.com.hackathon.userservice.adapters.out.persistence.entity.UserEntity;
import br.com.hackathon.userservice.adapters.out.persistence.repository.UserJpaRepository;
import br.com.hackathon.userservice.domain.model.User;
import br.com.hackathon.userservice.domain.model.UserType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class UserRepositoryAdapterTest {

    private UserJpaRepository jpa;
    private UserRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        jpa = mock(UserJpaRepository.class);
        adapter = new UserRepositoryAdapter(jpa);
    }

    @Test
    void existsByEmail_and_document() {
        when(jpa.existsByEmailIgnoreCase("a@a.com")).thenReturn(true);
        when(jpa.existsByDocumentIgnoreCase("123")).thenReturn(false);

        assertThat(adapter.existsByEmailIgnoreCase("a@a.com")).isTrue();
        assertThat(adapter.existsByDocumentIgnoreCase("123")).isFalse();
    }

    @Test
    void findById_shouldMapToDomain() {
        var e = UserEntity.builder().id(1L).type(UserType.DOCTOR).name("Bob").document("d").build();
        when(jpa.findById(1L)).thenReturn(Optional.of(e));

        var opt = adapter.findById(1L);
        assertThat(opt).isPresent();
        assertThat(opt.get().getName()).isEqualTo("Bob");
    }

    @Test
    void list_shouldMapPage() {
        var e = UserEntity.builder().id(2L).type(UserType.PATIENT).name("Ana").document("x").build();
        var page = new PageImpl<>(List.of(e), PageRequest.of(0, 10), 1);
        when(jpa.findAll(any(Pageable.class))).thenReturn(page);

        var res = adapter.list(PageRequest.of(0, 10));
        assertThat(res.getTotalElements()).isEqualTo(1);
        assertThat(res.getContent().get(0).getName()).isEqualTo("Ana");
    }

    @Test
    void save_shouldMapBothWays() {
        var domain = User.builder().id(null).type(UserType.PATIENT).name("Z").document("d").build();
        var savedE = UserEntity.builder().id(9L).type(UserType.PATIENT).name("Z").document("d").build();

        when(jpa.save(any())).thenReturn(savedE);

        var out = adapter.save(domain);
        ArgumentCaptor<UserEntity> cap = ArgumentCaptor.forClass(UserEntity.class);
        verify(jpa).save(cap.capture());
        assertThat(cap.getValue().getName()).isEqualTo("Z");
        assertThat(out.getId()).isEqualTo(9L);
    }

    @Test
    void deleteById_shouldDelegate() {
        adapter.deleteById(7L);
        verify(jpa).deleteById(7L);
    }
}
