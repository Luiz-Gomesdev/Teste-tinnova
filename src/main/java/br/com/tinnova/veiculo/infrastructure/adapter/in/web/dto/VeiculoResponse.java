package br.com.tinnova.veiculo.infrastructure.adapter.in.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VeiculoResponse(
        Long id,
        String nome,
        String marca,
        String cor,
        Integer ano,
        String descricao,
        boolean vendido,
        BigDecimal precoEmDolar,
        BigDecimal precoEmReais,
        BigDecimal cotacaoDolar,
        LocalDateTime created,
        LocalDateTime updated
) {
}
