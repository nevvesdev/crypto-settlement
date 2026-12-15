package br.com.nevvesdev.cryptoset.payment.application.port.out;

import java.util.List;

public interface PaymentMonitoringQuery {

	List<PaymentMonitoringRecord> findAll();
}
