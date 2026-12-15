package br.com.nevvesdev.cryptoset.payment.adapter.out.query;

import br.com.nevvesdev.cryptoset.payment.application.port.out.PaymentMonitoringQuery;
import br.com.nevvesdev.cryptoset.payment.application.port.out.PaymentMonitoringRecord;
import br.com.nevvesdev.cryptoset.payment.application.port.out.PaymentMonitoringRepository;
import br.com.nevvesdev.cryptoset.payment.application.port.out.PaymentMonitoringState;
import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoring;
import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoringStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PaymentMonitoringQueryAdapter implements PaymentMonitoringQuery {

	private final PaymentMonitoringRepository repository;

	public PaymentMonitoringQueryAdapter(PaymentMonitoringRepository repository) {
		this.repository = repository;
	}

	@Override
	public List<PaymentMonitoringRecord> findAll() {
		return repository.findAll().stream()
				.map(this::toRecord)
				.toList();
	}

	private PaymentMonitoringRecord toRecord(PaymentMonitoring monitoring) {
		var request = monitoring.paymentRequest();
		return new PaymentMonitoringRecord(
				request.id(),
				mapStatus(monitoring.status()),
				monitoring.transactionReference(),
				request.bitcoinAmount().value(),
				monitoring.receivedAmount() == null ? null : monitoring.receivedAmount().value(),
				request.exchangeRate().brlPerBtc(),
				request.exchangeRate().capturedAt(),
				monitoring.confirmations(),
				monitoring.requiredConfirmations()
		);
	}

	private PaymentMonitoringState mapStatus(PaymentMonitoringStatus status) {
		return switch (status) {
			case AWAITING_PAYMENT -> PaymentMonitoringState.AWAITING_PAYMENT;
			case TRANSACTION_DETECTED -> PaymentMonitoringState.TRANSACTION_DETECTED;
			case CONFIRMING -> PaymentMonitoringState.CONFIRMING;
			case CONFIRMED -> PaymentMonitoringState.CONFIRMED;
		};
	}
}
