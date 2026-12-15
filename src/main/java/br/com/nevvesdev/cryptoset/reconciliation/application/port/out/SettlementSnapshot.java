package br.com.nevvesdev.cryptoset.reconciliation.application.port.out;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record SettlementSnapshot(
		UUID settlementId,
		UUID paymentRequestId,
		String transactionReference,
		BigDecimal bitcoinAmount,
		BigDecimal exchangeRateBrlPerBtc,
		Instant quoteCapturedAt,
		BigDecimal amountBrl
) {

	public SettlementSnapshot {
		Objects.requireNonNull(settlementId, "A liquidação é obrigatória.");
		Objects.requireNonNull(paymentRequestId, "A cobrança da liquidação é obrigatória.");
		Objects.requireNonNull(transactionReference, "A referência da transação é obrigatória.");
		Objects.requireNonNull(bitcoinAmount, "O valor BTC liquidado é obrigatório.");
		Objects.requireNonNull(exchangeRateBrlPerBtc, "A cotação liquidada é obrigatória.");
		Objects.requireNonNull(quoteCapturedAt, "O instante da cotação é obrigatório.");
		Objects.requireNonNull(amountBrl, "O valor BRL liquidado é obrigatório.");
		if (bitcoinAmount.signum() <= 0 || exchangeRateBrlPerBtc.signum() <= 0 || amountBrl.signum() <= 0) {
			throw new IllegalArgumentException("Os valores da liquidação devem ser positivos.");
		}
	}
}
