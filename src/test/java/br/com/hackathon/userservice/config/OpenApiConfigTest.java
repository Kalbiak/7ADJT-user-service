package br.com.hackathon.userservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiConfigTest {

    @Test
    void shouldCreateOpenApiBean() {
        var cfg = new OpenApiConfig();
        OpenAPI api = cfg.userServiceOpenAPI();
        assertThat(api).isNotNull();
        assertThat(api.getInfo()).isNotNull();
        assertThat(api.getInfo().getTitle()).contains("User Service");
    }
}
