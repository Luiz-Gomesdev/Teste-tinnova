package br.com.tinnova.veiculo.application.core.usecase;

import br.com.tinnova.veiculo.application.core.domain.Veiculo;
import br.com.tinnova.veiculo.application.ports.in.VeiculoUseCase;
import br.com.tinnova.veiculo.application.ports.out.VeiculoRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class VeiculoService implements VeiculoUseCase {

    private final VeiculoRepositoryPort veiculoRepositoryPort;

    @Override
    public Veiculo criar(Veiculo veiculo) {
        log.info("[V01] Tentando criar novo veículo: {}", veiculo.getNome());
        if (veiculoRepositoryPort.existsByNome(veiculo.getNome())) {
            log.warn("[V05] Tentativa de criar veículo com nome duplicado: {}", veiculo.getNome());
            throw new IllegalArgumentException("Veículo com este nome já existe.");
        }
        Veiculo salvo = veiculoRepositoryPort.save(veiculo);
        log.info("[V01] Veículo criado com sucesso. ID: {}", salvo.getId());
        return salvo;
    }

    @Override
    public Page<Veiculo> listarPaginado(String marca, Integer ano, String cor, BigDecimal minPreco, BigDecimal maxPreco, Pageable pageable) {
        log.info("[V02] Listando veículos paginados com filtros");
        return veiculoRepositoryPort.findAll(marca, ano, cor, minPreco, maxPreco, pageable);
    }

    @Override
    public Optional<Veiculo> buscarPorId(Long id) {
        log.info("[V02] Buscando veículo por ID: {}", id);
        return veiculoRepositoryPort.findById(id);
    }

    @Override
    public Veiculo atualizar(Long id, Veiculo veiculo) {
        log.info("[V03] Atualizando veículo ID: {}", id);
        Veiculo veiculoExistente = veiculoRepositoryPort.findById(id)
                .orElseThrow(() -> {
                    log.warn("[V05] Veículo não encontrado para atualização. ID: {}", id);
                    return new IllegalArgumentException("Veículo não encontrado.");
                });
        
        veiculo.setId(veiculoExistente.getId());
        Veiculo atualizado = veiculoRepositoryPort.save(veiculo);
        log.info("[V03] Veículo atualizado com sucesso. ID: {}", id);
        return atualizado;
    }

    @Override
    public Veiculo atualizarParcial(Long id, Map<String, Object> campos) {
        log.info("[V03] Atualização parcial do veículo ID: {}", id);
        Veiculo veiculoExistente = veiculoRepositoryPort.findById(id)
                .orElseThrow(() -> {
                    log.warn("[V05] Veículo não encontrado para atualização parcial. ID: {}", id);
                    return new IllegalArgumentException("Veículo não encontrado.");
                });

        campos.forEach((chave, valor) -> {
            switch (chave) {
                case "nome":
                    veiculoExistente.setNome((String) valor);
                    break;
                case "marca":
                    veiculoExistente.setMarca((String) valor);
                    break;
                case "cor":
                    veiculoExistente.setCor((String) valor);
                    break;
                case "ano":
                    veiculoExistente.setAno((Integer) valor);
                    break;
                case "descricao":
                    veiculoExistente.setDescricao((String) valor);
                    break;
                case "vendido":
                    veiculoExistente.setVendido((Boolean) valor);
                    break;
                case "precoEmDolar":
                     if (valor instanceof Number) {
                         veiculoExistente.setPrecoEmDolar(new BigDecimal(valor.toString()));
                     }
                     break;
            }
        });

        Veiculo atualizado = veiculoRepositoryPort.save(veiculoExistente);
        log.info("[V03] Veículo atualizado parcialmente com sucesso. ID: {}", id);
        return atualizado;
    }

    @Override
    public void deletar(Long id) {
        log.info("[V04] Deletando veículo ID: {}", id);
        veiculoRepositoryPort.delete(id);
        log.info("[V04] Veículo deletado com sucesso. ID: {}", id);
    }

    @Override
    public Map<String, Long> relatorioPorMarca() {
        log.info("[V06] Gerando relatório por marca");
        return veiculoRepositoryPort.countByMarca();
    }
}
