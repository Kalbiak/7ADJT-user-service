package br.com.hackathon.userservice.adapters.in.web.handler;

import org.junit.Test;
import org.springframework.http.HttpStatus;
import static org.assertj.core.api.Assertions.assertThat;

class ApiErrorTest {

    @Test
    void of_shouldBuildWithNowAndStatusFields() {
        var err = ApiError.of(HttpStatus.BAD_REQUEST, "msg", "/x");
        assertThat(err.timestamp()).isNotNull();
        assertThat(err.status()).isEqualTo(400);
        assertThat(err.error()).isEqualTo("Bad Request");
        assertThat(err.message()).isEqualTo("msg");
        assertThat(err.path()).isEqualTo("/x");
    }
}
