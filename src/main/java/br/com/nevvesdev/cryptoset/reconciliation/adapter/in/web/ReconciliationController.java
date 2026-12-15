package br.com.nevvesdev.cryptoset.reconciliation.adapter.in.web;

import br.com.nevvesdev.cryptoset.reconciliation.application.port.in.ReconcilePaymentsUseCase;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reconciliations")
public class ReconciliationController {

	private final ReconcilePaymentsUseCase reconcilePayments;

	public ReconciliationController(ReconcilePaymentsUseCase reconcilePayments) {
		this.reconcilePayments = reconcilePayments;
	}

	@PostMapping
	public ReconciliationResponse reconcile() {
		return ReconciliationResponse.from(reconcilePayments.reconcile());
	}
}
