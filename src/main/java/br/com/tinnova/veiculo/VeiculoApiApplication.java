package br.com.tinnova.veiculo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class VeiculoApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(VeiculoApiApplication.class, args);
	}

}
