package br.com.nevvesdev.cryptoset.settlement.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record Settlement(
		UUID id,
		UUID paymentRequestId,
		String transactionReference,
		BigDecimal bitcoinAmount,
		BigDecimal exchangeRateBrlPerBtc,
		Instant quoteCapturedAt,
		BigDecimal amountBrl,
		Instant settledAt
) {

	public Settlement {
		Objects.requireNonNull(id, "O identificador da liquidação é obrigatório.");
		Objects.requireNonNull(paymentRequestId, "A cobrança é obrigatória.");
		Objects.requireNonNull(transactionReference, "A referência da transação é obrigatória.");
		Objects.requireNonNull(bitcoinAmount, "O valor recebido em BTC é obrigatório.");
		Objects.requireNonNull(exchangeRateBrlPerBtc, "A cotação da cobrança é obrigatória.");
		Objects.requireNonNull(quoteCapturedAt, "O instante da cotação é obrigatório.");
		Objects.requireNonNull(amountBrl, "O valor liquidado em BRL é obrigatório.");
		Objects.requireNonNull(settledAt, "O instante da liquidação é obrigatório.");
		if (transactionReference.isBlank()) {
			throw new IllegalArgumentException("A referência da transação não pode estar vazia.");
		}
		try {
			bitcoinAmount = bitcoinAmount.setScale(8, RoundingMode.UNNECESSARY);
		} catch (ArithmeticException exception) {
			throw new IllegalArgumentException("O valor liquidado em BTC deve ter oito casas decimais.", exception);
		}
		if (bitcoinAmount.signum() <= 0 || exchangeRateBrlPerBtc.signum() <= 0) {
			throw new IllegalArgumentException("O valor em BTC e a cotação devem ser maiores que zero.");
		}

		BigDecimal expectedAmount = calculateBrlAmount(bitcoinAmount, exchangeRateBrlPerBtc);
		try {
			amountBrl = amountBrl.setScale(2, RoundingMode.UNNECESSARY);
		} catch (ArithmeticException exception) {
			throw new IllegalArgumentException("O valor liquidado em BRL deve ter duas casas decimais.", exception);
		}
		if (amountBrl.signum() <= 0 || !amountBrl.equals(expectedAmount)) {
			throw new IllegalArgumentException("O valor liquidado deve corresponder ao BTC e à cotação registrados.");
		}
	}

	public static Settlement create(
			UUID paymentRequestId,
			String transactionReference,
			BigDecimal bitcoinAmount,
			BigDecimal exchangeRateBrlPerBtc,
			Instant quoteCapturedAt,
			Instant settledAt
	) {
		return new Settlement(
				UUID.randomUUID(),
				paymentRequestId,
				transactionReference,
				bitcoinAmount,
				exchangeRateBrlPerBtc,
				quoteCapturedAt,
				calculateBrlAmount(bitcoinAmount, exchangeRateBrlPerBtc),
				settledAt
		);
	}

	private static BigDecimal calculateBrlAmount(
			BigDecimal bitcoinAmount,
			BigDecimal exchangeRateBrlPerBtc
	) {
		Objects.requireNonNull(bitcoinAmount, "O valor recebido em BTC é obrigatório.");
		Objects.requireNonNull(exchangeRateBrlPerBtc, "A cotação é obrigatória.");
		return bitcoinAmount.multiply(exchangeRateBrlPerBtc).setScale(2, RoundingMode.HALF_UP);
	}
}
