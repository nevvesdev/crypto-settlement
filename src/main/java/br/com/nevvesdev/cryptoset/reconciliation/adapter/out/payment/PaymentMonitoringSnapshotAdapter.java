package br.com.nevvesdev.cryptoset.reconciliation.adapter.out.payment;

import br.com.nevvesdev.cryptoset.payment.application.port.out.PaymentMonitoringQuery;
import br.com.nevvesdev.cryptoset.payment.application.port.out.PaymentMonitoringRecord;
import br.com.nevvesdev.cryptoset.payment.application.port.out.PaymentMonitoringState;
import br.com.nevvesdev.cryptoset.reconciliation.application.port.out.ObservedPaymentStatus;
import br.com.nevvesdev.cryptoset.reconciliation.application.port.out.PaymentSnapshot;
import br.com.nevvesdev.cryptoset.reconciliation.application.port.out.PaymentSnapshotProvider;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PaymentMonitoringSnapshotAdapter implements PaymentSnapshotProvider {

	private final PaymentMonitoringQuery query;

	public PaymentMonitoringSnapshotAdapter(PaymentMonitoringQuery query) {
		this.query = query;
	}

	@Override
	public List<PaymentSnapshot> findAll() {
		return query.findAll().stream()
				.map(this::toSnapshot)
				.toList();
	}

	private PaymentSnapshot toSnapshot(PaymentMonitoringRecord paymentMonitoring) {
		return new PaymentSnapshot(
				paymentMonitoring.paymentRequestId(),
				mapStatus(paymentMonitoring.status()),
				paymentMonitoring.transactionReference(),
				paymentMonitoring.instructedAmountBtc(),
				paymentMonitoring.receivedAmountBtc(),
				paymentMonitoring.exchangeRateBrlPerBtc(),
				paymentMonitoring.quoteCapturedAt(),
				paymentMonitoring.confirmations(),
				paymentMonitoring.requiredConfirmations()
		);
	}

	private ObservedPaymentStatus mapStatus(PaymentMonitoringState status) {
		return switch (status) {
			case AWAITING_PAYMENT -> ObservedPaymentStatus.AWAITING_PAYMENT;
			case TRANSACTION_DETECTED -> ObservedPaymentStatus.TRANSACTION_DETECTED;
			case CONFIRMING -> ObservedPaymentStatus.CONFIRMING;
			case CONFIRMED -> ObservedPaymentStatus.CONFIRMED;
		};
	}
}
