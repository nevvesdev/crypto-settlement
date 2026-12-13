package br.com.nevvesdev.cryptoset.payment.adapter.in.web;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record SimulatedConfirmationsRequest(
		@Min(0)
		@Max(100_000)
		int confirmations
) {
}
