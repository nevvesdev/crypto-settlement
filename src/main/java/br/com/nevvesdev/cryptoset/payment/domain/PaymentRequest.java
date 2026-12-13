package br.com.nevvesdev.cryptoset.payment.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record PaymentRequest(
		UUID id,
		BrazilianRealAmount amount,
		BtcBrlExchangeRate exchangeRate,
		BitcoinAmount bitcoinAmount,
		String paymentCode,
		Instant createdAt
) {

	public PaymentRequest {
		Objects.requireNonNull(id, "O identificador da cobrança é obrigatório.");
		Objects.requireNonNull(amount, "O valor da cobrança é obrigatório.");
		Objects.requireNonNull(exchangeRate, "A cotação usada na cobrança é obrigatória.");
		Objects.requireNonNull(bitcoinAmount, "O valor em BTC é obrigatório.");
		Objects.requireNonNull(paymentCode, "O código de pagamento é obrigatório.");
		Objects.requireNonNull(createdAt, "O instante de criação é obrigatório.");
		if (!bitcoinAmount.equals(BitcoinAmount.from(amount, exchangeRate))) {
			throw new IllegalArgumentException("O valor em BTC deve corresponder à cobrança e à cotação.");
		}
		if (!paymentCode.equals("SIM-BTC-" + id)) {
			throw new IllegalArgumentException("O código simulado deve corresponder ao identificador da cobrança.");
		}
	}

	public static PaymentRequest create(
			BrazilianRealAmount amount,
			BtcBrlExchangeRate exchangeRate,
			Instant createdAt
	) {
		UUID id = UUID.randomUUID();
		return new PaymentRequest(
				id,
				amount,
				exchangeRate,
				BitcoinAmount.from(amount, exchangeRate),
				"SIM-BTC-" + id,
				createdAt
		);
	}
}
