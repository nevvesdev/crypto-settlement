# Cobrança e instrução simulada

## Contrato HTTP

`POST /api/v1/payment-requests` recebe:

```json
{
  "amountBrl": 500.00
}
```

O valor deve ser positivo, ter no máximo duas casas decimais e até doze dígitos inteiros. A resposta `200 OK` contém o identificador, valor solicitado, cotação usada, valor em BTC e horário da cotação. Como esta fase não persiste cobranças, não há consulta posterior por identificador.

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
