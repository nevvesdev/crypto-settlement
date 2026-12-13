package br.com.nevvesdev.cryptoset;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
}
