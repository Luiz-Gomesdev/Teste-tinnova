package br.com.tinnova.veiculo.infrastructure.adapter.out.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@FeignClient(name = "awesome-api", url = "${api.exchange.awesome.url}")
public interface AwesomeApiClient {

    @GetMapping("/json/last/USD-BRL")
    Map<String, Map<String, String>> getCotacaoDolar();
}
