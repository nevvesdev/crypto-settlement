# Cobrança e instrução simulada

## Contrato HTTP

`POST /api/v1/payment-requests` recebe:

```json
{
  "amountBrl": 500.00
}
```

O valor deve ser positivo, ter no máximo duas casas decimais e até doze dígitos inteiros. A resposta `200 OK` contém o identificador, valor solicitado, cotação usada, valor em BTC e horário da cotação. As cobranças e liquidações são guardadas somente em memória para permitir o acompanhamento nesta fase; elas não sobrevivem a reinicializações e não há armazenamento durável.

Exemplo de resposta:

```json
{
  "paymentRequestId": "cd58fb27-8ac3-4f94-84d2-79845ee1f82a",
  "amountBrl": 500.00,
  "exchangeRateBrlPerBtc": 350000.00,
  "amountBtc": 0.00142857,
  "paymentCode": "SIM-BTC-cd58fb27-8ac3-4f94-84d2-79845ee1f82a",
  "environment": "SIMULATION",
  "quoteCapturedAt": "2026-12-13T15:00:00Z",
  "createdAt": "2026-12-13T15:00:00Z"
}
```

O código de pagamento é uma referência fictícia, não um endereço Bitcoin e não pode receber uma transação.

## Regras aplicadas

- A cobrança é informada em BRL e deve ser maior que zero.
- A cotação representa BRL por BTC, deve ser positiva e é registrada na resposta junto ao instante em que foi obtida.
- O valor BTC é `valor BRL / cotação`, arredondado com `HALF_UP` para oito casas decimais.
- Se o resultado arredondado for zero, a API responde `422 Unprocessable Content`. Um resultado de meio satoshi arredonda para um satoshi.
- Campos ausentes, valor não positivo, excesso de casas decimais ou formato inválido respondem `400 Bad Request`.

## Cotação de teste

O adaptador usa o valor configurado em `crypto-settlement.simulation.btc-brl-rate`. O padrão `350000.00` é apenas um valor de exemplo, não uma cotação de mercado. Pode ser substituído pela variável `CRYPTO_SETTLEMENT_SIMULATED_BTC_BRL_RATE`. Não há consulta a provedores externos nesta fase.

## Monitoramento simulado

Consulte `GET /api/v1/payment-requests/{paymentRequestId}` para obter o status e as confirmações. O mínimo necessário é configurável por `crypto-settlement.monitoring.required-confirmations` ou `CRYPTO_SETTLEMENT_MONITORING_REQUIRED_CONFIRMATIONS` e, por padrão, é três.

Os endpoints de simulação estão **desabilitados por padrão**. Em ambiente local/teste, habilite-os com `CRYPTO_SETTLEMENT_SIMULATION_TRANSACTIONS_ENABLED=true`. Nunca os habilite em uma implantação acessível a pagamentos ou usuários reais.

Registre uma transação fictícia:

```bash
curl -X POST http://localhost:8080/api/v1/simulations/payment-requests/<ID>/transactions \
  -H 'Content-Type: application/json' \
  -d '{"transactionReference":"SIM-TX-123","amountBtc":0.00142857}'
```

Atualize a contagem simulada:

```bash
curl -X PUT http://localhost:8080/api/v1/simulations/payment-requests/<ID>/confirmations \
  -H 'Content-Type: application/json' \
  -d '{"confirmations":3}'
```

As referências são limitadas ao formato `SIM-TX-...` (até 64 caracteres após o prefixo) para evitar confundi-las com identificadores reais de transação. A contagem aceita valores de zero a cem mil. O valor BTC recebido também é informado; `amountMatchStatus` mostra `MATCHED`, `UNDERPAID` ou `OVERPAID`, enquanto `status` acompanha apenas as confirmações. O estado progride de `AWAITING_PAYMENT` para `TRANSACTION_DETECTED`, `CONFIRMING` e `CONFIRMED`. Repetir a mesma referência com o mesmo valor é idempotente; substituir a transação ou reduzir confirmações retorna `409 Conflict`. Referências desconhecidas retornam `404 Not Found`.

Essa API injeta eventos de teste; ela não consulta nem monitora uma blockchain real.

## Conversão e liquidação simulada

Quando o pagamento atingir o mínimo de confirmações configurado, o sistema registra uma liquidação se o valor BTC recebido corresponder exatamente ao instruído, em satoshis. Um pagamento confirmado com valor divergente continua disponível para conferência, mas não gera liquidação.

A conversão usa o BTC recebido multiplicado pela cotação BTC/BRL capturada na cobrança. O resultado em BRL é arredondado com `HALF_UP` para duas casas decimais. Por exemplo, `0.00016667 BTC × R$ 3.000.000,00/BTC = R$ 500,01`. A liquidação é criada automaticamente e apenas uma vez por cobrança. Consulte `GET /api/v1/payment-requests/{paymentRequestId}/settlement`; antes da liquidação, a consulta retorna `404 Not Found`.

O status `SIMULATED` é somente um registro contábil de teste: não solicita saque, não transfere fundos e não representa pagamento bancário. Cobranças e liquidações são armazenadas em memória e desaparecem ao reiniciar a aplicação.

## Reconciliação sob demanda

Execute `POST /api/v1/reconciliations` para gerar um relatório de leitura sobre todas as cobranças e liquidações atualmente em memória. A chamada não cria, altera nem persiste registros; o relatório inclui `generatedAt`, totais, contagens por resultado e itens ordenados por identificador.

Resultados possíveis:

- `PAYMENT_PENDING`: cobrança ainda sem transação.
- `CONFIRMATIONS_PENDING`: transação identificada que não atingiu o mínimo de confirmações.
- `AMOUNT_MISMATCH`: pagamento confirmado com valor BTC diferente do instruído.
- `SETTLEMENT_MISSING`: pagamento confirmado e com valor correspondente, sem liquidação.
- `SETTLEMENT_MISMATCH`: dados da liquidação divergem do pagamento ou ela foi registrada antes da confirmação.
- `RECONCILED`: pagamento e liquidação conferem em referência, BTC, cotação e BRL.
- `ORPHAN_SETTLEMENT`: liquidação sem cobrança correspondente.

A reconciliação usa snapshots obtidos dos repositórios em memória. Os itens e resultados não são gravados, reiniciam junto com a aplicação e a leitura não é uma transação atômica entre os dois repositórios; portanto, o relatório não substitui um livro-razão durável nem uma trilha de auditoria de produção.
