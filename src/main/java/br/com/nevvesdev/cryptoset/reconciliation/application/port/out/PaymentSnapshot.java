package br.com.nevvesdev.cryptoset.reconciliation.application.port.out;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record PaymentSnapshot(
		UUID paymentRequestId,
		ObservedPaymentStatus status,
		String transactionReference,
		BigDecimal instructedAmountBtc,
		BigDecimal receivedAmountBtc,
		BigDecimal exchangeRateBrlPerBtc,
		Instant quoteCapturedAt,
		int confirmations,
		int requiredConfirmations
) {

	public PaymentSnapshot {
		Objects.requireNonNull(paymentRequestId, "A cobrança é obrigatória.");
		Objects.requireNonNull(status, "O status observado é obrigatório.");
		Objects.requireNonNull(instructedAmountBtc, "O valor instruído é obrigatório.");
		Objects.requireNonNull(exchangeRateBrlPerBtc, "A cotação registrada é obrigatória.");
		Objects.requireNonNull(quoteCapturedAt, "O instante da cotação é obrigatório.");
		if (instructedAmountBtc.signum() <= 0 || exchangeRateBrlPerBtc.signum() <= 0) {
			throw new IllegalArgumentException("O valor instruído e a cotação devem ser positivos.");
		}
		if (receivedAmountBtc != null && receivedAmountBtc.signum() <= 0) {
			throw new IllegalArgumentException("O valor recebido deve ser positivo.");
		}
		if (confirmations < 0 || requiredConfirmations < 1) {
			throw new IllegalArgumentException("As quantidades de confirmação são inválidas.");
		}
	}
}
