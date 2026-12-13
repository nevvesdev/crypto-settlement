package br.com.nevvesdev.cryptoset.payment.application;

import br.com.nevvesdev.cryptoset.payment.application.port.in.CreatePaymentRequestCommand;
import br.com.nevvesdev.cryptoset.payment.application.port.in.CreatePaymentRequestUseCase;
import br.com.nevvesdev.cryptoset.payment.application.port.out.ExchangeRateProvider;
import br.com.nevvesdev.cryptoset.payment.domain.BrazilianRealAmount;
import br.com.nevvesdev.cryptoset.payment.domain.PaymentRequest;

import java.time.Clock;
import java.util.Objects;

public class CreatePaymentRequestService implements CreatePaymentRequestUseCase {

	private final ExchangeRateProvider exchangeRateProvider;
	private final Clock clock;

	public CreatePaymentRequestService(ExchangeRateProvider exchangeRateProvider, Clock clock) {
		this.exchangeRateProvider = Objects.requireNonNull(exchangeRateProvider);
		this.clock = Objects.requireNonNull(clock);
	}

	@Override
	public PaymentRequest create(CreatePaymentRequestCommand command) {
		Objects.requireNonNull(command, "A solicitação de cobrança é obrigatória.");
		BrazilianRealAmount amount = new BrazilianRealAmount(command.amountBrl());
		return PaymentRequest.create(amount, exchangeRateProvider.currentBtcBrlRate(), clock.instant());
	}
}
