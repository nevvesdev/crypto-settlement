package br.com.nevvesdev.cryptoset.payment.adapter.in.web;

import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoring;
import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoringStatus;
import br.com.nevvesdev.cryptoset.payment.domain.PaymentAmountMatchStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentMonitoringResponse(
		UUID paymentRequestId,
		BigDecimal amountBrl,
		BigDecimal amountBtc,
		BigDecimal receivedAmountBtc,
		PaymentMonitoringStatus status,
		PaymentAmountMatchStatus amountMatchStatus,
		String transactionReference,
		int confirmations,
		int requiredConfirmations
) {

	public static PaymentMonitoringResponse from(PaymentMonitoring monitoring) {
		return new PaymentMonitoringResponse(
				monitoring.paymentRequest().id(),
				monitoring.paymentRequest().amount().value(),
				monitoring.paymentRequest().bitcoinAmount().value(),
				monitoring.receivedAmount() == null ? null : monitoring.receivedAmount().value(),
				monitoring.status(),
				monitoring.amountMatchStatus(),
				monitoring.transactionReference(),
				monitoring.confirmations(),
				monitoring.requiredConfirmations()
		);
	}
}
