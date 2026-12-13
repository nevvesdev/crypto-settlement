package br.com.nevvesdev.cryptoset.payment.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record BitcoinAmount(BigDecimal value) {

	public static final int DECIMAL_PLACES = 8;

	public BitcoinAmount {
		Objects.requireNonNull(value, "O valor em BTC é obrigatório.");
		value = value.setScale(DECIMAL_PLACES, RoundingMode.UNNECESSARY);
		if (value.signum() <= 0) {
			throw new IllegalArgumentException("O valor em BTC deve ser maior que zero.");
		}
	}

	public static BitcoinAmount from(BrazilianRealAmount amount, BtcBrlExchangeRate exchangeRate) {
		Objects.requireNonNull(amount, "A cobrança é obrigatória.");
		Objects.requireNonNull(exchangeRate, "A cotação é obrigatória.");

		BigDecimal btcValue = amount.value()
				.divide(exchangeRate.brlPerBtc(), DECIMAL_PLACES, RoundingMode.HALF_UP);
		if (btcValue.signum() == 0) {
			throw new AmountBelowBitcoinPrecisionException();
		}
		return new BitcoinAmount(btcValue);
	}
}
