package br.com.nevvesdev.cryptoset.payment.application.port.in;

import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoring;

public interface UpdateSimulatedConfirmationsUseCase {

	PaymentMonitoring update(UpdateSimulatedConfirmationsCommand command);
}
