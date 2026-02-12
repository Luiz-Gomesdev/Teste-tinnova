package br.com.tinnova.veiculo.infrastructure.adapter.in.web;

import br.com.tinnova.veiculo.AbstractIntegrationTest;
import br.com.tinnova.veiculo.application.ports.out.CambioPort;
import br.com.tinnova.veiculo.infrastructure.adapter.out.persistence.repository.VeiculoJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de Integração para VeiculoController usando Testcontainers
 */
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "security.role.admin=ADMIN",
        "security.role.user=USER"
})
class VeiculoControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VeiculoJpaRepository veiculoRepository;

    @MockBean
    private CambioPort cambioPort;

    @Value("${security.role.admin}")
    private String adminRole;

    @BeforeEach
    void setUp() {
        veiculoRepository.deleteAll();

        when(cambioPort.getCotacaoDolar()).thenReturn(new BigDecimal("5.00"));
        System.out.println("Admin Role Property: " + adminRole);
    }

    @Test
    @WithMockUser(username = "admin", authorities = "ROLE_ADMIN")
    void when_fluxoCompletoAdmin_should_FuncionarCorretamente() throws Exception {
        String requestBody = """
                {
                    "nome": "Civic",
                    "marca": "Honda",
                    "cor": "Preto",
                    "ano": 2022,
                    "descricao": "Novo",
                    "vendido": false,
                    "precoEmDolar": 4000
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Civic"))
                .andExpect(jsonPath("$.id").exists())
                .andReturn();

        String responseBody = createResult.getResponse().getContentAsString();
        int idIndex = responseBody.indexOf("\"id\":");
        String idPart = responseBody.substring(idIndex + 5, responseBody.indexOf(",", idIndex));
        Long id = Long.parseLong(idPart.trim());

        mockMvc.perform(get("/veiculos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].nome").value("Civic"))
                .andExpect(jsonPath("$.totalElements").exists());

        mockMvc.perform(get("/veiculos/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.nome").value("Civic"));

        mockMvc.perform(delete("/veiculos/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/veiculos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    @WithMockUser(username = "user", authorities = "ROLE_USER")
    void when_userRoleTryPost_should_forbiddenReturn403() throws Exception {
        String requestBody = """
                {
                    "nome": "Civic",
                    "marca": "Honda",
                    "cor": "Preto",
                    "ano": 2022,
                    "descricao": "Novo",
                    "vendido": false,
                    "precoEmDolar": 4000
                }
                """;

        mockMvc.perform(post("/veiculos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user", authorities = "ROLE_USER")
    void when_userRoleGet_should_success200() throws Exception {
        mockMvc.perform(get("/veiculos"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", authorities = "ROLE_ADMIN")
    void when_adminRoleGet_should_success200() throws Exception {
        mockMvc.perform(get("/veiculos"))
                .andExpect(status().isOk());
    }
}
