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
| 5 — Reconciliação | Não iniciada | Comparar cobranças, transações e liquidações, sinalizando divergências de forma auditável. |
| 6 — Robustez e integração | Não iniciada | Consolidar testes de integração, observabilidade, documentação da API e resiliência dos adaptadores em ambiente de teste. |

## Critérios para avançar

Uma fase só deve ser considerada concluída quando:

- os critérios e regras do fluxo correspondente estiverem documentados;
- as regras de domínio relevantes estiverem cobertas por testes automatizados;
- integrações externas estiverem isoladas por portas e verificadas com adaptadores apropriados ao ambiente;
- a documentação e o estado registrado neste roadmap refletirem o comportamento entregue;
- não houver dependência de chaves privadas ou movimentação de criptoativos reais.

## Próxima etapa

A Fase 4 foi concluída com liquidação em BRL baseada na cotação travada na cobrança, criada automaticamente após as confirmações mínimas e somente quando o BTC recebido corresponde exatamente ao instruído. Cobranças e liquidações seguem em memória e nenhum fundo é movimentado. A próxima é **5 — Reconciliação**, incluindo a análise dos pagamentos com valores divergentes.
