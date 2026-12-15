package br.com.nevvesdev.cryptoset.reconciliation.application.port.in;

import br.com.nevvesdev.cryptoset.reconciliation.domain.ReconciliationReport;

public interface ReconcilePaymentsUseCase {

	ReconciliationReport reconcile();
}
