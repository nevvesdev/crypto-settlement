package br.com.nevvesdev.cryptoset;

import br.com.nevvesdev.cryptoset.payment.application.CreatePaymentRequestService;
import br.com.nevvesdev.cryptoset.payment.application.GetPaymentMonitoringService;
import br.com.nevvesdev.cryptoset.payment.application.RegisterSimulatedTransactionService;
import br.com.nevvesdev.cryptoset.payment.application.UpdateSimulatedConfirmationsService;
import br.com.nevvesdev.cryptoset.payment.application.port.in.CreatePaymentRequestUseCase;
import br.com.nevvesdev.cryptoset.payment.application.port.in.GetPaymentMonitoringUseCase;
import br.com.nevvesdev.cryptoset.payment.application.port.in.RegisterSimulatedTransactionUseCase;
import br.com.nevvesdev.cryptoset.payment.application.port.in.UpdateSimulatedConfirmationsUseCase;
import br.com.nevvesdev.cryptoset.payment.application.port.out.ExchangeRateProvider;
import br.com.nevvesdev.cryptoset.payment.application.port.out.PaymentMonitoringRepository;
import br.com.nevvesdev.cryptoset.payment.application.port.out.PaymentSettlementRecorder;
import br.com.nevvesdev.cryptoset.reconciliation.application.ReconcilePaymentsService;
import br.com.nevvesdev.cryptoset.reconciliation.application.port.in.ReconcilePaymentsUseCase;
import br.com.nevvesdev.cryptoset.reconciliation.application.port.out.PaymentSnapshotProvider;
import br.com.nevvesdev.cryptoset.reconciliation.application.port.out.SettlementSnapshotProvider;
import br.com.nevvesdev.cryptoset.settlement.application.GetSettlementService;
import br.com.nevvesdev.cryptoset.settlement.application.RecordSettlementService;
import br.com.nevvesdev.cryptoset.settlement.application.port.in.GetSettlementUseCase;
import br.com.nevvesdev.cryptoset.settlement.application.port.in.RecordSettlementUseCase;
import br.com.nevvesdev.cryptoset.settlement.application.port.out.SettlementRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class CryptoSettlementConfiguration {

	@Bean
	public Clock clock() {
		return Clock.systemUTC();
	}

	@Bean
	public CreatePaymentRequestUseCase createPaymentRequestUseCase(
			ExchangeRateProvider exchangeRateProvider,
			PaymentMonitoringRepository paymentMonitoringRepository,
			Clock clock,
			@Value("${crypto-settlement.monitoring.required-confirmations:3}") int requiredConfirmations
	) {
		return new CreatePaymentRequestService(
				exchangeRateProvider,
				paymentMonitoringRepository,
				clock,
				requiredConfirmations
		);
	}

	@Bean
	public GetPaymentMonitoringUseCase getPaymentMonitoringUseCase(PaymentMonitoringRepository repository) {
		return new GetPaymentMonitoringService(repository);
	}

	@Bean
	public RegisterSimulatedTransactionUseCase registerSimulatedTransactionUseCase(
			PaymentMonitoringRepository repository
	) {
		return new RegisterSimulatedTransactionService(repository);
	}

	@Bean
	public UpdateSimulatedConfirmationsUseCase updateSimulatedConfirmationsUseCase(
			PaymentMonitoringRepository repository,
			PaymentSettlementRecorder settlementRecorder
	) {
		return new UpdateSimulatedConfirmationsService(repository, settlementRecorder);
	}

	@Bean
	public RecordSettlementUseCase recordSettlementUseCase(SettlementRepository repository) {
		return new RecordSettlementService(repository);
	}

	@Bean
	public GetSettlementUseCase getSettlementUseCase(SettlementRepository repository) {
		return new GetSettlementService(repository);
	}

	@Bean
	public ReconcilePaymentsUseCase reconcilePaymentsUseCase(
			PaymentSnapshotProvider paymentSnapshotProvider,
			SettlementSnapshotProvider settlementSnapshotProvider,
			Clock clock
	) {
		return new ReconcilePaymentsService(paymentSnapshotProvider, settlementSnapshotProvider, clock);
	}
}
