package br.com.tinnova.veiculo.infrastructure.adapter.out.feign;

import br.com.tinnova.veiculo.application.ports.out.CambioPort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CambioService implements CambioPort {

    private final AwesomeApiClient awesomeApiClient;
    private final FrankfurterApiClient frankfurterApiClient;

    @Override
    @Cacheable(value = "cotacaoDolar", unless = "#result == null")
    @CircuitBreaker(name = "cotacaoDolar", fallbackMethod = "getCotacaoDolarFallback")
    public BigDecimal getCotacaoDolar() {
        log.info("[C01] Buscando cotação do dólar na AwesomeAPI");
        Map<String, Map<String, String>> response = awesomeApiClient.getCotacaoDolar();
        if (response != null && response.containsKey("USDBRL")) {
            String bid = response.get("USDBRL").get("bid");
            return new BigDecimal(bid);
        }
        // Lançar exceção para ativar o Circuit Breaker se a resposta for inválida
        throw new RuntimeException("Resposta inválida da AwesomeAPI");
    }

    @SuppressWarnings("unchecked")
    private BigDecimal getCotacaoDolarFallback(Throwable t) {
        log.warn("[C02] Circuit Breaker ativado para AwesomeAPI. Causa: {}. Usando fallback.", t.getMessage());
        try {
            log.info("[C03] Buscando cotação do dólar na FrankfurterAPI (Fallback)");
            Map<String, Object> response = frankfurterApiClient.getCotacaoDolar();
            if (response != null && response.containsKey("rates")) {
                Map<String, Object> rates = (Map<String, Object>) response.get("rates");
                if (rates.containsKey("BRL")) {
                    return new BigDecimal(rates.get("BRL").toString());
                }
            }
        } catch (Exception e) {
            log.error("[C04] Erro ao buscar cotação na FrankfurterAPI: {}", e.getMessage());
        }
        
        throw new RuntimeException("Não foi possível obter a cotação do dólar em nenhuma das fontes.");
    }
}
