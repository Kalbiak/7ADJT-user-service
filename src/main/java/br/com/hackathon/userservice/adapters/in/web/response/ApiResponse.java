package br.com.hackathon.userservice.adapters.in.web.response;

public record ApiResponse<T>(
        String message,
        T data
) {
}
