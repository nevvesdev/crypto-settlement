package br.com.nevvesdev.cryptoset;

import br.com.nevvesdev.cryptoset.payment.application.CreatePaymentRequestService;
import br.com.nevvesdev.cryptoset.payment.application.port.in.CreatePaymentRequestUseCase;
import br.com.nevvesdev.cryptoset.payment.application.port.out.ExchangeRateProvider;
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
			Clock clock
	) {
		return new CreatePaymentRequestService(exchangeRateProvider, clock);
	}
}
