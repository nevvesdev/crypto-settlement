package br.com.nevvesdev.cryptoset.payment.application;

import br.com.nevvesdev.cryptoset.payment.application.port.in.CreatePaymentRequestCommand;
import br.com.nevvesdev.cryptoset.payment.adapter.out.persistence.InMemoryPaymentMonitoringRepository;
import br.com.nevvesdev.cryptoset.payment.domain.BtcBrlExchangeRate;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CreatePaymentRequestServiceTest {

	private static final Instant NOW = Instant.parse("2026-12-13T12:00:00Z");

	@Test
	void createsInstructionFromTheCurrentRate() {
		var rate = new BtcBrlExchangeRate(new BigDecimal("350000.00"), NOW);
		var repository = new InMemoryPaymentMonitoringRepository();
		var service = new CreatePaymentRequestService(
				() -> rate,
				repository,
				Clock.fixed(NOW, ZoneOffset.UTC),
				3
		);

		var request = service.create(new CreatePaymentRequestCommand(new BigDecimal("500.00")));

		assertNotNull(request.id());
		assertEquals(new BigDecimal("500.00"), request.amount().value());
		assertEquals(new BigDecimal("0.00142857"), request.bitcoinAmount().value());
		assertEquals(rate, request.exchangeRate());
		assertEquals(NOW, request.createdAt());
		assertEquals("SIM-BTC-" + request.id(), request.paymentCode());
		assertEquals(3, repository.findByPaymentRequestId(request.id()).orElseThrow().requiredConfirmations());
	}
}
