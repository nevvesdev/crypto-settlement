package br.com.nevvesdev.cryptoset.payment.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record SimulatedTransactionRequest(
		@NotBlank
		@Pattern(regexp = "^SIM-TX-[A-Za-z0-9-]{1,64}$")
		String transactionReference
) {
}
