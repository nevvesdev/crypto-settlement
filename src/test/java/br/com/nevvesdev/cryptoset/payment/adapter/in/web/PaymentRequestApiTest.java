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
				.andExpect(jsonPath("$.requiredConfirmations").value(3))
				.andExpect(jsonPath("$.amountMatchStatus").value("NOT_RECEIVED"));

		mockMvc.perform(post("/api/v1/simulations/payment-requests/{id}/transactions", paymentRequestId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"transactionReference": "SIM-TX-123", "amountBtc": 0.00016667}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("TRANSACTION_DETECTED"))
				.andExpect(jsonPath("$.transactionReference").value("SIM-TX-123"))
				.andExpect(jsonPath("$.amountMatchStatus").value("MATCHED"))
				.andExpect(jsonPath("$.receivedAmountBtc").value(0.00016667));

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

		mockMvc.perform(get("/api/v1/payment-requests/{id}/settlement", paymentRequestId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paymentRequestId").value(paymentRequestId))
				.andExpect(jsonPath("$.transactionReference").value("SIM-TX-123"))
				.andExpect(jsonPath("$.amountBtc").value(0.00016667))
				.andExpect(jsonPath("$.exchangeRateBrlPerBtc").value(3000000.00))
				.andExpect(jsonPath("$.quoteCapturedAt").isNotEmpty())
				.andExpect(jsonPath("$.amountBrl").value(500.01))
				.andExpect(jsonPath("$.status").value("SIMULATED"));
	}

	@Test
	void rejectsConfirmationRegression() throws Exception {
		String paymentRequestId = createPaymentRequest();
		registerTransaction(paymentRequestId, "0.00016667");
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
								{"transactionReference": "bc1-real-looking-reference", "amountBtc": 0.00016667}
								"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void doesNotSettleWhenReceivedAmountDiffersFromInstruction() throws Exception {
		String paymentRequestId = createPaymentRequest();
		registerTransaction(paymentRequestId, "0.00016666")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.amountMatchStatus").value("UNDERPAID"));

		updateConfirmations(paymentRequestId, 3)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CONFIRMED"))
				.andExpect(jsonPath("$.amountMatchStatus").value("UNDERPAID"));

		mockMvc.perform(get("/api/v1/payment-requests/{id}/settlement", paymentRequestId))
				.andExpect(status().isNotFound());
	}

	@Test
	void doesNotSettleAnOverpayment() throws Exception {
		String paymentRequestId = createPaymentRequest();
		registerTransaction(paymentRequestId, "0.00016668")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.amountMatchStatus").value("OVERPAID"));

		updateConfirmations(paymentRequestId, 3)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CONFIRMED"));

		mockMvc.perform(get("/api/v1/payment-requests/{id}/settlement", paymentRequestId))
				.andExpect(status().isNotFound());
	}

	@Test
	void repeatedConfirmationUpdateDoesNotCreateAnotherSettlement() throws Exception {
		String paymentRequestId = createPaymentRequest();
		registerTransaction(paymentRequestId, "0.00016667");
		updateConfirmations(paymentRequestId, 3)
				.andExpect(status().isOk());
		String firstSettlementId = mockMvc.perform(get(
						"/api/v1/payment-requests/{id}/settlement",
						paymentRequestId))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();

		updateConfirmations(paymentRequestId, 3)
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/v1/payment-requests/{id}/settlement", paymentRequestId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.settlementId").value(
						org.hamcrest.Matchers.equalTo(
								com.jayway.jsonpath.JsonPath.read(firstSettlementId, "$.settlementId"))));
	}

	@Test
	void settlementIsNotAvailableBeforePaymentIsConfirmed() throws Exception {
		String paymentRequestId = createPaymentRequest();
		registerTransaction(paymentRequestId, "0.00016667");

		mockMvc.perform(get("/api/v1/payment-requests/{id}/settlement", paymentRequestId))
				.andExpect(status().isNotFound());
	}

	@Test
	void reconciliationReportsConfirmedPaymentAndSettlement() throws Exception {
		String paymentRequestId = createPaymentRequest();
		registerTransaction(paymentRequestId, "0.00016667");
		updateConfirmations(paymentRequestId, 3);

		var firstReport = mockMvc.perform(post("/api/v1/reconciliations"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paymentCount").isNumber())
				.andExpect(jsonPath("$.settlementCount").isNumber())
				.andExpect(jsonPath("$.items[?(@.paymentRequestId == '%s')].status"
						.formatted(paymentRequestId))
						.value(org.hamcrest.Matchers.contains("RECONCILED")));

		String firstReportBody = firstReport.andReturn().getResponse().getContentAsString();
		int paymentCount = com.jayway.jsonpath.JsonPath.read(firstReportBody, "$.paymentCount");
		int settlementCount = com.jayway.jsonpath.JsonPath.read(firstReportBody, "$.settlementCount");
		int itemCount = com.jayway.jsonpath.JsonPath.read(firstReportBody, "$.itemCount");

		mockMvc.perform(post("/api/v1/reconciliations"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paymentCount").value(paymentCount))
				.andExpect(jsonPath("$.settlementCount").value(settlementCount))
				.andExpect(jsonPath("$.itemCount").value(itemCount));
	}

	@Test
	void rejectsNegativeConfirmationCount() throws Exception {
		String paymentRequestId = createPaymentRequest();
		registerTransaction(paymentRequestId, "0.00016667");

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

	private ResultActions registerTransaction(String paymentRequestId, String amountBtc) throws Exception {
		return mockMvc.perform(post("/api/v1/simulations/payment-requests/{id}/transactions", paymentRequestId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"transactionReference": "SIM-TX-123", "amountBtc": %s}
						""".formatted(amountBtc)));
	}

	private ResultActions updateConfirmations(String paymentRequestId, int confirmations) throws Exception {
		return mockMvc.perform(put("/api/v1/simulations/payment-requests/{id}/confirmations", paymentRequestId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"confirmations": %d}
						""".formatted(confirmations)));
	}
}
