package br.com.nevvesdev.cryptoset.settlement.adapter.in.web;

import br.com.nevvesdev.cryptoset.settlement.application.port.in.GetSettlementUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payment-requests/{paymentRequestId}/settlement")
public class SettlementController {

	private final GetSettlementUseCase getSettlement;

	public SettlementController(GetSettlementUseCase getSettlement) {
		this.getSettlement = getSettlement;
	}

	@GetMapping
	public SettlementResponse get(@PathVariable UUID paymentRequestId) {
		return SettlementResponse.from(getSettlement.getByPaymentRequestId(paymentRequestId));
	}
}
