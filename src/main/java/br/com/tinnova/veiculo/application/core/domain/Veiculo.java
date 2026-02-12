package br.com.tinnova.veiculo.application.core.domain;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class Veiculo {

    private Long id;
    private String nome;
    private String marca;
    private String cor;
    private Integer ano;
    private String descricao;
    private boolean vendido;
    private BigDecimal precoEmDolar;
    private LocalDateTime created;
    private LocalDateTime updated;
    
    @Builder.Default
    private boolean ativo = true;
}
