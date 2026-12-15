package br.com.nevvesdev.cryptoset.settlement.application.port.in;

import java.util.UUID;

public class SettlementNotFoundException extends RuntimeException {

	public SettlementNotFoundException(UUID paymentRequestId) {
		super("A liquidação da cobrança '" + paymentRequestId + "' não foi encontrada.");
	}
}
