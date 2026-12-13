package br.com.nevvesdev.cryptoset.payment.application;

import br.com.nevvesdev.cryptoset.payment.application.port.in.RegisterSimulatedTransactionCommand;
import br.com.nevvesdev.cryptoset.payment.application.port.in.RegisterSimulatedTransactionUseCase;
import br.com.nevvesdev.cryptoset.payment.application.port.out.PaymentMonitoringRepository;
import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoring;

import java.util.Objects;

public class RegisterSimulatedTransactionService implements RegisterSimulatedTransactionUseCase {

	private final PaymentMonitoringRepository repository;

	public RegisterSimulatedTransactionService(PaymentMonitoringRepository repository) {
		this.repository = Objects.requireNonNull(repository);
	}

	@Override
	public PaymentMonitoring register(RegisterSimulatedTransactionCommand command) {
		Objects.requireNonNull(command, "O comando de registro de transação é obrigatório.");
		return repository.update(
						command.paymentRequestId(),
						payment -> payment.registerTransaction(command.transactionReference())
				)
				.orElseThrow(() -> new PaymentRequestNotFoundException(command.paymentRequestId()));
	}
}
