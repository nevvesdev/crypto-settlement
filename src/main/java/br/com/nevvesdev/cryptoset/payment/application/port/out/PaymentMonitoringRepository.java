package br.com.nevvesdev.cryptoset.payment.application.port.out;

import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoring;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.UnaryOperator;

public interface PaymentMonitoringRepository {

	void save(PaymentMonitoring paymentMonitoring);

	Optional<PaymentMonitoring> findByPaymentRequestId(UUID paymentRequestId);

	List<PaymentMonitoring> findAll();

	Optional<PaymentMonitoring> update(
			UUID paymentRequestId,
			UnaryOperator<PaymentMonitoring> update
	);
}
