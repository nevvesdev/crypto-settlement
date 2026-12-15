package br.com.nevvesdev.cryptoset.settlement.adapter.out.persistence;

import br.com.nevvesdev.cryptoset.settlement.application.port.out.SettlementRepository;
import br.com.nevvesdev.cryptoset.settlement.domain.Settlement;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class InMemorySettlementRepository implements SettlementRepository {

	private final Map<UUID, Settlement> settlementsByPaymentRequestId = new HashMap<>();

	@Override
	public synchronized Settlement saveIfAbsent(Settlement settlement) {
		Settlement existing = settlementsByPaymentRequestId.get(settlement.paymentRequestId());
		if (existing != null) {
			if (!sameSettlement(existing, settlement)) {
				throw new IllegalStateException("A cobrança já possui uma liquidação diferente.");
			}
			return existing;
		}
		settlementsByPaymentRequestId.put(settlement.paymentRequestId(), settlement);
		return settlement;
	}

	@Override
	public synchronized Optional<Settlement> findByPaymentRequestId(UUID paymentRequestId) {
		return Optional.ofNullable(settlementsByPaymentRequestId.get(paymentRequestId));
	}

	@Override
	public synchronized List<Settlement> findAll() {
		return List.copyOf(settlementsByPaymentRequestId.values());
	}

	private boolean sameSettlement(Settlement first, Settlement second) {
		return first.paymentRequestId().equals(second.paymentRequestId())
				&& first.transactionReference().equals(second.transactionReference())
				&& first.bitcoinAmount().compareTo(second.bitcoinAmount()) == 0
				&& first.exchangeRateBrlPerBtc().compareTo(second.exchangeRateBrlPerBtc()) == 0
				&& first.quoteCapturedAt().equals(second.quoteCapturedAt())
				&& first.amountBrl().compareTo(second.amountBrl()) == 0;
	}
}
