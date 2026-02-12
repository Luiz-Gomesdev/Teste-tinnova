package br.com.tinnova.veiculo.application.ports.out;

import br.com.tinnova.veiculo.application.core.domain.Veiculo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

public interface VeiculoRepositoryPort {

    Veiculo save(Veiculo veiculo);

    Page<Veiculo> findAll(String marca, Integer ano, String cor, BigDecimal minPreco, BigDecimal maxPreco, Pageable pageable);

    Optional<Veiculo> findById(Long id);

    void delete(Long id);

    Map<String, Long> countByMarca();

    boolean existsByNome(String nome);
}
