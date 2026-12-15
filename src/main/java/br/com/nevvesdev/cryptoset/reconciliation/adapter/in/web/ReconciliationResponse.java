package br.com.nevvesdev.cryptoset.reconciliation.adapter.in.web;

import br.com.nevvesdev.cryptoset.reconciliation.domain.PaymentReconciliationItem;
import br.com.nevvesdev.cryptoset.reconciliation.domain.ReconciliationReport;
import br.com.nevvesdev.cryptoset.reconciliation.domain.ReconciliationStatus;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record ReconciliationResponse(
		Instant generatedAt,
		int paymentCount,
		int settlementCount,
		int itemCount,
		Map<ReconciliationStatus, Long> countsByStatus,
		List<PaymentReconciliationItem> items
) {

	public static ReconciliationResponse from(ReconciliationReport report) {
		return new ReconciliationResponse(
				report.generatedAt(),
				report.paymentCount(),
				report.settlementCount(),
				report.items().size(),
				report.countsByStatus(),
				report.items()
		);
	}
}
