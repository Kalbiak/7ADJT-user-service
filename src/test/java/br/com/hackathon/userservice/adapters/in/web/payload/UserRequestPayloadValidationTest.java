package br.com.hackathon.userservice.adapters.in.web.payload;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserRequestPayloadValidationTest {

    private static Validator validator;

    @BeforeAll
    static void init() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void shouldDetectInvalidEmailAndBirthDatePattern() {
        var p = new UserRequestPayload(
                "Nome", "invalid", "T", "doc", null, "20-10-2000", null, null
        );
        var v = validator.validate(p);
        assertThat(v.stream().anyMatch(c -> c.getPropertyPath().toString().equals("email"))).isTrue();
        assertThat(v.stream().anyMatch(c -> c.getPropertyPath().toString().equals("birthDate"))).isTrue();
    }

    @Test
    void shouldPassWithMinimalValidFields() {
        var p = new UserRequestPayload(
                "Nome", "a@a.com", "T", "doc", null, null, null, null
        );
        assertThat(validator.validate(p)).isEmpty();
    }
}
