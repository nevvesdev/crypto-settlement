package br.com.nevvesdev.cryptoset.settlement.application.port.in;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record RecordSettlementCommand(
		UUID paymentRequestId,
		String transactionReference,
		BigDecimal instructedBitcoinAmount,
		BigDecimal bitcoinAmount,
		int confirmations,
		int requiredConfirmations,
		BigDecimal exchangeRateBrlPerBtc,
		Instant quoteCapturedAt,
		Instant settledAt
) {

	public RecordSettlementCommand {
		Objects.requireNonNull(paymentRequestId, "A cobrança é obrigatória.");
		Objects.requireNonNull(transactionReference, "A referência da transação é obrigatória.");
		Objects.requireNonNull(instructedBitcoinAmount, "O valor instruído é obrigatório.");
		Objects.requireNonNull(bitcoinAmount, "O valor recebido é obrigatório.");
		Objects.requireNonNull(exchangeRateBrlPerBtc, "A cotação é obrigatória.");
		Objects.requireNonNull(quoteCapturedAt, "O instante da cotação é obrigatório.");
		Objects.requireNonNull(settledAt, "O instante da liquidação é obrigatório.");
		if (requiredConfirmations < 1 || confirmations < requiredConfirmations) {
			throw new IllegalArgumentException("A liquidação exige o mínimo de confirmações configurado.");
		}
		if (instructedBitcoinAmount.compareTo(bitcoinAmount) != 0) {
			throw new IllegalArgumentException("A liquidação exige correspondência exata em satoshis.");
		}
	}
}
