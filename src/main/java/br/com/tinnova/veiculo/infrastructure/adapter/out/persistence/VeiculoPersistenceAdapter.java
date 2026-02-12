package br.com.tinnova.veiculo.infrastructure.adapter.out.persistence;

import br.com.tinnova.veiculo.application.core.domain.Veiculo;
import br.com.tinnova.veiculo.application.ports.out.VeiculoRepositoryPort;
import br.com.tinnova.veiculo.infrastructure.adapter.out.persistence.entity.VeiculoEntity;
import br.com.tinnova.veiculo.infrastructure.adapter.out.persistence.mapper.VeiculoMapper;
import br.com.tinnova.veiculo.infrastructure.adapter.out.persistence.repository.VeiculoJpaRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class VeiculoPersistenceAdapter implements VeiculoRepositoryPort {

    private final VeiculoJpaRepository veiculoJpaRepository;
    private final VeiculoMapper veiculoMapper;

    @Override
    public Veiculo save(Veiculo veiculo) {
        VeiculoEntity veiculoEntity = veiculoMapper.toEntity(veiculo);
        VeiculoEntity savedEntity = veiculoJpaRepository.save(veiculoEntity);
        return veiculoMapper.toDomain(savedEntity);
    }

    @Override
    public Page<Veiculo> findAll(String marca, Integer ano, String cor, BigDecimal minPreco, BigDecimal maxPreco, Pageable pageable) {
        Specification<VeiculoEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (marca != null) {
                predicates.add(criteriaBuilder.equal(root.get("marca"), marca));
            }
            if (ano != null) {
                predicates.add(criteriaBuilder.equal(root.get("ano"), ano));
            }
            if (cor != null) {
                predicates.add(criteriaBuilder.equal(root.get("cor"), cor));
            }
            if (minPreco != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("precoEmDolar"), minPreco));
            }
            if (maxPreco != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("precoEmDolar"), maxPreco));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return veiculoJpaRepository.findAll(spec, pageable).map(veiculoMapper::toDomain);
    }

    @Override
    public Optional<Veiculo> findById(Long id) {
        return veiculoJpaRepository.findById(id)
                .map(veiculoMapper::toDomain);
    }

    @Override
    public void delete(Long id) {
        veiculoJpaRepository.deleteById(id);
    }

    @Override
    public Map<String, Long> countByMarca() {
        return veiculoJpaRepository.findAll().stream()
                .collect(Collectors.groupingBy(VeiculoEntity::getMarca, Collectors.counting()));
    }

    @Override
    public boolean existsByNome(String nome) {
        return veiculoJpaRepository.existsByNome(nome);
    }
}
