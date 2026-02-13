# Veículo API

API REST para gerenciamento de veículos, desenvolvida como parte de um desafio técnico para desenvolvedor Java Pleno.

## 🚀 Tecnologias Utilizadas

*   **Java 21**
*   **Spring Boot 3.4.2**
*   **Spring Security + JWT** (Autenticação e Autorização)
*   **Spring Data JPA** (Persistência)
*   **H2 Database** (Banco de dados em memória para desenvolvimento/testes)
*   **Redis** (Cache de cotação do dólar)
*   **Testcontainers** (Testes de integração com infraestrutura real)
*   **OpenAPI / Swagger** (Documentação da API)
*   **Feign Client** (Integração com APIs externas)
*   **Lombok** & **MapStruct**

## 📋 Funcionalidades

*   **CRUD de Veículos:** Cadastro, listagem, atualização (total e parcial) e remoção.
*   **Filtros Avançados:** Busca por marca, ano, cor e faixa de preço.
*   **Soft Delete:** Veículos removidos são apenas marcados como inativos.
*   **Conversão de Moeda:** O preço é armazenado em Dólar (USD) e retornado em Reais (BRL) usando cotação em tempo real.
*   **Cache:** A cotação do dólar é cacheada no Redis para performance e resiliência.
*   **Segurança:**
    *   Autenticação via Token JWT.
    *   Perfil **ADMIN**: Acesso total.
    *   Perfil **USER**: Acesso apenas para consulta.

## 🛠️ Como Executar

### Pré-requisitos

*   Java 21+
*   Maven
*   Docker (opcional, necessário apenas para rodar os testes de integração com Testcontainers ou se quiser rodar Redis localmente)

### Passos

1.  **Clone o repositório:**
    ```bash
    git clone https://github.com/Luiz-Gomesdev/Teste-tinnova.git
    cd Teste-tinnova
    ```

2.  **Compile e empacote o projeto:**
    ```bash
    mvn clean package
    ```

3.  **Execute a aplicação:**
    ```bash
    mvn spring-boot:run
    ```
    Ou execute o JAR gerado:
    ```bash
    java -jar target/veiculo-api-0.0.1-SNAPSHOT.jar
    ```

A API estará disponível em `http://localhost:8080`.

## 📚 Documentação da API (Swagger)

Após iniciar a aplicação, acesse a documentação interativa em:

👉 **[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**

![img.png](img.png)

## 🧪 Testes

O projeto possui uma suíte robusta de testes automatizados:

*   **Testes Unitários:** Cobrem domínio, serviços e controllers isoladamente.
*   **Testes de Integração:** Usam **Testcontainers** para subir instâncias reais de PostgreSQL e Redis em containers Docker, garantindo fidelidade ao ambiente de produção.

Para rodar os testes:

```bash
mvn test
```

> **Nota:** Certifique-se de que o Docker esteja rodando para que os testes de integração funcionem.

## 🔒 Autenticação (Como testar)

A API é protegida. Para acessar os endpoints, você precisa de um token JWT.

1.  **Login (Obter Token):**
    *   Endpoint: `POST /auth/login`
    *   Body:
        ```json
        {
          "username": "admin",
          "password": "password"
        }
        ```
    *   *Nota: Usuários padrão são criados em memória para demonstração (ver `ApplicationConfig` ou `SecurityConfig`).*

2.  **Usar o Token:**
    *   Adicione o cabeçalho `Authorization` nas requisições:
        ```
        Authorization: Bearer <SEU_TOKEN_JWT>
        ```

## 🏛️ Decisões de Arquitetura

*   **Arquitetura Hexagonal (Ports & Adapters):** O núcleo da aplicação (`application.core`) é isolado de frameworks e detalhes de infraestrutura, facilitando testes e manutenção.
*   **Clean Code:** Código limpo, sem comentários desnecessários e com nomes significativos.
*   **Resiliência:** Fallback implementado para a consulta de cotação do dólar (AwesomeAPI -> Frankfurter).
