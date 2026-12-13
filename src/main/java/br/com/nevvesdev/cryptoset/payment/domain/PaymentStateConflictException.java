package br.com.nevvesdev.cryptoset.payment.domain;

public class PaymentStateConflictException extends RuntimeException {

	public PaymentStateConflictException(String message) {
		super(message);
	}
}
