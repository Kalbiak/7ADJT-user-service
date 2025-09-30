package br.com.hackathon.userservice.adapters.in.web.payload;

public record UserResponsePayload(
        Long id, String type, String name, String document, String email,
        String phone, String birthDate, String specialty, String notes,
        String created, String updated
) {
}
