package br.com.tinnova.veiculo.infrastructure.adapter.out.persistence.mapper;

import br.com.tinnova.veiculo.application.core.domain.Veiculo;
import br.com.tinnova.veiculo.infrastructure.adapter.out.persistence.entity.VeiculoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VeiculoMapper {

    VeiculoEntity toEntity(Veiculo veiculo);

    Veiculo toDomain(VeiculoEntity veiculoEntity);
}
