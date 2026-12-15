package br.com.nevvesdev.cryptoset.reconciliation.application;

import br.com.nevvesdev.cryptoset.reconciliation.application.port.out.ObservedPaymentStatus;
import br.com.nevvesdev.cryptoset.reconciliation.application.port.out.PaymentSnapshot;
import br.com.nevvesdev.cryptoset.reconciliation.application.port.out.SettlementSnapshot;
import br.com.nevvesdev.cryptoset.reconciliation.domain.ReconciliationStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReconcilePaymentsServiceTest {

	private static final Instant NOW = Instant.parse("2026-12-15T12:00:00Z");
	private static final UUID PAYMENT_ID = UUID.fromString("7e5e9df7-03f2-4d86-b1e9-100ac3f979ec");
	private static final UUID SETTLEMENT_ID = UUID.fromString("bc73e598-cf41-4b9e-b044-a76183924a21");

	@Test
	void classifiesPaymentsAndOrphanSettlementsAndReturnsCounts() {
		var payments = List.of(
				payment("00000000-0000-0000-0000-000000000001",
						ObservedPaymentStatus.AWAITING_PAYMENT, null, null, 0),
				payment("00000000-0000-0000-0000-000000000002",
						ObservedPaymentStatus.CONFIRMING, "SIM-TX-2", "0.00100000", 2),
				payment("00000000-0000-0000-0000-000000000003",
						ObservedPaymentStatus.CONFIRMED, "SIM-TX-3", "0.00099999", 3),
				payment(PAYMENT_ID.toString(),
						ObservedPaymentStatus.CONFIRMED, "SIM-TX-4", "0.00100000", 3),
				payment("00000000-0000-0000-0000-000000000005",
						ObservedPaymentStatus.CONFIRMED, "SIM-TX-5", "0.00100000", 3)
		);
		var settlements = List.of(
				settlement(PAYMENT_ID, SETTLEMENT_ID, "SIM-TX-4", "0.00100000", "350.00"),
				settlement(
						UUID.fromString("00000000-0000-0000-0000-000000000099"),
						UUID.fromString("00000000-0000-0000-0000-000000000098"),
						"SIM-TX-ORPHAN",
						"0.00100000",
						"350.00"
				)
		);
		var service = new ReconcilePaymentsService(
				() -> payments,
				() -> settlements,
				Clock.fixed(NOW, ZoneOffset.UTC)
		);

		var report = service.reconcile();

		assertEquals(NOW, report.generatedAt());
		assertEquals(5, report.paymentCount());
		assertEquals(2, report.settlementCount());
		assertEquals(6, report.items().size());
		assertEquals(1L, report.countsByStatus().get(ReconciliationStatus.PAYMENT_PENDING));
		assertEquals(1L, report.countsByStatus().get(ReconciliationStatus.CONFIRMATIONS_PENDING));
		assertEquals(1L, report.countsByStatus().get(ReconciliationStatus.AMOUNT_MISMATCH));
		assertEquals(1L, report.countsByStatus().get(ReconciliationStatus.SETTLEMENT_MISSING));
		assertEquals(1L, report.countsByStatus().get(ReconciliationStatus.RECONCILED));
		assertEquals(1L, report.countsByStatus().get(ReconciliationStatus.ORPHAN_SETTLEMENT));
	}

	@Test
	void classifiesSettlementMismatch() {
		var payment = payment(
				PAYMENT_ID.toString(),
				ObservedPaymentStatus.CONFIRMED,
				"SIM-TX-4",
				"0.00100000",
				3
		);
		var settlement = settlement(PAYMENT_ID, SETTLEMENT_ID, "SIM-TX-OTHER", "0.00100000", "350.00");
		var service = new ReconcilePaymentsService(
				() -> List.of(payment),
				() -> List.of(settlement),
				Clock.fixed(NOW, ZoneOffset.UTC)
		);

		var report = service.reconcile();

		assertEquals(ReconciliationStatus.SETTLEMENT_MISMATCH, report.items().getFirst().status());
	}

	@Test
	void reportsSettlementCreatedBeforePaymentConfirmationAsMismatch() {
		var payment = payment(
				PAYMENT_ID.toString(),
				ObservedPaymentStatus.CONFIRMING,
				"SIM-TX-4",
				"0.00100000",
				2
		);
		var settlement = settlement(PAYMENT_ID, SETTLEMENT_ID, "SIM-TX-4", "0.00100000", "350.00");
		var service = new ReconcilePaymentsService(
				() -> List.of(payment),
				() -> List.of(settlement),
				Clock.fixed(NOW, ZoneOffset.UTC)
		);

		assertEquals(
				ReconciliationStatus.SETTLEMENT_MISMATCH,
				service.reconcile().items().getFirst().status()
		);
	}

	@Test
	void emptySourcesReturnZeroCountsForEveryStatus() {
		var service = new ReconcilePaymentsService(
				List::of,
				List::of,
				Clock.fixed(NOW, ZoneOffset.UTC)
		);

		var report = service.reconcile();

		assertEquals(0, report.paymentCount());
		assertEquals(0, report.settlementCount());
		assertEquals(0, report.items().size());
		assertEquals(ReconciliationStatus.values().length, report.countsByStatus().size());
		assertEquals(0L, report.countsByStatus().get(ReconciliationStatus.RECONCILED));
	}

	private PaymentSnapshot payment(
			String paymentId,
			ObservedPaymentStatus status,
			String transactionReference,
			String receivedAmount,
			int confirmations
	) {
		return new PaymentSnapshot(
				UUID.fromString(paymentId),
				status,
				transactionReference,
				new BigDecimal("0.00100000"),
				receivedAmount == null ? null : new BigDecimal(receivedAmount),
				new BigDecimal("350000.00"),
				NOW,
				confirmations,
				3
		);
	}

	private SettlementSnapshot settlement(
			UUID paymentId,
			UUID settlementId,
			String transactionReference,
			String bitcoinAmount,
			String amountBrl
	) {
		return new SettlementSnapshot(
				settlementId,
				paymentId,
				transactionReference,
				new BigDecimal(bitcoinAmount),
				new BigDecimal("350000.00"),
				NOW,
				new BigDecimal(amountBrl)
		);
	}
}
