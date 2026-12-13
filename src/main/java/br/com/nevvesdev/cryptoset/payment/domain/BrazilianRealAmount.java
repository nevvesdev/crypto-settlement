package br.com.nevvesdev.cryptoset.payment.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record BrazilianRealAmount(BigDecimal value) {

	public BrazilianRealAmount {
		Objects.requireNonNull(value, "O valor em BRL é obrigatório.");
		try {
			value = value.setScale(2, RoundingMode.UNNECESSARY);
		} catch (ArithmeticException exception) {
			throw new IllegalArgumentException("O valor em BRL deve ter no máximo duas casas decimais.", exception);
		}
		if (value.signum() <= 0) {
			throw new IllegalArgumentException("O valor em BRL deve ser maior que zero.");
		}
	}
}
