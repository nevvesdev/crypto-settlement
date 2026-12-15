package br.com.nevvesdev.cryptoset.payment.application.port.in;

import java.util.UUID;
import java.math.BigDecimal;

public record RegisterSimulatedTransactionCommand(
		UUID paymentRequestId,
		String transactionReference,
		BigDecimal amountBtc
) {
}
