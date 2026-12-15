package br.com.nevvesdev.cryptoset.payment.domain;

import java.util.Objects;

public record PaymentMonitoring(
		PaymentRequest paymentRequest,
		PaymentMonitoringStatus status,
		String transactionReference,
		BitcoinAmount receivedAmount,
		int confirmations,
		int requiredConfirmations
) {

	public PaymentAmountMatchStatus amountMatchStatus() {
		if (receivedAmount == null) {
			return PaymentAmountMatchStatus.NOT_RECEIVED;
		}
		int comparison = receivedAmount.value().compareTo(paymentRequest.bitcoinAmount().value());
		if (comparison == 0) {
			return PaymentAmountMatchStatus.MATCHED;
		}
		return comparison < 0 ? PaymentAmountMatchStatus.UNDERPAID : PaymentAmountMatchStatus.OVERPAID;
	}

	public PaymentMonitoring {
		Objects.requireNonNull(paymentRequest, "A cobrança é obrigatória.");
		Objects.requireNonNull(status, "O status do pagamento é obrigatório.");
		if (requiredConfirmations < 1) {
			throw new IllegalArgumentException("A quantidade necessária de confirmações deve ser positiva.");
		}
		if (confirmations < 0) {
			throw new IllegalArgumentException("A quantidade de confirmações não pode ser negativa.");
		}
		if (status == PaymentMonitoringStatus.AWAITING_PAYMENT) {
			if (transactionReference != null || receivedAmount != null || confirmations != 0) {
				throw new IllegalArgumentException("Uma cobrança aguardando pagamento não pode ter transação.");
			}
		} else {
			if (transactionReference == null || transactionReference.isBlank()) {
				throw new IllegalArgumentException("Uma transação é obrigatória para o status informado.");
			}
			Objects.requireNonNull(receivedAmount, "O valor recebido é obrigatório para uma transação.");
		}
		if (status != PaymentMonitoringStatus.AWAITING_PAYMENT
				&& status != statusFor(confirmations, requiredConfirmations)) {
			throw new IllegalArgumentException("O status deve corresponder à quantidade de confirmações.");
		}
	}

	public static PaymentMonitoring awaitingPayment(PaymentRequest paymentRequest, int requiredConfirmations) {
		return new PaymentMonitoring(
				paymentRequest,
				PaymentMonitoringStatus.AWAITING_PAYMENT,
				null,
				null,
				0,
				requiredConfirmations
		);
	}

	public PaymentMonitoring registerTransaction(String reference, BitcoinAmount amount) {
		Objects.requireNonNull(reference, "A referência da transação é obrigatória.");
		Objects.requireNonNull(amount, "O valor recebido é obrigatório.");
		if (reference.isBlank()) {
			throw new IllegalArgumentException("A referência da transação não pode estar vazia.");
		}
		if (transactionReference != null) {
			if (transactionReference.equals(reference) && receivedAmount.equals(amount)) {
				return this;
			}
			throw new PaymentStateConflictException("A cobrança já está associada a outra transação.");
		}
		return new PaymentMonitoring(
				paymentRequest,
				statusFor(0, requiredConfirmations),
				reference,
				amount,
				0,
				requiredConfirmations
		);
	}

	public PaymentMonitoring updateConfirmations(int newConfirmations) {
		if (transactionReference == null) {
			throw new PaymentStateConflictException("Não é possível atualizar confirmações sem uma transação.");
		}
		if (newConfirmations < confirmations) {
			throw new PaymentStateConflictException("A quantidade de confirmações não pode diminuir.");
		}
		return new PaymentMonitoring(
				paymentRequest,
				statusFor(newConfirmations, requiredConfirmations),
				transactionReference,
				receivedAmount,
				newConfirmations,
				requiredConfirmations
		);
	}

	public boolean receivedAmountMatchesInstruction() {
		return amountMatchStatus() == PaymentAmountMatchStatus.MATCHED;
	}

	private static PaymentMonitoringStatus statusFor(int confirmations, int requiredConfirmations) {
		if (confirmations == 0) {
			return PaymentMonitoringStatus.TRANSACTION_DETECTED;
		}
		if (confirmations >= requiredConfirmations) {
			return PaymentMonitoringStatus.CONFIRMED;
		}
		return PaymentMonitoringStatus.CONFIRMING;
	}
}
