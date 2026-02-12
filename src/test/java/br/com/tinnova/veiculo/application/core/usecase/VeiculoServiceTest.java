package br.com.tinnova.veiculo.application.core.usecase;

import br.com.tinnova.veiculo.application.core.domain.Veiculo;
import br.com.tinnova.veiculo.application.ports.out.VeiculoRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VeiculoServiceTest {

    @Mock
    private VeiculoRepositoryPort veiculoRepositoryPort;

    @InjectMocks
    private VeiculoService veiculoService;

    @Test
    void when_criarVeiculoComSucesso_should_RetornarVeiculo() {
        Veiculo veiculo = Veiculo.builder().nome("Fusca").build();
        when(veiculoRepositoryPort.existsByNome("Fusca")).thenReturn(false);
        when(veiculoRepositoryPort.save(any(Veiculo.class))).thenReturn(veiculo);

        Veiculo criado = veiculoService.criar(veiculo);

        assertNotNull(criado);
        assertEquals("Fusca", criado.getNome());
        verify(veiculoRepositoryPort).save(veiculo);
    }

    @Test
    void when_criarVeiculoComNomeDuplicado_should_LancarExcecao() {
        Veiculo veiculo = Veiculo.builder().nome("Fusca").build();
        when(veiculoRepositoryPort.existsByNome("Fusca")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> veiculoService.criar(veiculo));
        verify(veiculoRepositoryPort, never()).save(any());
    }

    @Test
    void when_listarPaginado_should_RetornarPaginaDeVeiculos() {
        Pageable pageable = Pageable.unpaged();
        Veiculo veiculo = Veiculo.builder().nome("Fusca").build();
        Page<Veiculo> page = new PageImpl<>(Collections.singletonList(veiculo));
        
        when(veiculoRepositoryPort.findAll(any(), any(), any(), any(), any(), any())).thenReturn(page);

        Page<Veiculo> resultado = veiculoService.listarPaginado(null, null, null, null, null, pageable);

        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());
        verify(veiculoRepositoryPort).findAll(null, null, null, null, null, pageable);
    }

    @Test
    void when_buscarPorIdExistente_should_RetornarVeiculo() {
        Veiculo veiculo = Veiculo.builder().id(1L).nome("Fusca").build();
        when(veiculoRepositoryPort.findById(1L)).thenReturn(Optional.of(veiculo));

        Optional<Veiculo> encontrado = veiculoService.buscarPorId(1L);

        assertTrue(encontrado.isPresent());
        assertEquals(1L, encontrado.get().getId());
    }

    @Test
    void when_buscarPorIdInexistente_should_RetornarVazio() {
        when(veiculoRepositoryPort.findById(1L)).thenReturn(Optional.empty());

        Optional<Veiculo> encontrado = veiculoService.buscarPorId(1L);

        assertTrue(encontrado.isEmpty());
    }

    @Test
    void when_atualizarVeiculoExistente_should_RetornarVeiculoAtualizado() {
        Long id = 1L;
        Veiculo veiculoExistente = Veiculo.builder().id(id).nome("Fusca").build();
        Veiculo veiculoAtualizado = Veiculo.builder().id(id).nome("Fusca Novo").build();

        when(veiculoRepositoryPort.findById(id)).thenReturn(Optional.of(veiculoExistente));
        when(veiculoRepositoryPort.save(any(Veiculo.class))).thenReturn(veiculoAtualizado);

        Veiculo resultado = veiculoService.atualizar(id, veiculoAtualizado);

        assertNotNull(resultado);
        assertEquals("Fusca Novo", resultado.getNome());
        verify(veiculoRepositoryPort).save(veiculoAtualizado);
    }

    @Test
    void when_atualizarVeiculoNaoExistente_should_LancarExcecao() {
        Veiculo veiculo = Veiculo.builder().id(1L).nome("Fusca").build();
        when(veiculoRepositoryPort.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> veiculoService.atualizar(1L, veiculo));
    }

    @Test
    void when_atualizarParcialVeiculoExistente_should_RetornarVeiculoAtualizado() {
        Long id = 1L;
        Veiculo veiculoExistente = Veiculo.builder().id(id).nome("Fusca").marca("VW").build();
        Map<String, Object> campos = new HashMap<>();
        campos.put("nome", "Fusca Novo");
        
        when(veiculoRepositoryPort.findById(id)).thenReturn(Optional.of(veiculoExistente));
        when(veiculoRepositoryPort.save(any(Veiculo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Veiculo resultado = veiculoService.atualizarParcial(id, campos);

        assertNotNull(resultado);
        assertEquals("Fusca Novo", resultado.getNome());
        assertEquals("VW", resultado.getMarca());
        verify(veiculoRepositoryPort).save(veiculoExistente);
    }

    @Test
    void when_atualizarParcialTodosOsCampos_should_AtualizarCorretamente() {
        Long id = 1L;
        Veiculo veiculoExistente = Veiculo.builder()
                .id(id)
                .nome("Antigo")
                .marca("Antiga")
                .cor("Branco")
                .ano(2000)
                .descricao("Descricao Antiga")
                .vendido(false)
                .precoEmDolar(BigDecimal.TEN)
                .build();

        Map<String, Object> campos = new HashMap<>();
        campos.put("nome", "Novo");
        campos.put("marca", "Nova");
        campos.put("cor", "Preto");
        campos.put("ano", 2024);
        campos.put("descricao", "Descricao Nova");
        campos.put("vendido", true);
        campos.put("precoEmDolar", 20000);

        when(veiculoRepositoryPort.findById(id)).thenReturn(Optional.of(veiculoExistente));
        when(veiculoRepositoryPort.save(any(Veiculo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Veiculo resultado = veiculoService.atualizarParcial(id, campos);

        assertEquals("Novo", resultado.getNome());
        assertEquals("Nova", resultado.getMarca());
        assertEquals("Preto", resultado.getCor());
        assertEquals(2024, resultado.getAno());
        assertEquals("Descricao Nova", resultado.getDescricao());
        assertTrue(resultado.isVendido());
        assertEquals(new BigDecimal("20000"), resultado.getPrecoEmDolar());
    }

    @Test
    void when_atualizarParcialCampoDesconhecido_should_Ignorar() {
        Long id = 1L;
        Veiculo veiculoExistente = Veiculo.builder().id(id).nome("Fusca").build();
        Map<String, Object> campos = new HashMap<>();
        campos.put("campoInexistente", "Valor");

        when(veiculoRepositoryPort.findById(id)).thenReturn(Optional.of(veiculoExistente));
        when(veiculoRepositoryPort.save(any(Veiculo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Veiculo resultado = veiculoService.atualizarParcial(id, campos);

        assertEquals("Fusca", resultado.getNome());
    }

    @Test
    void when_atualizarParcialVeiculoInexistente_should_LancarExcecao() {
        Long id = 1L;
        Map<String, Object> campos = new HashMap<>();
        campos.put("nome", "Fusca Novo");

        when(veiculoRepositoryPort.findById(id)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> veiculoService.atualizarParcial(id, campos));
    }

    @Test
    void when_deletarVeiculo_should_ChamarRepositorio() {
        Long id = 1L;
        doNothing().when(veiculoRepositoryPort).delete(id);

        veiculoService.deletar(id);

        verify(veiculoRepositoryPort).delete(id);
    }

    @Test
    void when_relatorioPorMarca_should_RetornarMapa() {
        Map<String, Long> relatorio = new HashMap<>();
        relatorio.put("VW", 10L);
        when(veiculoRepositoryPort.countByMarca()).thenReturn(relatorio);

        Map<String, Long> resultado = veiculoService.relatorioPorMarca();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(10L, resultado.get("VW"));
    }
}
