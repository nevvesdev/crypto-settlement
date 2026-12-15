package br.com.nevvesdev.cryptoset.reconciliation.domain;

public enum ReconciliationStatus {
	PAYMENT_PENDING,
	CONFIRMATIONS_PENDING,
	AMOUNT_MISMATCH,
	SETTLEMENT_MISSING,
	SETTLEMENT_MISMATCH,
	RECONCILED,
	ORPHAN_SETTLEMENT
}
