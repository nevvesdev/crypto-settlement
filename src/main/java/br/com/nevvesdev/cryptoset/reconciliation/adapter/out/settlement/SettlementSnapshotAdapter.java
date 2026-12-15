package br.com.nevvesdev.cryptoset.reconciliation.adapter.out.settlement;

import br.com.nevvesdev.cryptoset.reconciliation.application.port.out.SettlementSnapshot;
import br.com.nevvesdev.cryptoset.reconciliation.application.port.out.SettlementSnapshotProvider;
import br.com.nevvesdev.cryptoset.settlement.application.port.out.SettlementQuery;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SettlementSnapshotAdapter implements SettlementSnapshotProvider {

	private final SettlementQuery query;

	public SettlementSnapshotAdapter(SettlementQuery query) {
		this.query = query;
	}

	@Override
	public List<SettlementSnapshot> findAll() {
		return query.findAll().stream()
				.map(settlement -> new SettlementSnapshot(
						settlement.settlementId(),
						settlement.paymentRequestId(),
						settlement.transactionReference(),
						settlement.bitcoinAmount(),
						settlement.exchangeRateBrlPerBtc(),
						settlement.quoteCapturedAt(),
						settlement.amountBrl()
				))
				.toList();
	}
}
