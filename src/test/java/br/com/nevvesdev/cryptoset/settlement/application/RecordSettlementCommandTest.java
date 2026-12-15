package br.com.nevvesdev.cryptoset.settlement.application;

import br.com.nevvesdev.cryptoset.settlement.application.port.in.RecordSettlementCommand;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

class RecordSettlementCommandTest {

	private final UUID paymentRequestId = UUID.randomUUID();
	private final Instant quoteCapturedAt = Instant.parse("2026-12-13T12:00:00Z");
	private final Instant settledAt = Instant.parse("2026-12-13T12:05:00Z");

	@Test
	void requiresMinimumConfirmations() {
		assertThrows(IllegalArgumentException.class, () -> new RecordSettlementCommand(
				paymentRequestId,
				"SIM-TX-123",
				new BigDecimal("0.00100000"),
				new BigDecimal("0.00100000"),
				2,
				3,
				new BigDecimal("350000.00"),
				quoteCapturedAt,
				settledAt
		));
	}

	@Test
	void requiresExactReceivedAmount() {
		assertThrows(IllegalArgumentException.class, () -> new RecordSettlementCommand(
				paymentRequestId,
				"SIM-TX-123",
				new BigDecimal("0.00100000"),
				new BigDecimal("0.00099999"),
				3,
				3,
				new BigDecimal("350000.00"),
				quoteCapturedAt,
				settledAt
		));
	}
}
