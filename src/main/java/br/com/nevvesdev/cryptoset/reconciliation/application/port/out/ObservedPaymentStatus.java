package br.com.nevvesdev.cryptoset.reconciliation.application.port.out;

public enum ObservedPaymentStatus {
	AWAITING_PAYMENT,
	TRANSACTION_DETECTED,
	CONFIRMING,
	CONFIRMED
}
