package br.com.nevvesdev.cryptoset.payment.adapter.out.settlement;

import br.com.nevvesdev.cryptoset.payment.application.port.out.PaymentSettlementRecorder;
import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoring;
import br.com.nevvesdev.cryptoset.settlement.application.port.in.RecordSettlementCommand;
import br.com.nevvesdev.cryptoset.settlement.application.port.in.RecordSettlementUseCase;
import org.springframework.stereotype.Component;

import java.time.Clock;

@Component
public class PaymentSettlementAdapter implements PaymentSettlementRecorder {

	private final RecordSettlementUseCase recordSettlement;
	private final Clock clock;

	public PaymentSettlementAdapter(RecordSettlementUseCase recordSettlement, Clock clock) {
		this.recordSettlement = recordSettlement;
		this.clock = clock;
	}

	@Override
	public void record(PaymentMonitoring paymentMonitoring) {
		if (!paymentMonitoring.receivedAmountMatchesInstruction()) {
			throw new IllegalArgumentException("Só pagamentos correspondentes podem ser liquidados.");
		}

		var paymentRequest = paymentMonitoring.paymentRequest();
		recordSettlement.record(new RecordSettlementCommand(
				paymentRequest.id(),
				paymentMonitoring.transactionReference(),
				paymentRequest.bitcoinAmount().value(),
				paymentMonitoring.receivedAmount().value(),
				paymentMonitoring.confirmations(),
				paymentMonitoring.requiredConfirmations(),
				paymentRequest.exchangeRate().brlPerBtc(),
				paymentRequest.exchangeRate().capturedAt(),
				clock.instant()
		));
	}
}
