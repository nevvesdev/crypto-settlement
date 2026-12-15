package br.com.nevvesdev.cryptoset.payment.application;

import br.com.nevvesdev.cryptoset.payment.application.port.in.UpdateSimulatedConfirmationsCommand;
import br.com.nevvesdev.cryptoset.payment.application.port.in.UpdateSimulatedConfirmationsUseCase;
import br.com.nevvesdev.cryptoset.payment.application.port.out.PaymentMonitoringRepository;
import br.com.nevvesdev.cryptoset.payment.application.port.out.PaymentSettlementRecorder;
import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoring;
import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoringStatus;

import java.util.Objects;

public class UpdateSimulatedConfirmationsService implements UpdateSimulatedConfirmationsUseCase {

	private final PaymentMonitoringRepository repository;
	private final PaymentSettlementRecorder settlementRecorder;

	public UpdateSimulatedConfirmationsService(
			PaymentMonitoringRepository repository,
			PaymentSettlementRecorder settlementRecorder
	) {
		this.repository = Objects.requireNonNull(repository);
		this.settlementRecorder = Objects.requireNonNull(settlementRecorder);
	}

	@Override
	public PaymentMonitoring update(UpdateSimulatedConfirmationsCommand command) {
		Objects.requireNonNull(command, "O comando de atualização de confirmações é obrigatório.");
		PaymentMonitoring paymentMonitoring = repository.update(
						command.paymentRequestId(),
						payment -> payment.updateConfirmations(command.confirmations())
				)
				.orElseThrow(() -> new PaymentRequestNotFoundException(command.paymentRequestId()));
		if (paymentMonitoring.status() == PaymentMonitoringStatus.CONFIRMED
				&& paymentMonitoring.receivedAmountMatchesInstruction()) {
			settlementRecorder.record(paymentMonitoring);
		}
		return paymentMonitoring;
	}
}
