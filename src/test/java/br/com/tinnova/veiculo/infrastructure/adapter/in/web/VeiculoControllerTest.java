package br.com.tinnova.veiculo.infrastructure.adapter.in.web;

import br.com.tinnova.veiculo.application.core.domain.Veiculo;
import br.com.tinnova.veiculo.application.ports.in.VeiculoUseCase;
import br.com.tinnova.veiculo.application.ports.out.CambioPort;
import br.com.tinnova.veiculo.infrastructure.adapter.in.web.dto.VeiculoRequest;
import br.com.tinnova.veiculo.infrastructure.configuration.security.JwtAuthenticationFilter;
import br.com.tinnova.veiculo.infrastructure.configuration.security.JwtService;
import br.com.tinnova.veiculo.infrastructure.configuration.security.SecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = VeiculoController.class, properties = {
        "security.role.admin=ADMIN",
        "security.role.user=USER"
})
@Import(SecurityConfig.class)
class VeiculoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private VeiculoUseCase veiculoUseCase;

    @MockBean
    private CambioPort cambioPort;

    @MockBean
    private JwtService jwtService;
    @MockBean
    private UserDetailsService userDetailsService;
    @MockBean
    private AuthenticationProvider authenticationProvider;
    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void setUp() throws Exception {
        doAnswer(invocation -> {
            ServletRequest request = invocation.getArgument(0);
            ServletResponse response = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(request, response);
            return null;
        }).when(jwtAuthenticationFilter).doFilter(any(), any(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void should_CreateVeiculo_When_AdminAndValidRequest() throws Exception {
        VeiculoRequest request = new VeiculoRequest("Fusca", "VW", "Azul", 1970, "Clássico", false, new BigDecimal("5000"));
        Veiculo veiculoCriado = Veiculo.builder().id(1L).nome("Fusca").precoEmDolar(new BigDecimal("5000")).build();

        when(veiculoUseCase.criar(any(Veiculo.class))).thenReturn(veiculoCriado);
        when(cambioPort.getCotacaoDolar()).thenReturn(new BigDecimal("5.00"));

        mockMvc.perform(post("/veiculos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nome").value("Fusca"))
                .andExpect(jsonPath("$.precoEmReais").value(25000.00));
    }

    @Test
    @WithMockUser(roles = "USER")
    void should_ReturnForbidden_When_UserTriesToCreateVeiculo() throws Exception {
        VeiculoRequest request = new VeiculoRequest("Fusca", "VW", "Azul", 1970, "Clássico", false, new BigDecimal("5000"));

        mockMvc.perform(post("/veiculos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void should_ReturnBadRequest_When_CreateVeiculoWithInvalidData() throws Exception {
        VeiculoRequest request = new VeiculoRequest("", "", "", null, null, false, null);

        mockMvc.perform(post("/veiculos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "USER")
    void should_GetVeiculoById_When_UserIsAuthenticated() throws Exception {
        Veiculo veiculo = Veiculo.builder().id(1L).nome("Fusca").precoEmDolar(new BigDecimal("5000")).build();
        when(veiculoUseCase.buscarPorId(1L)).thenReturn(Optional.of(veiculo));
        when(cambioPort.getCotacaoDolar()).thenReturn(new BigDecimal("5.00"));

        mockMvc.perform(get("/veiculos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nome").value("Fusca"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void should_ReturnNotFound_When_VeiculoByIdDoesNotExist() throws Exception {
        when(veiculoUseCase.buscarPorId(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/veiculos/1"))
                .andExpect(status().isNotFound());
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void should_UpdateParcial_When_AdminAndValidRequest() throws Exception {
        Map<String, Object> campos = Map.of("nome", "Fusca Novo");
        Veiculo veiculoAtualizado = Veiculo.builder().id(1L).nome("Fusca Novo").precoEmDolar(new BigDecimal("5000")).build();

        when(veiculoUseCase.atualizarParcial(anyLong(), any())).thenReturn(veiculoAtualizado);
        when(cambioPort.getCotacaoDolar()).thenReturn(new BigDecimal("5.00"));

        mockMvc.perform(patch("/veiculos/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(campos)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Fusca Novo"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void should_DeleteVeiculo_When_Admin() throws Exception {
        mockMvc.perform(delete("/veiculos/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "USER")
    void should_ReturnForbidden_When_UserTriesToDeleteVeiculo() throws Exception {
        mockMvc.perform(delete("/veiculos/1")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }
}
