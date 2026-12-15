package br.com.nevvesdev.cryptoset.reconciliation.application;

import br.com.nevvesdev.cryptoset.reconciliation.application.port.in.ReconcilePaymentsUseCase;
import br.com.nevvesdev.cryptoset.reconciliation.application.port.out.ObservedPaymentStatus;
import br.com.nevvesdev.cryptoset.reconciliation.application.port.out.PaymentSnapshot;
import br.com.nevvesdev.cryptoset.reconciliation.application.port.out.PaymentSnapshotProvider;
import br.com.nevvesdev.cryptoset.reconciliation.application.port.out.SettlementSnapshot;
import br.com.nevvesdev.cryptoset.reconciliation.application.port.out.SettlementSnapshotProvider;
import br.com.nevvesdev.cryptoset.reconciliation.domain.PaymentReconciliationItem;
import br.com.nevvesdev.cryptoset.reconciliation.domain.ReconciliationReport;
import br.com.nevvesdev.cryptoset.reconciliation.domain.ReconciliationStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class ReconcilePaymentsService implements ReconcilePaymentsUseCase {

	private final PaymentSnapshotProvider paymentSnapshotProvider;
	private final SettlementSnapshotProvider settlementSnapshotProvider;
	private final Clock clock;

	public ReconcilePaymentsService(
			PaymentSnapshotProvider paymentSnapshotProvider,
			SettlementSnapshotProvider settlementSnapshotProvider,
			Clock clock
	) {
		this.paymentSnapshotProvider = Objects.requireNonNull(paymentSnapshotProvider);
		this.settlementSnapshotProvider = Objects.requireNonNull(settlementSnapshotProvider);
		this.clock = Objects.requireNonNull(clock);
	}

	@Override
	public ReconciliationReport reconcile() {
		List<PaymentSnapshot> payments = paymentSnapshotProvider.findAll();
		List<SettlementSnapshot> settlements = settlementSnapshotProvider.findAll();
		Map<UUID, SettlementSnapshot> settlementsByPaymentId = indexSettlements(settlements);

		List<PaymentReconciliationItem> items = new ArrayList<>();
		Set<UUID> matchedSettlementIds = new HashSet<>();
		for (PaymentSnapshot payment : payments) {
			SettlementSnapshot settlement = settlementsByPaymentId.get(payment.paymentRequestId());
			if (settlement != null) {
				matchedSettlementIds.add(settlement.settlementId());
			}
			items.add(reconcilePayment(payment, settlement));
		}
		items.addAll(findOrphanSettlements(settlements, matchedSettlementIds));
		items.sort(Comparator.comparing(
				PaymentReconciliationItem::paymentRequestId,
				Comparator.nullsLast(Comparator.naturalOrder())
		).thenComparing(PaymentReconciliationItem::settlementId, Comparator.nullsLast(Comparator.naturalOrder())));

		return new ReconciliationReport(clock.instant(), payments.size(), settlements.size(), items);
	}

	private Map<UUID, SettlementSnapshot> indexSettlements(List<SettlementSnapshot> settlements) {
		Map<UUID, SettlementSnapshot> indexed = new HashMap<>();
		for (SettlementSnapshot settlement : settlements) {
			SettlementSnapshot previous = indexed.putIfAbsent(settlement.paymentRequestId(), settlement);
			if (previous != null) {
				throw new IllegalStateException("Mais de uma liquidação encontrada para a mesma cobrança.");
			}
		}
		return indexed;
	}

	private PaymentReconciliationItem reconcilePayment(
			PaymentSnapshot payment,
			SettlementSnapshot settlement
	) {
		BigDecimal expectedAmountBrl = expectedBrlAmount(payment);
		if (settlement != null && payment.status() != ObservedPaymentStatus.CONFIRMED) {
			return item(payment, settlement, ReconciliationStatus.SETTLEMENT_MISMATCH,
					expectedAmountBrl, "Há uma liquidação registrada antes da confirmação do pagamento.");
		}
		if (payment.status() == ObservedPaymentStatus.AWAITING_PAYMENT) {
			return item(payment, settlement, ReconciliationStatus.PAYMENT_PENDING,
					expectedAmountBrl, "A cobrança ainda aguarda uma transação.");
		}
		if (payment.status() == ObservedPaymentStatus.TRANSACTION_DETECTED
				|| payment.status() == ObservedPaymentStatus.CONFIRMING) {
			return item(payment, settlement, ReconciliationStatus.CONFIRMATIONS_PENDING,
					expectedAmountBrl, "A transação ainda não atingiu as confirmações necessárias.");
		}
		if (!receivedAmountMatches(payment)) {
			return item(payment, settlement, ReconciliationStatus.AMOUNT_MISMATCH,
					expectedAmountBrl, "O valor BTC recebido difere do valor instruído.");
		}
		if (settlement == null) {
			return item(payment, null, ReconciliationStatus.SETTLEMENT_MISSING,
					expectedAmountBrl, "O pagamento foi confirmado, mas não possui liquidação registrada.");
		}
		if (!settlementMatches(payment, settlement, expectedAmountBrl)) {
			return item(payment, settlement, ReconciliationStatus.SETTLEMENT_MISMATCH,
					expectedAmountBrl, "Os dados da liquidação diferem do pagamento confirmado.");
		}
		return item(payment, settlement, ReconciliationStatus.RECONCILED,
				expectedAmountBrl, "Pagamento e liquidação conferem.");
	}

	private List<PaymentReconciliationItem> findOrphanSettlements(
			List<SettlementSnapshot> settlements,
			Set<UUID> matchedSettlementIds
	) {
		return settlements.stream()
				.filter(settlement -> !matchedSettlementIds.contains(settlement.settlementId()))
				.map(settlement -> new PaymentReconciliationItem(
						null,
						settlement.settlementId(),
						settlement.transactionReference(),
						ReconciliationStatus.ORPHAN_SETTLEMENT,
						null,
						settlement.bitcoinAmount(),
						null,
						settlement.amountBrl(),
						0,
						0,
						"Nenhuma cobrança correspondente foi encontrada."
				))
				.toList();
	}

	private PaymentReconciliationItem item(
			PaymentSnapshot payment,
			SettlementSnapshot settlement,
			ReconciliationStatus status,
			BigDecimal expectedAmountBrl,
			String detail
	) {
		return new PaymentReconciliationItem(
				payment.paymentRequestId(),
				settlement == null ? null : settlement.settlementId(),
				payment.transactionReference(),
				status,
				payment.instructedAmountBtc(),
				payment.receivedAmountBtc(),
				expectedAmountBrl,
				settlement == null ? null : settlement.amountBrl(),
				payment.confirmations(),
				payment.requiredConfirmations(),
				detail
		);
	}

	private BigDecimal expectedBrlAmount(PaymentSnapshot payment) {
		if (payment.receivedAmountBtc() == null) {
			return null;
		}
		return payment.receivedAmountBtc()
				.multiply(payment.exchangeRateBrlPerBtc())
				.setScale(2, RoundingMode.HALF_UP);
	}

	private boolean receivedAmountMatches(PaymentSnapshot payment) {
		return payment.receivedAmountBtc() != null
				&& payment.receivedAmountBtc().compareTo(payment.instructedAmountBtc()) == 0;
	}

	private boolean settlementMatches(
			PaymentSnapshot payment,
			SettlementSnapshot settlement,
			BigDecimal expectedAmountBrl
	) {
		return Objects.equals(payment.transactionReference(), settlement.transactionReference())
				&& payment.receivedAmountBtc().compareTo(settlement.bitcoinAmount()) == 0
				&& payment.exchangeRateBrlPerBtc().compareTo(settlement.exchangeRateBrlPerBtc()) == 0
				&& payment.quoteCapturedAt().equals(settlement.quoteCapturedAt())
				&& expectedAmountBrl.compareTo(settlement.amountBrl()) == 0;
	}
}
