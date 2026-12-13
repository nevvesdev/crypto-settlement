package br.com.nevvesdev.cryptoset.payment.application;

import br.com.nevvesdev.cryptoset.payment.application.port.in.UpdateSimulatedConfirmationsCommand;
import br.com.nevvesdev.cryptoset.payment.application.port.in.UpdateSimulatedConfirmationsUseCase;
import br.com.nevvesdev.cryptoset.payment.application.port.out.PaymentMonitoringRepository;
import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoring;

import java.util.Objects;

public class UpdateSimulatedConfirmationsService implements UpdateSimulatedConfirmationsUseCase {

	private final PaymentMonitoringRepository repository;

	public UpdateSimulatedConfirmationsService(PaymentMonitoringRepository repository) {
		this.repository = Objects.requireNonNull(repository);
	}

	@Override
	public PaymentMonitoring update(UpdateSimulatedConfirmationsCommand command) {
		Objects.requireNonNull(command, "O comando de atualização de confirmações é obrigatório.");
		return repository.update(
						command.paymentRequestId(),
						payment -> payment.updateConfirmations(command.confirmations())
				)
				.orElseThrow(() -> new PaymentRequestNotFoundException(command.paymentRequestId()));
	}
}
