package br.com.tinnova.veiculo.infrastructure.adapter.out.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@FeignClient(name = "frankfurter-api", url = "${api.exchange.frankfurter.url}")
public interface FrankfurterApiClient {

    @GetMapping("/latest?from=USD&to=BRL")
    Map<String, Object> getCotacaoDolar();
}
