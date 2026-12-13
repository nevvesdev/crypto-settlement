package br.com.nevvesdev.cryptoset.payment.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BitcoinAmountTest {

	private static final Instant QUOTE_TIME = Instant.parse("2026-12-13T12:00:00Z");

	@Test
	void roundsToEightPlacesUsingHalfUp() {
		BitcoinAmount amount = BitcoinAmount.from(
				new BrazilianRealAmount(new BigDecimal("1.00")),
				new BtcBrlExchangeRate(new BigDecimal("6.00"), QUOTE_TIME)
		);

		assertEquals(new BigDecimal("0.16666667"), amount.value());
	}

	@Test
	void roundsHalfASatoshiUpToOneSatoshi() {
		BitcoinAmount amount = BitcoinAmount.from(
				new BrazilianRealAmount(new BigDecimal("0.01")),
				new BtcBrlExchangeRate(new BigDecimal("2000000.00"), QUOTE_TIME)
		);

		assertEquals(new BigDecimal("0.00000001"), amount.value());
	}

	@Test
	void rejectsAmountsBelowOneSatoshiAfterRounding() {
		assertThrows(AmountBelowBitcoinPrecisionException.class, () -> BitcoinAmount.from(
				new BrazilianRealAmount(new BigDecimal("0.01")),
				new BtcBrlExchangeRate(new BigDecimal("3000000.00"), QUOTE_TIME)
		));
	}
}
