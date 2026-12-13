package br.com.nevvesdev.cryptoset.payment.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BrazilianRealAmountTest {

	@Test
	void keepsTwoDecimalPlaces() {
		BrazilianRealAmount amount = new BrazilianRealAmount(new BigDecimal("500"));

		assertEquals(new BigDecimal("500.00"), amount.value());
	}

	@Test
	void rejectsZeroOrNegativeAmounts() {
		assertThrows(IllegalArgumentException.class,
				() -> new BrazilianRealAmount(new BigDecimal("0.00")));
		assertThrows(IllegalArgumentException.class,
				() -> new BrazilianRealAmount(new BigDecimal("-1.00")));
	}

	@Test
	void rejectsAmountsWithMoreThanTwoNonZeroDecimalPlaces() {
		assertThrows(IllegalArgumentException.class,
				() -> new BrazilianRealAmount(new BigDecimal("1.001")));
	}
}
