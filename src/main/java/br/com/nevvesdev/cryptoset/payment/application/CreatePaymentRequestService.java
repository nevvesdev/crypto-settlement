package br.com.nevvesdev.cryptoset.payment.application;

import br.com.nevvesdev.cryptoset.payment.application.port.in.CreatePaymentRequestCommand;
import br.com.nevvesdev.cryptoset.payment.application.port.in.CreatePaymentRequestUseCase;
import br.com.nevvesdev.cryptoset.payment.application.port.out.ExchangeRateProvider;
import br.com.nevvesdev.cryptoset.payment.application.port.out.PaymentMonitoringRepository;
import br.com.nevvesdev.cryptoset.payment.domain.BrazilianRealAmount;
import br.com.nevvesdev.cryptoset.payment.domain.PaymentMonitoring;
import br.com.nevvesdev.cryptoset.payment.domain.PaymentRequest;

import java.time.Clock;
import java.util.Objects;

public class CreatePaymentRequestService implements CreatePaymentRequestUseCase {

	private final ExchangeRateProvider exchangeRateProvider;
	private final PaymentMonitoringRepository paymentMonitoringRepository;
	private final Clock clock;
	private final int requiredConfirmations;

	public CreatePaymentRequestService(
			ExchangeRateProvider exchangeRateProvider,
			PaymentMonitoringRepository paymentMonitoringRepository,
			Clock clock,
			int requiredConfirmations
	) {
		this.exchangeRateProvider = Objects.requireNonNull(exchangeRateProvider);
		this.paymentMonitoringRepository = Objects.requireNonNull(paymentMonitoringRepository);
		this.clock = Objects.requireNonNull(clock);
		if (requiredConfirmations < 1) {
			throw new IllegalArgumentException("A quantidade necessária de confirmações deve ser positiva.");
		}
		this.requiredConfirmations = requiredConfirmations;
	}

	@Override
	public PaymentRequest create(CreatePaymentRequestCommand command) {
		Objects.requireNonNull(command, "A solicitação de cobrança é obrigatória.");
		BrazilianRealAmount amount = new BrazilianRealAmount(command.amountBrl());
		PaymentRequest paymentRequest =
				PaymentRequest.create(amount, exchangeRateProvider.currentBtcBrlRate(), clock.instant());
		paymentMonitoringRepository.save(PaymentMonitoring.awaitingPayment(paymentRequest, requiredConfirmations));
		return paymentRequest;
	}
}
