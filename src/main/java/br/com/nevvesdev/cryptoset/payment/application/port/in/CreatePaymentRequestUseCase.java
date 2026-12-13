package br.com.nevvesdev.cryptoset.payment.application.port.in;

import br.com.nevvesdev.cryptoset.payment.domain.PaymentRequest;

public interface CreatePaymentRequestUseCase {

	PaymentRequest create(CreatePaymentRequestCommand command);
}
