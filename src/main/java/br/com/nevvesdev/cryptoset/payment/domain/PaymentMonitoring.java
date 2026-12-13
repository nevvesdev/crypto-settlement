package br.com.nevvesdev.cryptoset.payment.domain;

import java.util.Objects;

public record PaymentMonitoring(
		PaymentRequest paymentRequest,
		PaymentMonitoringStatus status,
		String transactionReference,
		int confirmations,
		int requiredConfirmations
) {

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
			if (transactionReference != null || confirmations != 0) {
				throw new IllegalArgumentException("Uma cobrança aguardando pagamento não pode ter transação.");
			}
		} else if (transactionReference == null || transactionReference.isBlank()) {
			throw new IllegalArgumentException("Uma transação é obrigatória para o status informado.");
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
				0,
				requiredConfirmations
		);
	}

	public PaymentMonitoring registerTransaction(String reference) {
		Objects.requireNonNull(reference, "A referência da transação é obrigatória.");
		if (reference.isBlank()) {
			throw new IllegalArgumentException("A referência da transação não pode estar vazia.");
		}
		if (transactionReference != null) {
			if (transactionReference.equals(reference)) {
				return this;
			}
			throw new PaymentStateConflictException("A cobrança já está associada a outra transação.");
		}
		return new PaymentMonitoring(
				paymentRequest,
				statusFor(0, requiredConfirmations),
				reference,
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
				newConfirmations,
				requiredConfirmations
		);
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
