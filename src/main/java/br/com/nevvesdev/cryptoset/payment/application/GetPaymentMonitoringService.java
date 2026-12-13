package br.com.nevvesdev.cryptoset.payment.application;

import br.com.nevvesdev.cryptoset.payment.application.port.in.GetPaymentMonitoringUseCase;
import br.com.nevvesdev.cryptoset.payment.application.port.out.PaymentMonitoringRepository;
import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoring;

import java.util.Objects;
import java.util.UUID;

public class GetPaymentMonitoringService implements GetPaymentMonitoringUseCase {

	private final PaymentMonitoringRepository repository;

	public GetPaymentMonitoringService(PaymentMonitoringRepository repository) {
		this.repository = Objects.requireNonNull(repository);
	}

	@Override
	public PaymentMonitoring get(UUID paymentRequestId) {
		return repository.findByPaymentRequestId(paymentRequestId)
				.orElseThrow(() -> new PaymentRequestNotFoundException(paymentRequestId));
	}
}
