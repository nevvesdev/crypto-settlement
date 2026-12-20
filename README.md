# Crypto Settlement

API para receber pagamentos em criptoativos, acompanhar confirmações, calcular valores equivalentes em moeda fiduciária e registrar liquidações.

> **Estado do projeto:** Fase 6 concluída — contrato OpenAPI, probes de saúde e CI. Os fluxos de cobrança, monitoramento e liquidação continuam simulados; não há custódia nem movimentação de criptoativos.

## Visão do produto

O estabelecimento solicita uma cobrança em reais. A aplicação obtém uma cotação de referência, calcula o valor correspondente em criptoativo, apresenta uma instrução de pagamento e acompanha a transação até o número necessário de confirmações. Depois, calcula o valor de liquidação e mantém os registros disponíveis para consulta e reconciliação.

O primeiro fluxo de referência considera uma cobrança em BRL e pagamento em BTC. Regras como validade da cotação, tolerância de valores e critérios de liquidação são refinadas conforme cada fase é implementada e testada.

## Escopo e segurança

- O desenvolvimento inicial usa simulações e integrações em ambientes de teste.
- O sistema não armazenará chaves privadas, não custodiará criptoativos e não movimentará criptomoedas reais.
- Liquidações nesta etapa são registros e cálculos simulados; não representam uma transferência bancária.
- Credenciais e segredos não devem ser versionados no repositório.

## Fluxo de negócio

1. **Payment Request:** receber uma solicitação de cobrança em BRL.
2. **Exchange Rate:** obter uma cotação de referência para o criptoativo.
3. **Payment Instruction:** calcular e apresentar as instruções de pagamento em BTC.
4. **Blockchain Monitoring:** identificar uma transação recebida por meio de um adaptador de teste.
5. **Confirmation Tracking:** acompanhar confirmações até o critério configurado.
6. **Conversion:** calcular o valor equivalente para liquidação usando a regra de conversão definida.
7. **Settlement:** registrar o resultado da liquidação simulada.
8. **Reconciliation:** comparar cobranças, transações identificadas e liquidações registradas.

## Arquitetura

O projeto começa como um **monólito modular**, sem distribuir componentes em microserviços prematuramente. Onion Architecture, Clean Architecture, DDD e Ports and Adapters orientam a organização: regras de negócio independentes de frameworks, limites explícitos entre módulos e integrações externas substituíveis. Os detalhes de dependências, responsabilidades, erros e testes estão em [Fundamentos arquiteturais](docs/architecture.md).

## Tecnologias e pré-requisitos

- Java 21
- Maven Wrapper incluído no repositório
- Spring Boot 4.2.0

## Gerar uma instrução simulada

O endpoint `POST /api/v1/payment-requests` recebe um valor em BRL e retorna uma instrução BTC identificada explicitamente como simulação:

```bash
curl -X POST http://localhost:8080/api/v1/payment-requests \
  -H 'Content-Type: application/json' \
  -d '{"amountBrl": 500.00}'
```

A cotação usada pelo adaptador simulado tem um valor de exemplo e pode ser configurada pela variável `CRYPTO_SETTLEMENT_SIMULATED_BTC_BRL_RATE` (padrão `350000.00`). Ela não é uma cotação de mercado. O código `SIM-BTC-...` não é endereço de carteira e não deve ser usado para enviar criptoativos.

As cobranças e liquidações ficam apenas em memória durante a execução para permitir acompanhar confirmações; reiniciar a aplicação apaga os dados.

Os endpoints para simular transações são desabilitados por padrão. Em ambiente local/teste, habilite com `CRYPTO_SETTLEMENT_SIMULATION_TRANSACTIONS_ENABLED=true`; nunca use essa opção em ambiente acessível a pagamentos reais.

Execute a reconciliação sob demanda com `POST /api/v1/reconciliations`. O relatório classifica cobranças e liquidações, sem alterar os registros.

A especificação OpenAPI 3.1 está em [`/openapi.json`](src/main/resources/static/openapi.json) e é servida pela aplicação em `GET /openapi.json`. Ela pode ser importada em ferramentas compatíveis com OpenAPI para explorar os endpoints e exemplos. As rotas de simulação constam no contrato, mas ficam desabilitadas por padrão.

O contrato, exemplos e regras de arredondamento, monitoramento e liquidação simulada estão em [Cobrança e instrução simulada](docs/payment-requests.md). Os probes de execução estão disponíveis em `/actuator/health/liveness` e `/actuator/health/readiness`; somente `health` e `info` são expostos pelo Actuator.

## Executar e testar

Na raiz do projeto:

```bash
./mvnw spring-boot:run
```

Para executar testes unitários, de API e de arquitetura:

```bash
./mvnw test
```

No Windows, use `mvnw.cmd` no lugar de `./mvnw`.

## Estado atual

O projeto já contém endpoints para criar e consultar cobranças, acompanhar confirmações simuladas e consultar liquidações simuladas, além do relatório de reconciliação sob demanda. O estado é mantido em memória; não há banco de dados, integração com cotação de mercado ou conexão com blockchain.

Pull requests e atualizações da branch `main` executam `./mvnw verify` via GitHub Actions usando Java 21. A aplicação publica apenas informações operacionais não sensíveis no endpoint Actuator; os registros e relatórios permanecem transitórios e em memória.

Consulte o [ROADMAP](ROADMAP.md) para acompanhar as fases e decisões de evolução.

## Desenvolvido por

João Victor · [GitHub](https://github.com/nevvesdev) · [LinkedIn](https://www.linkedin.com/in/nevvesdev/)

## Licença

Distribuído sob a licença MIT. Veja o arquivo [LICENSE](LICENSE).
