package br.com.tinnova.veiculo.application.core.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class VeiculoTest {

    @Test
    void should_BuildVeiculoCorrectly() {
        LocalDateTime now = LocalDateTime.now();
        Veiculo veiculo = Veiculo.builder()
                .id(1L)
                .nome("Fusca")
                .marca("VW")
                .cor("Azul")
                .ano(1970)
                .descricao("Clássico")
                .vendido(false)
                .precoEmDolar(new BigDecimal("5000.00"))
                .created(now)
                .updated(now)
                .build();

        assertNotNull(veiculo);
        assertEquals(1L, veiculo.getId());
        assertEquals("Fusca", veiculo.getNome());
        assertEquals("VW", veiculo.getMarca());
        assertEquals("Azul", veiculo.getCor());
        assertEquals(1970, veiculo.getAno());
        assertEquals("Clássico", veiculo.getDescricao());
        assertFalse(veiculo.isVendido());
        assertEquals(new BigDecimal("5000.00"), veiculo.getPrecoEmDolar());
        assertEquals(now, veiculo.getCreated());
        assertEquals(now, veiculo.getUpdated());
        assertTrue(veiculo.isAtivo());
    }

    @Test
    void should_TestEqualsAndHashCode() {
        Veiculo veiculo1 = Veiculo.builder().id(1L).nome("Fusca").build();
        Veiculo veiculo2 = Veiculo.builder().id(1L).nome("Fusca").build();
        Veiculo veiculo3 = Veiculo.builder().id(2L).nome("Brasilia").build();

        assertEquals(veiculo1, veiculo2);
        assertEquals(veiculo1.hashCode(), veiculo2.hashCode());
        assertNotEquals(veiculo1, veiculo3);
        assertNotEquals(veiculo1.hashCode(), veiculo3.hashCode());
    }

    @Test
    void should_TestToString() {
        Veiculo veiculo = Veiculo.builder().id(1L).nome("Fusca").build();
        String toString = veiculo.toString();
        
        assertTrue(toString.contains("id=1"));
        assertTrue(toString.contains("nome=Fusca"));
    }

    @Test
    void should_SetAndGetValues() {
        Veiculo veiculo = Veiculo.builder().build();
        veiculo.setId(1L);
        veiculo.setNome("Fusca");
        
        assertEquals(1L, veiculo.getId());
        assertEquals("Fusca", veiculo.getNome());
    }
}
