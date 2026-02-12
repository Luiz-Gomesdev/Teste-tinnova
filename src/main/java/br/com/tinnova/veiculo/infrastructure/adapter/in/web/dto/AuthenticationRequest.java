package br.com.tinnova.veiculo.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthenticationRequest(
        @NotBlank(message = "Username é obrigatório")
        String username,
        @NotBlank(message = "Password é obrigatório")
        String password
) {
}
