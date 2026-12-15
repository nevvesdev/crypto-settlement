package br.com.nevvesdev.cryptoset.settlement.application.port.out;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SettlementRecord(
		UUID settlementId,
		UUID paymentRequestId,
		String transactionReference,
		BigDecimal bitcoinAmount,
		BigDecimal exchangeRateBrlPerBtc,
		Instant quoteCapturedAt,
		BigDecimal amountBrl
) {
}
