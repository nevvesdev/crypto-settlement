# Roadmap — Crypto Settlement

Este documento registra a evolução incremental do Crypto Settlement. As fases são orientativas, sem prazo fixo; cada avanço deve preservar o escopo inicial de simulação e testes e ser validado por testes automatizados.

## Princípios de entrega

- Implementar um fluxo de negócio coerente por vez, com regras explícitas e testes.
- Manter as dependências apontando para o domínio; frameworks e serviços externos ficam nos adaptadores.
- Preferir um monólito modular e extrair serviços somente quando houver uma necessidade concreta.
- Usar adaptadores simulados nos fluxos iniciais; não armazenar chaves privadas nem movimentar criptoativos reais.
- Registrar cada mudança em commits pequenos, semânticos, de uma linha e em PT-BR.

## Fases

| Fase | Status | Objetivo |
|---|---|---|
| 0 — Scaffold e documentação | Concluída | Preparar o scaffold Spring Boot e registrar visão, limites, arquitetura e roadmap. |
| 1 — Fundamentos arquiteturais | Concluída | Definir limites dos módulos, convenções, tratamento de erros e fundação testável sem acoplar o domínio ao Spring. |
| 2 — Cobrança e instrução de pagamento | Concluída | Modelar a solicitação em BRL, obter uma cotação por porta e gerar instrução BTC usando adaptadores simulados. |
| 3 — Monitoramento e confirmações | Concluída | Identificar transações de teste e acompanhar confirmações, preservando estados e invariantes do pagamento. |
| 4 — Conversão e liquidação | Concluída | Definir regras de conversão e registrar uma liquidação simulada rastreável, sem movimentação de fundos. |
| 5 — Reconciliação | Concluída | Comparar cobranças, transações e liquidações, sinalizando divergências em um relatório sob demanda. |
| 6 — Robustez e integração | Concluída | Publicar contrato OpenAPI, probes operacionais e CI; ampliar validações de integração e preparar resiliência quando houver provedores externos reais. |

## Critérios para avançar

Uma fase só deve ser considerada concluída quando:

- os critérios e regras do fluxo correspondente estiverem documentados;
- as regras de domínio relevantes estiverem cobertas por testes automatizados;
- integrações externas estiverem isoladas por portas e verificadas com adaptadores apropriados ao ambiente;
- a documentação e o estado registrado neste roadmap refletirem o comportamento entregue;
- não houver dependência de chaves privadas ou movimentação de criptoativos reais.

## Próxima etapa

A Fase 6 foi concluída com contrato OpenAPI 3.1 servido pela aplicação, probes de liveness/readiness sem exposição de detalhes sensíveis, endpoint de informações operacionais limitado e CI em Java 21 executando `./mvnw verify`. A suíte final tem 45 testes aprovados. Retentativas e circuit breakers ficam para uma fase com provedores externos reais, evitando resiliência artificial em adaptadores locais.

A próxima evolução deverá priorizar persistência durável e integração com provedores em sandbox, mantendo segredos fora do repositório, os limites modulares e a ausência de custódia ou movimentação de fundos.
