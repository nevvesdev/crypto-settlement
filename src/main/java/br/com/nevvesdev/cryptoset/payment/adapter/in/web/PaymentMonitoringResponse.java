package br.com.nevvesdev.cryptoset.payment.adapter.in.web;

import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoring;
import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoringStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentMonitoringResponse(
		UUID paymentRequestId,
		BigDecimal amountBrl,
		BigDecimal amountBtc,
		PaymentMonitoringStatus status,
		String transactionReference,
		int confirmations,
		int requiredConfirmations
) {

	public static PaymentMonitoringResponse from(PaymentMonitoring monitoring) {
		return new PaymentMonitoringResponse(
				monitoring.paymentRequest().id(),
				monitoring.paymentRequest().amount().value(),
				monitoring.paymentRequest().bitcoinAmount().value(),
				monitoring.status(),
				monitoring.transactionReference(),
				monitoring.confirmations(),
				monitoring.requiredConfirmations()
		);
	}
}
