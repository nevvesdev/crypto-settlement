package br.com.nevvesdev.cryptoset.reconciliation.domain;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public record PaymentReconciliationItem(
		UUID paymentRequestId,
		UUID settlementId,
		String transactionReference,
		ReconciliationStatus status,
		BigDecimal instructedAmountBtc,
		BigDecimal receivedAmountBtc,
		BigDecimal expectedAmountBrl,
		BigDecimal settledAmountBrl,
		int confirmations,
		int requiredConfirmations,
		String detail
) {

	public PaymentReconciliationItem {
		Objects.requireNonNull(status, "O resultado da reconciliação é obrigatório.");
		if (detail == null || detail.isBlank()) {
			throw new IllegalArgumentException("O detalhe da reconciliação é obrigatório.");
		}
		if (paymentRequestId == null && status != ReconciliationStatus.ORPHAN_SETTLEMENT) {
			throw new IllegalArgumentException("Somente uma liquidação órfã pode não ter cobrança.");
		}
		if (paymentRequestId != null && status == ReconciliationStatus.ORPHAN_SETTLEMENT) {
			throw new IllegalArgumentException("Uma liquidação órfã não pode ter cobrança associada.");
		}
	}
}
