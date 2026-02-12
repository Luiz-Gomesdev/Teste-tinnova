package br.com.tinnova.veiculo.infrastructure.adapter.in.web.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class VeiculoRequestTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void should_ValidateValidRequest() {
        VeiculoRequest request = new VeiculoRequest(
                "Fusca",
                "VW",
                "Azul",
                1970,
                "Clássico",
                false,
                new BigDecimal("5000.00")
        );

        Set<ConstraintViolation<VeiculoRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
    }

    @Test
    void should_ValidateInvalidRequest_MissingFields() {
        VeiculoRequest request = new VeiculoRequest(
                null,
                null,
                null,
                null,
                "Clássico",
                false,
                null
        );

        Set<ConstraintViolation<VeiculoRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty());
        assertEquals(5, violations.size());
    }

    @Test
    void should_ValidateInvalidRequest_EmptyStrings() {
        VeiculoRequest request = new VeiculoRequest(
                "",
                "",
                "",
                1970,
                "Clássico",
                false,
                new BigDecimal("5000.00")
        );

        Set<ConstraintViolation<VeiculoRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty());
        assertEquals(3, violations.size());
    }
}
