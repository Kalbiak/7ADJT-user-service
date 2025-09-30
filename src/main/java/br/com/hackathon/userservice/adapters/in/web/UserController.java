package br.com.hackathon.userservice.adapters.in.web;

import br.com.hackathon.userservice.adapters.in.web.response.ApiResponse;
import br.com.hackathon.userservice.application.dto.UserRequestDTO;
import br.com.hackathon.userservice.application.dto.UserResponseDTO;
import br.com.hackathon.userservice.application.dto.AppointmentRequestDTO;
import br.com.hackathon.userservice.application.port.in.UserUseCase;
import br.com.hackathon.userservice.application.port.in.AppointmentUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Usuários", description = "Operações de gerenciamento de usuários e agendamento")
public class UserController {

    private final UserUseCase userUseCase;
    private final AppointmentUseCase appointmentUseCase;

    public UserController(UserUseCase userUseCase, AppointmentUseCase appointmentUseCase) {
        this.userUseCase = userUseCase;
        this.appointmentUseCase = appointmentUseCase;
    }

    @Operation(summary = "Listar usuários", description = "Retorna uma lista paginada de usuários.")
    @GetMapping
    public Page<UserResponseDTO> list(Pageable pageable) {
        return userUseCase.list(pageable);
    }

    @Operation(summary = "Buscar usuário por ID", description = "Retorna um usuário pelo seu identificador único.")
    @GetMapping("/{id}")
    public UserResponseDTO get(@Parameter(description = "ID do usuário", example = "1") @PathVariable Long id) {
        return userUseCase.get(id);
    }

    @Operation(summary = "Criar usuário", description = "Cria um novo usuário no sistema.")
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponseDTO>> create(@Valid @RequestBody UserRequestDTO dto) {
        var created = userUseCase.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Usuário criado com sucesso", created));
    }

    @Operation(summary = "Atualizar usuário", description = "Atualiza os dados de um usuário existente.")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDTO>> update(
            @Parameter(description = "ID do usuário", example = "1") @PathVariable Long id,
            @Valid @RequestBody UserRequestDTO dto) {
        var updated = userUseCase.update(id, dto);
        return ResponseEntity.ok(new ApiResponse<>("Usuário atualizado com sucesso", updated));
    }

    @Operation(summary = "Excluir usuário", description = "Remove um usuário do sistema pelo ID.")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(description = "ID do usuário", example = "1") @PathVariable Long id) {
        userUseCase.delete(id);
    }

    @Operation(
            summary = "Solicitar agendamento por CPF",
            description = "Valida a existência do usuário e publica evento de agendamento (new-appointment).",
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = "202",
                            description = "Solicitação aceita e enviada para triagem",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ApiResponse.class))
                    ),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = "404",
                            description = "Usuário não encontrado"
                    )
            }
    )
    @PostMapping("/appointments")
    public ResponseEntity<ApiResponse<Void>> requestAppointment(@Valid @RequestBody AppointmentRequestDTO req) {
        appointmentUseCase.requestByCpf(req.cpf());
        return ResponseEntity.accepted()
                .body(new ApiResponse<>("Agendamento solicitado. Você receberá a triagem em instantes.", null));
    }

}
