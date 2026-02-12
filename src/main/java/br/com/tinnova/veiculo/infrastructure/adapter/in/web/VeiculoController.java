package br.com.tinnova.veiculo.infrastructure.adapter.in.web;

import br.com.tinnova.veiculo.application.core.domain.Veiculo;
import br.com.tinnova.veiculo.application.ports.in.VeiculoUseCase;
import br.com.tinnova.veiculo.application.ports.out.CambioPort;
import br.com.tinnova.veiculo.infrastructure.adapter.in.web.dto.VeiculoRequest;
import br.com.tinnova.veiculo.infrastructure.adapter.in.web.dto.VeiculoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/veiculos")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Veículos", description = "Endpoints para gerenciamento de veículos")
public class VeiculoController {

    private final VeiculoUseCase veiculoUseCase;
    private final CambioPort cambioPort;

    @Operation(summary = "Cria um novo veículo", description = "Acessível apenas por usuários com perfil ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Veículo criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos"),
            @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<VeiculoResponse> criar(@RequestBody @Valid VeiculoRequest request) {
        log.info("[C01] Recebida requisição para criar veículo: {}", request.nome());
        Veiculo veiculo = Veiculo.builder()
                .nome(request.nome())
                .marca(request.marca())
                .cor(request.cor())
                .ano(request.ano())
                .descricao(request.descricao())
                .vendido(request.vendido())
                .precoEmDolar(request.precoEmDolar())
                .build();

        Veiculo veiculoCriado = veiculoUseCase.criar(veiculo);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(veiculoCriado));
    }

    @Operation(summary = "Lista todos os veículos", description = "Retorna uma lista paginada de veículos, com opção de filtros.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listagem bem-sucedida")
    })
    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Page<VeiculoResponse>> listar(
            @RequestParam(required = false) String marca,
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) String cor,
            @RequestParam(required = false) BigDecimal minPreco,
            @RequestParam(required = false) BigDecimal maxPreco,
            Pageable pageable) {
        
        log.info("[C02] Recebida requisição de listagem. Filtros - Marca: {}, Ano: {}, Cor: {}, MinPreco: {}, MaxPreco: {}, Page: {}", marca, ano, cor, minPreco, maxPreco, pageable);

        Page<Veiculo> veiculosPage = veiculoUseCase.listarPaginado(marca, ano, cor, minPreco, maxPreco, pageable);

        Page<VeiculoResponse> response = veiculosPage.map(this::toResponse);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Busca um veículo por ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Veículo encontrado"),
            @ApiResponse(responseCode = "404", description = "Veículo não encontrado")
    })
    @GetMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<VeiculoResponse> buscarPorId(@PathVariable Long id) {
        log.info("[C02] Buscando veículo por ID: {}", id);
        return veiculoUseCase.buscarPorId(id)
                .map(veiculo -> ResponseEntity.ok(toResponse(veiculo)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Atualiza um veículo existente", description = "Acessível apenas por usuários com perfil ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Veículo atualizado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Veículo não encontrado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<VeiculoResponse> atualizar(@PathVariable Long id, @RequestBody @Valid VeiculoRequest request) {
        log.info("[C03] Atualizando veículo ID: {}", id);
        Veiculo veiculo = Veiculo.builder()
                .nome(request.nome())
                .marca(request.marca())
                .cor(request.cor())
                .ano(request.ano())
                .descricao(request.descricao())
                .vendido(request.vendido())
                .precoEmDolar(request.precoEmDolar())
                .build();

        Veiculo veiculoAtualizado = veiculoUseCase.atualizar(id, veiculo);
        return ResponseEntity.ok(toResponse(veiculoAtualizado));
    }

    @Operation(summary = "Atualiza parcialmente um veículo", description = "Acessível apenas por usuários com perfil ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Veículo atualizado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Veículo não encontrado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    @PatchMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<VeiculoResponse> atualizarParcial(@PathVariable Long id, @RequestBody Map<String, Object> campos) {
        log.info("[C03] Atualização parcial veículo ID: {}", id);
        Veiculo veiculoAtualizado = veiculoUseCase.atualizarParcial(id, campos);
        return ResponseEntity.ok(toResponse(veiculoAtualizado));
    }

    @Operation(summary = "Deleta um veículo", description = "Realiza um 'soft delete'. Acessível apenas por usuários com perfil ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "240", description = "Veículo deletado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Veículo não encontrado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        log.info("[C04] Deletando veículo ID: {}", id);
        veiculoUseCase.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Gera um relatório de veículos por marca")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Relatório gerado com sucesso")
    })
    @GetMapping("/relatorios/por-marca")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Map<String, Long>> relatorioPorMarca() {
        log.info("[C06] Gerando relatório por marca");
        return ResponseEntity.ok(veiculoUseCase.relatorioPorMarca());
    }

    private VeiculoResponse toResponse(Veiculo veiculo) {
        BigDecimal cotacaoDolar = cambioPort.getCotacaoDolar();
        BigDecimal precoEmReais = veiculo.getPrecoEmDolar().multiply(cotacaoDolar);

        return new VeiculoResponse(
                veiculo.getId(),
                veiculo.getNome(),
                veiculo.getMarca(),
                veiculo.getCor(),
                veiculo.getAno(),
                veiculo.getDescricao(),
                veiculo.isVendido(),
                veiculo.getPrecoEmDolar(),
                precoEmReais,
                cotacaoDolar,
                veiculo.getCreated(),
                veiculo.getUpdated()
        );
    }
}
