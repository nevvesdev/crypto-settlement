package br.com.nevvesdev.cryptoset.payment.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record SimulatedTransactionRequest(
		@NotBlank
		@Pattern(regexp = "^SIM-TX-[A-Za-z0-9-]{1,64}$")
		String transactionReference,
		@NotNull
		@DecimalMin("0.00000001")
		@Digits(integer = 10, fraction = 8)
		BigDecimal amountBtc
) {
}
