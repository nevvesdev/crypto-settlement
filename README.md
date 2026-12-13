# Crypto Settlement

API para receber pagamentos em criptoativos, acompanhar confirmações, calcular valores equivalentes em moeda fiduciária e registrar liquidações.

> **Estado do projeto:** Fase 0 — scaffold e documentação inicial. As funcionalidades de negócio ainda não foram implementadas.

## Visão do produto

O estabelecimento solicita uma cobrança em reais. A aplicação obtém uma cotação de referência, calcula o valor correspondente em criptoativo, apresenta uma instrução de pagamento e acompanha a transação até o número necessário de confirmações. Depois, calcula o valor de liquidação e mantém os registros disponíveis para consulta e reconciliação.

O primeiro fluxo de referência considera uma cobrança em BRL e pagamento em BTC. Regras como validade da cotação, tolerância de valores, quantidade de confirmações e critérios de liquidação serão definidas e testadas antes de serem implementadas.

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

O projeto começa como um **monólito modular**, sem distribuir componentes em microserviços prematuramente.

- **Onion Architecture e Clean Architecture:** regras de negócio independentes de frameworks e detalhes de infraestrutura; dependências apontam para o domínio.
- **DDD:** modelagem baseada nos conceitos e invariantes do negócio, com linguagem ubíqua consistente.
- **Ports and Adapters (Hexagonal):** integrações de cotação e blockchain isoladas atrás de portas, com adaptadores simulados para testes.
- **SOLID e Clean Code:** responsabilidades coesas, nomes explícitos e abstrações justificadas pelas necessidades do domínio.

Os limites entre módulos serão definidos conforme os fluxos e invariantes forem implementados. A arquitetura deve facilitar testes e permitir evolução futura sem assumir desde já uma distribuição em serviços.

## Tecnologias e pré-requisitos

- Java 21
- Maven Wrapper incluído no repositório
- Spring Boot 4.2.0

## Executar e testar

Na raiz do projeto:

```bash
./mvnw spring-boot:run
```

Para executar os testes:

```bash
./mvnw test
```

No Windows, use `mvnw.cmd` no lugar de `./mvnw`.

## Estado atual

O scaffold contém a aplicação Spring Boot, configuração mínima, dependências web, validação e Actuator, além do teste inicial de carregamento do contexto. Ainda não há endpoints de negócio, modelo de domínio, persistência ou integrações de cotação e blockchain.

Consulte o [ROADMAP](ROADMAP.md) para acompanhar as fases e decisões de evolução.
