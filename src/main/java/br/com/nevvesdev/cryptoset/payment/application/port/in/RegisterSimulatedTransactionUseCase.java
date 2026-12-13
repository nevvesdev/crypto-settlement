package br.com.nevvesdev.cryptoset.payment.application.port.in;

import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoring;

public interface RegisterSimulatedTransactionUseCase {

	PaymentMonitoring register(RegisterSimulatedTransactionCommand command);
}
