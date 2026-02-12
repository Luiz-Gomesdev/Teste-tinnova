package br.com.tinnova.veiculo.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record VeiculoRequest(
        @NotBlank(message = "Nome é obrigatório")
        String nome,
        @NotBlank(message = "Marca é obrigatória")
        String marca,
        @NotBlank(message = "Cor é obrigatória")
        String cor,
        @NotNull(message = "Ano é obrigatório")
        Integer ano,
        String descricao,
        boolean vendido,
        @NotNull(message = "Preço em dólar é obrigatório")
        BigDecimal precoEmDolar
) {
}
