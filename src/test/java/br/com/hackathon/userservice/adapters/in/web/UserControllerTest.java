package br.com.hackathon.userservice.adapters.in.web;

import br.com.hackathon.userservice.application.dto.UserRequestDTO;
import br.com.hackathon.userservice.application.dto.UserResponseDTO;
import br.com.hackathon.userservice.application.port.in.AppointmentUseCase;
import br.com.hackathon.userservice.application.port.in.UserUseCase;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    UserUseCase userUseCase;

    @MockBean
    AppointmentUseCase appointmentUseCase;

    private static UserResponseDTO dto(Long id) {
        return new UserResponseDTO(
                id,"PACIENTE","Ana","123","a@a.com","111",
                "2000-10-20","CLINICO","n",
                "2024-01-01T00:00:00Z","2024-01-02T00:00:00Z"
        );
    }

    @Test
    void list_shouldReturnPage() throws Exception {
        var page = new PageImpl<>(List.of(dto(1L)), PageRequest.of(0,10), 1);
        Mockito.when(userUseCase.list(any(Pageable.class))).thenReturn(page);

        mvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id", is(1)));
    }

    @Test
    void get_shouldReturnDto() throws Exception {
        Mockito.when(userUseCase.get(5L)).thenReturn(dto(5L));

        mvc.perform(get("/api/v1/users/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(5)));
    }

    @Test
    void create_shouldReturn201_andApiResponse() throws Exception {
        Mockito.when(userUseCase.create(any(UserRequestDTO.class))).thenReturn(dto(10L));

        String body = "{\"name\":\"Ana\",\"email\":\"a@a.com\",\"type\":\"PACIENTE\",\"document\":\"123\",\"phone\":\"111\",\"specialty\":\"CLINICO\",\"notes\":\"n\"}";

        mvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message", not(emptyString())))
                .andExpect(jsonPath("$.data.id", is(10)));
    }

    @Test
    void update_shouldReturn200_andApiResponse() throws Exception {
        Mockito.when(userUseCase.update(eq(2L), any(UserRequestDTO.class))).thenReturn(dto(2L));

        String body = "{\"name\":\"Ana\",\"email\":\"a@a.com\",\"type\":\"PACIENTE\",\"document\":\"123\"}";

        mvc.perform(put("/api/v1/users/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id", is(2)));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        mvc.perform(delete("/api/v1/users/3"))
                .andExpect(status().isNoContent());

        Mockito.verify(userUseCase).delete(3L);
    }

    @Test
    void requestAppointment_shouldReturn202_andCallUseCase() throws Exception {
        String body = "{\"cpf\":\"12345678900\"}";

        mvc.perform(post("/api/v1/users/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message", containsString("Agendamento solicitado")));

        Mockito.verify(appointmentUseCase).requestByCpf("12345678900");
    }
}
