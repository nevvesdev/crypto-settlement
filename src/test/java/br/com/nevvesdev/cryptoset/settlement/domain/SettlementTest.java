package br.com.nevvesdev.cryptoset.settlement.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SettlementTest {

	private static final Instant QUOTE_TIME = Instant.parse("2026-12-13T12:00:00Z");
	private static final Instant SETTLEMENT_TIME = Instant.parse("2026-12-13T12:05:00Z");

	@Test
	void convertsReceivedBitcoinUsingLockedQuoteAndRoundsHalfUpToCents() {
		Settlement settlement = Settlement.create(
				UUID.randomUUID(),
				"SIM-TX-123",
				new BigDecimal("0.00016667"),
				new BigDecimal("3000000.00"),
				QUOTE_TIME,
				SETTLEMENT_TIME
		);

		assertEquals(new BigDecimal("500.01"), settlement.amountBrl());
		assertEquals(new BigDecimal("3000000.00"), settlement.exchangeRateBrlPerBtc());
		assertEquals(QUOTE_TIME, settlement.quoteCapturedAt());
		assertEquals(SETTLEMENT_TIME, settlement.settledAt());
	}

	@Test
	void rejectsSettlementAmountThatDoesNotMatchRecordedBitcoinAndRate() {
		assertThrows(IllegalArgumentException.class, () -> new Settlement(
				UUID.randomUUID(),
				UUID.randomUUID(),
				"SIM-TX-123",
				new BigDecimal("0.00016667"),
				new BigDecimal("3000000.00"),
				QUOTE_TIME,
				new BigDecimal("500.00"),
				SETTLEMENT_TIME
		));
	}

	@Test
	void roundsHalfACentUp() {
		Settlement settlement = Settlement.create(
				UUID.randomUUID(),
				"SIM-TX-123",
				new BigDecimal("0.00000001"),
				new BigDecimal("500000.00"),
				QUOTE_TIME,
				SETTLEMENT_TIME
		);

		assertEquals(new BigDecimal("0.01"), settlement.amountBrl());
	}
}
