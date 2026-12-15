package br.com.nevvesdev.cryptoset.payment.application.port.out;

import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoring;

public interface PaymentSettlementRecorder {

	void record(PaymentMonitoring paymentMonitoring);
}
