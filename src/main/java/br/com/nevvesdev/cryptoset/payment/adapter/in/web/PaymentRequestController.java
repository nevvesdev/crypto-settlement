package br.com.nevvesdev.cryptoset.payment.adapter.in.web;

import br.com.nevvesdev.cryptoset.payment.application.port.in.CreatePaymentRequestCommand;
import br.com.nevvesdev.cryptoset.payment.application.port.in.CreatePaymentRequestUseCase;
import br.com.nevvesdev.cryptoset.payment.application.port.in.GetPaymentMonitoringUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payment-requests")
public class PaymentRequestController {

	private final CreatePaymentRequestUseCase createPaymentRequest;
	private final GetPaymentMonitoringUseCase getPaymentMonitoring;

	public PaymentRequestController(
			CreatePaymentRequestUseCase createPaymentRequest,
			GetPaymentMonitoringUseCase getPaymentMonitoring
	) {
		this.createPaymentRequest = createPaymentRequest;
		this.getPaymentMonitoring = getPaymentMonitoring;
	}

	@PostMapping
	public ResponseEntity<PaymentInstructionResponse> create(
			@Valid @RequestBody CreatePaymentRequestHttpRequest request
	) {
		PaymentInstructionResponse response = PaymentInstructionResponse.from(
				createPaymentRequest.create(new CreatePaymentRequestCommand(request.amountBrl()))
		);
		return ResponseEntity.ok(response);
	}

	@GetMapping("/{paymentRequestId}")
	public PaymentMonitoringResponse get(@PathVariable UUID paymentRequestId) {
		return PaymentMonitoringResponse.from(getPaymentMonitoring.get(paymentRequestId));
	}
}
