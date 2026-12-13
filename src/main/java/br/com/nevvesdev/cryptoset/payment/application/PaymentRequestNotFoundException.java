package br.com.nevvesdev.cryptoset.payment.application;

import java.util.UUID;

public class PaymentRequestNotFoundException extends RuntimeException {

	public PaymentRequestNotFoundException(UUID paymentRequestId) {
		super("A cobrança '" + paymentRequestId + "' não foi encontrada.");
	}
}
