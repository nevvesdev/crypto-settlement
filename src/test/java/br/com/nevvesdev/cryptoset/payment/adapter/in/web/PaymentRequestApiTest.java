package br.com.nevvesdev.cryptoset.payment.adapter.in.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
		"crypto-settlement.simulation.btc-brl-rate=3000000.00",
		"crypto-settlement.simulation.transactions-enabled=true"
})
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

	@Test
	void tracksTransactionUntilRequiredConfirmations() throws Exception {
		String paymentRequestId = createPaymentRequest();

		mockMvc.perform(get("/api/v1/payment-requests/{id}", paymentRequestId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("AWAITING_PAYMENT"))
				.andExpect(jsonPath("$.confirmations").value(0))
				.andExpect(jsonPath("$.requiredConfirmations").value(3));

		mockMvc.perform(post("/api/v1/simulations/payment-requests/{id}/transactions", paymentRequestId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"transactionReference": "SIM-TX-123"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("TRANSACTION_DETECTED"))
				.andExpect(jsonPath("$.transactionReference").value("SIM-TX-123"));

		mockMvc.perform(put("/api/v1/simulations/payment-requests/{id}/confirmations", paymentRequestId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"confirmations": 2}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CONFIRMING"))
				.andExpect(jsonPath("$.confirmations").value(2));

		mockMvc.perform(put("/api/v1/simulations/payment-requests/{id}/confirmations", paymentRequestId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"confirmations": 3}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CONFIRMED"))
				.andExpect(jsonPath("$.confirmations").value(3));
	}

	@Test
	void rejectsConfirmationRegression() throws Exception {
		String paymentRequestId = createPaymentRequest();
		registerTransaction(paymentRequestId);
		updateConfirmations(paymentRequestId, 2)
				.andExpect(status().isOk());

		updateConfirmations(paymentRequestId, 1)
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.title").value("Conflito no estado do pagamento"));
	}

	@Test
	void returnsNotFoundForUnknownPaymentRequest() throws Exception {
		mockMvc.perform(get("/api/v1/payment-requests/{id}", "e10451b1-29c6-40da-ae07-e90f44589c85"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.title").value("Cobrança não encontrada"));
	}

	@Test
	void rejectsNonSimulationTransactionReferences() throws Exception {
		String paymentRequestId = createPaymentRequest();

		mockMvc.perform(post("/api/v1/simulations/payment-requests/{id}/transactions", paymentRequestId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"transactionReference": "bc1-real-looking-reference"}
								"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void rejectsNegativeConfirmationCount() throws Exception {
		String paymentRequestId = createPaymentRequest();
		registerTransaction(paymentRequestId);

		updateConfirmations(paymentRequestId, -1)
				.andExpect(status().isBadRequest());
	}

	private String createPaymentRequest() throws Exception {
		String body = mockMvc.perform(post("/api/v1/payment-requests")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"amountBrl": 500.00}
								"""))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();
		return com.jayway.jsonpath.JsonPath.read(body, "$.paymentRequestId");
	}

	private ResultActions registerTransaction(String paymentRequestId) throws Exception {
		return mockMvc.perform(post("/api/v1/simulations/payment-requests/{id}/transactions", paymentRequestId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"transactionReference": "SIM-TX-123"}
						"""));
	}

	private ResultActions updateConfirmations(String paymentRequestId, int confirmations) throws Exception {
		return mockMvc.perform(put("/api/v1/simulations/payment-requests/{id}/confirmations", paymentRequestId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"confirmations": %d}
						""".formatted(confirmations)));
	}
}
