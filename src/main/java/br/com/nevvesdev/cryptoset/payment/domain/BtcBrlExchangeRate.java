package br.com.nevvesdev.cryptoset.payment.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public record BtcBrlExchangeRate(BigDecimal brlPerBtc, Instant capturedAt) {

	public BtcBrlExchangeRate {
		Objects.requireNonNull(brlPerBtc, "A cotação BTC/BRL é obrigatória.");
		Objects.requireNonNull(capturedAt, "O instante da cotação é obrigatório.");
		if (brlPerBtc.signum() <= 0) {
			throw new IllegalArgumentException("A cotação BTC/BRL deve ser maior que zero.");
		}
	}
}
