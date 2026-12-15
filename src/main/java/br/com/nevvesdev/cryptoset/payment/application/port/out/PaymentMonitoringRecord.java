package br.com.nevvesdev.cryptoset.payment.application.port.out;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentMonitoringRecord(
		UUID paymentRequestId,
		PaymentMonitoringState status,
		String transactionReference,
		BigDecimal instructedAmountBtc,
		BigDecimal receivedAmountBtc,
		BigDecimal exchangeRateBrlPerBtc,
		Instant quoteCapturedAt,
		int confirmations,
		int requiredConfirmations
) {
}
