package br.com.nevvesdev.cryptoset.payment.domain;

public enum PaymentMonitoringStatus {
	AWAITING_PAYMENT,
	TRANSACTION_DETECTED,
	CONFIRMING,
	CONFIRMED
}
