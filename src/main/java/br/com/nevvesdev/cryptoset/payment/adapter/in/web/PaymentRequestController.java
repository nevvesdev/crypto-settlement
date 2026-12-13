package br.com.nevvesdev.cryptoset.payment.adapter.in.web;

import br.com.nevvesdev.cryptoset.payment.application.port.in.CreatePaymentRequestCommand;
import br.com.nevvesdev.cryptoset.payment.application.port.in.CreatePaymentRequestUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/payment-requests")
public class PaymentRequestController {

	private final CreatePaymentRequestUseCase createPaymentRequest;

	public PaymentRequestController(CreatePaymentRequestUseCase createPaymentRequest) {
		this.createPaymentRequest = createPaymentRequest;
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
}
