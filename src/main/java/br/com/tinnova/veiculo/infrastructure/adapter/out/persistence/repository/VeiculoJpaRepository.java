package br.com.tinnova.veiculo.infrastructure.adapter.out.persistence.repository;

import br.com.tinnova.veiculo.infrastructure.adapter.out.persistence.entity.VeiculoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface VeiculoJpaRepository extends JpaRepository<VeiculoEntity, Long>, JpaSpecificationExecutor<VeiculoEntity> {

    boolean existsByNome(String nome);
}
