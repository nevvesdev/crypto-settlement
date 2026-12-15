package br.com.nevvesdev.cryptoset.payment.adapter.out.persistence;

import br.com.nevvesdev.cryptoset.payment.application.port.out.PaymentMonitoringRepository;
import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoring;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.UnaryOperator;

@Repository
public class InMemoryPaymentMonitoringRepository implements PaymentMonitoringRepository {

	private final Map<UUID, PaymentMonitoring> payments = new HashMap<>();

	@Override
	public synchronized void save(PaymentMonitoring paymentMonitoring) {
		UUID paymentRequestId = paymentMonitoring.paymentRequest().id();
		if (payments.putIfAbsent(paymentRequestId, paymentMonitoring) != null) {
			throw new IllegalStateException("A cobrança já existe no repositório em memória.");
		}
	}

	@Override
	public synchronized Optional<PaymentMonitoring> findByPaymentRequestId(UUID paymentRequestId) {
		return Optional.ofNullable(payments.get(paymentRequestId));
	}

	@Override
	public synchronized java.util.List<PaymentMonitoring> findAll() {
		return java.util.List.copyOf(payments.values());
	}

	@Override
	public synchronized Optional<PaymentMonitoring> update(
			UUID paymentRequestId,
			UnaryOperator<PaymentMonitoring> update
	) {
		PaymentMonitoring current = payments.get(paymentRequestId);
		if (current == null) {
			return Optional.empty();
		}
		PaymentMonitoring updated = update.apply(current);
		payments.put(paymentRequestId, updated);
		return Optional.of(updated);
	}
}
