package br.com.nevvesdev.cryptoset.payment.application.port.out;

public enum PaymentMonitoringState {
	AWAITING_PAYMENT,
	TRANSACTION_DETECTED,
	CONFIRMING,
	CONFIRMED
}
