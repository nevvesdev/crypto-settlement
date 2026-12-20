package br.com.nevvesdev.cryptoset;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CryptoSettlementApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void simulationEndpointsAreDisabledByDefault() throws Exception {
		mockMvc.perform(post("/api/v1/simulations/payment-requests/"
						+ "e10451b1-29c6-40da-ae07-e90f44589c85/transactions"))
				.andExpect(status().isNotFound());
	}

	@Test
	void exposesOpenApiContractForBusinessEndpoints() throws Exception {
		mockMvc.perform(get("/openapi.json"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(APPLICATION_JSON))
				.andExpect(jsonPath("$.openapi").value("3.1.0"))
				.andExpect(jsonPath("$.info.title").value("Crypto Settlement API"))
				.andExpect(jsonPath("$.paths['/api/v1/payment-requests'].post").exists())
				.andExpect(jsonPath("$.paths['/api/v1/reconciliations'].post").exists())
				.andExpect(jsonPath("$.paths['/api/v1/simulations/payment-requests/{paymentRequestId}/transactions']"
						+ ".post.description").value(
						org.hamcrest.Matchers.containsString("Desabilitada por padrão")));
	}

	@Test
	void exposesHealthProbesWithoutSensitiveDetails() throws Exception {
		mockMvc.perform(get("/actuator/health/liveness"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));

		mockMvc.perform(get("/actuator/health/readiness"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));

		mockMvc.perform(get("/actuator/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.components").doesNotExist());
	}

	@Test
	void exposesSafeApplicationInformationOnly() throws Exception {
		mockMvc.perform(get("/actuator/info"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.app.name").value("Crypto Settlement"))
				.andExpect(jsonPath("$.app.mode").value("simulation"));

		mockMvc.perform(get("/actuator/env"))
				.andExpect(status().isNotFound());
	}
}
