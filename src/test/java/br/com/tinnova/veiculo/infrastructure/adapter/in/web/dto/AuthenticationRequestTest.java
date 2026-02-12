package br.com.tinnova.veiculo.infrastructure.adapter.in.web.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationRequestTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void should_ValidateValidRequest() {
        AuthenticationRequest request = new AuthenticationRequest("user", "password");
        Set<ConstraintViolation<AuthenticationRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
    }

    @Test
    void should_ValidateInvalidRequest_MissingFields() {
        AuthenticationRequest request = new AuthenticationRequest(null, null);
        Set<ConstraintViolation<AuthenticationRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty());
        assertEquals(2, violations.size());
    }

    @Test
    void should_ValidateInvalidRequest_EmptyStrings() {
        AuthenticationRequest request = new AuthenticationRequest("", "");
        Set<ConstraintViolation<AuthenticationRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty());
        assertEquals(2, violations.size());
    }
}
