package br.com.tinnova.veiculo.application.ports.in;

import br.com.tinnova.veiculo.application.core.domain.Veiculo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

public interface VeiculoUseCase {

    Veiculo criar(Veiculo veiculo);

    Page<Veiculo> listarPaginado(String marca, Integer ano, String cor, BigDecimal minPreco, BigDecimal maxPreco, Pageable pageable);

    Optional<Veiculo> buscarPorId(Long id);

    Veiculo atualizar(Long id, Veiculo veiculo);

    Veiculo atualizarParcial(Long id, Map<String, Object> campos);

    void deletar(Long id);

    Map<String, Long> relatorioPorMarca();
}
