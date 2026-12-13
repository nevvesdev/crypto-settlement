package br.com.nevvesdev.cryptoset.payment.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentMonitoringTest {

	private final PaymentRequest paymentRequest = PaymentRequest.create(
			new BrazilianRealAmount(new BigDecimal("500.00")),
			new BtcBrlExchangeRate(
					new BigDecimal("350000.00"),
					Instant.parse("2026-12-13T12:00:00Z")
			),
			Instant.parse("2026-12-13T12:00:00Z")
	);

	@Test
	void movesFromAwaitingPaymentToConfirmed() {
		PaymentMonitoring monitoring = PaymentMonitoring.awaitingPayment(paymentRequest, 3);

		assertEquals(PaymentMonitoringStatus.AWAITING_PAYMENT, monitoring.status());

		monitoring = monitoring.registerTransaction("SIM-TX-123");
		assertEquals(PaymentMonitoringStatus.TRANSACTION_DETECTED, monitoring.status());

		monitoring = monitoring.updateConfirmations(2);
		assertEquals(PaymentMonitoringStatus.CONFIRMING, monitoring.status());

		monitoring = monitoring.updateConfirmations(3);
		assertEquals(PaymentMonitoringStatus.CONFIRMED, monitoring.status());
	}

	@Test
	void registeringSameTransactionIsIdempotent() {
		PaymentMonitoring monitoring = PaymentMonitoring.awaitingPayment(paymentRequest, 3)
				.registerTransaction("SIM-TX-123");

		assertEquals(monitoring, monitoring.registerTransaction("SIM-TX-123"));
	}

	@Test
	void rejectsDifferentTransactionForSamePayment() {
		PaymentMonitoring monitoring = PaymentMonitoring.awaitingPayment(paymentRequest, 3)
				.registerTransaction("SIM-TX-123");

		assertThrows(PaymentStateConflictException.class,
				() -> monitoring.registerTransaction("SIM-TX-456"));
	}

	@Test
	void rejectsConfirmationsBeforeTransactionIsDetected() {
		PaymentMonitoring monitoring = PaymentMonitoring.awaitingPayment(paymentRequest, 3);

		assertThrows(PaymentStateConflictException.class, () -> monitoring.updateConfirmations(1));
	}
}
