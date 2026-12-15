package br.com.nevvesdev.cryptoset.payment.adapter.in.web;

import br.com.nevvesdev.cryptoset.payment.application.port.in.RegisterSimulatedTransactionCommand;
import br.com.nevvesdev.cryptoset.payment.application.port.in.RegisterSimulatedTransactionUseCase;
import br.com.nevvesdev.cryptoset.payment.application.port.in.UpdateSimulatedConfirmationsCommand;
import br.com.nevvesdev.cryptoset.payment.application.port.in.UpdateSimulatedConfirmationsUseCase;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/simulations/payment-requests")
@ConditionalOnProperty(
		name = "crypto-settlement.simulation.transactions-enabled",
		havingValue = "true"
)
public class SimulatedBlockchainController {

	private final RegisterSimulatedTransactionUseCase registerTransaction;
	private final UpdateSimulatedConfirmationsUseCase updateConfirmations;

	public SimulatedBlockchainController(
			RegisterSimulatedTransactionUseCase registerTransaction,
			UpdateSimulatedConfirmationsUseCase updateConfirmations
	) {
		this.registerTransaction = registerTransaction;
		this.updateConfirmations = updateConfirmations;
	}

	@PostMapping("/{paymentRequestId}/transactions")
	public PaymentMonitoringResponse registerTransaction(
			@PathVariable UUID paymentRequestId,
			@Valid @RequestBody SimulatedTransactionRequest request
	) {
		return PaymentMonitoringResponse.from(registerTransaction.register(
				new RegisterSimulatedTransactionCommand(
						paymentRequestId,
						request.transactionReference(),
						request.amountBtc()
				)
		));
	}

	@PutMapping("/{paymentRequestId}/confirmations")
	public PaymentMonitoringResponse updateConfirmations(
			@PathVariable UUID paymentRequestId,
			@Valid @RequestBody SimulatedConfirmationsRequest request
	) {
		return PaymentMonitoringResponse.from(updateConfirmations.update(
				new UpdateSimulatedConfirmationsCommand(paymentRequestId, request.confirmations())
		));
	}
}
