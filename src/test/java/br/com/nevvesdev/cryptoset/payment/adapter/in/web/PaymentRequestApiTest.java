package br.com.nevvesdev.cryptoset.payment.adapter.in.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "crypto-settlement.simulation.btc-brl-rate=3000000.00")
@AutoConfigureMockMvc
class PaymentRequestApiTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void createsASimulatedPaymentInstruction() throws Exception {
		mockMvc.perform(post("/api/v1/payment-requests")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"amountBrl": 500.00}
								"""))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.amountBrl").value(500.00))
				.andExpect(jsonPath("$.exchangeRateBrlPerBtc").value(3000000.00))
				.andExpect(jsonPath("$.amountBtc").value(0.00016667))
				.andExpect(jsonPath("$.paymentCode", startsWith("SIM-BTC-")))
				.andExpect(jsonPath("$.environment").value("SIMULATION"));
	}

	@Test
	void rejectsAmountsBelowOneSatoshi() throws Exception {
		mockMvc.perform(post("/api/v1/payment-requests")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"amountBrl": 0.01}
								"""))
				.andExpect(status().is(422))
				.andExpect(content().contentTypeCompatibleWith(
						MediaType.parseMediaType("application/problem+json")))
				.andExpect(jsonPath("$.title").value("Valor de cobrança não suportado"));
	}

	@Test
	void rejectsInvalidInput() throws Exception {
		mockMvc.perform(post("/api/v1/payment-requests")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"amountBrl": 0}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(
						MediaType.parseMediaType("application/problem+json")));
	}
}
