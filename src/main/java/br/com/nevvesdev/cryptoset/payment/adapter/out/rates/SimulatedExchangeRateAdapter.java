package br.com.nevvesdev.cryptoset.payment.adapter.out.rates;

import br.com.nevvesdev.cryptoset.payment.application.port.out.ExchangeRateProvider;
import br.com.nevvesdev.cryptoset.payment.domain.BtcBrlExchangeRate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;

@Component
public class SimulatedExchangeRateAdapter implements ExchangeRateProvider {

	private final BigDecimal simulatedRate;
	private final Clock clock;

	public SimulatedExchangeRateAdapter(
			@Value("${crypto-settlement.simulation.btc-brl-rate}") BigDecimal simulatedRate,
			Clock clock
	) {
		if (simulatedRate.signum() <= 0) {
			throw new IllegalArgumentException("A cotação simulada BTC/BRL deve ser maior que zero.");
		}
		this.simulatedRate = simulatedRate;
		this.clock = clock;
	}

	@Override
	public BtcBrlExchangeRate currentBtcBrlRate() {
		return new BtcBrlExchangeRate(simulatedRate, clock.instant());
	}
}
