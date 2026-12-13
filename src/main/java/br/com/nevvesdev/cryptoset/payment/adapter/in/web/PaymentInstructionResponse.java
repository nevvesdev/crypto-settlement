package br.com.nevvesdev.cryptoset.payment.adapter.in.web;

import br.com.nevvesdev.cryptoset.payment.domain.PaymentRequest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentInstructionResponse(
		UUID paymentRequestId,
		BigDecimal amountBrl,
		BigDecimal exchangeRateBrlPerBtc,
		BigDecimal amountBtc,
		String paymentCode,
		String environment,
		Instant quoteCapturedAt,
		Instant createdAt
) {

	public static PaymentInstructionResponse from(PaymentRequest paymentRequest) {
		return new PaymentInstructionResponse(
				paymentRequest.id(),
				paymentRequest.amount().value(),
				paymentRequest.exchangeRate().brlPerBtc(),
				paymentRequest.bitcoinAmount().value(),
				paymentRequest.paymentCode(),
				"SIMULATION",
				paymentRequest.exchangeRate().capturedAt(),
				paymentRequest.createdAt()
		);
	}
}
