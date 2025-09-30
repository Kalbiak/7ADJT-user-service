package br.com.hackathon.userservice.adapters.in.web.response;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class ApiResponseTest {

    @Test
    void shouldHoldMessageAndData() {
        var r = new ApiResponse<>("ok", 123);
        assertThat(r.message()).isEqualTo("ok");
        assertThat(r.data()).isEqualTo(123);
    }
}
