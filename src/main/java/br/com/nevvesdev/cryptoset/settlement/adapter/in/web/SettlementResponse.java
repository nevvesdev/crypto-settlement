package br.com.nevvesdev.cryptoset.settlement.adapter.in.web;

import br.com.nevvesdev.cryptoset.settlement.domain.Settlement;
import br.com.nevvesdev.cryptoset.settlement.domain.SettlementStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SettlementResponse(
		UUID settlementId,
		UUID paymentRequestId,
		String transactionReference,
		BigDecimal amountBtc,
		BigDecimal exchangeRateBrlPerBtc,
		Instant quoteCapturedAt,
		BigDecimal amountBrl,
		SettlementStatus status,
		Instant settledAt
) {

	public static SettlementResponse from(Settlement settlement) {
		return new SettlementResponse(
				settlement.id(),
				settlement.paymentRequestId(),
				settlement.transactionReference(),
				settlement.bitcoinAmount(),
				settlement.exchangeRateBrlPerBtc(),
				settlement.quoteCapturedAt(),
				settlement.amountBrl(),
				SettlementStatus.SIMULATED,
				settlement.settledAt()
		);
	}
}
