package br.com.nevvesdev.cryptoset.payment.adapter.in.web;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreatePaymentRequestHttpRequest(
		@NotNull
		@DecimalMin("0.01")
		@Digits(integer = 12, fraction = 2)
		BigDecimal amountBrl
) {
}
