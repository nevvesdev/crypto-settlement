package br.com.nevvesdev.cryptoset.payment.application.port.in;

import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoring;

import java.util.UUID;

public interface GetPaymentMonitoringUseCase {

	PaymentMonitoring get(UUID paymentRequestId);
}
