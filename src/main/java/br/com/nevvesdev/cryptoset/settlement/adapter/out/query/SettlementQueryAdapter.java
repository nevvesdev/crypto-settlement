package br.com.nevvesdev.cryptoset.settlement.adapter.out.query;

import br.com.nevvesdev.cryptoset.settlement.application.port.out.SettlementQuery;
import br.com.nevvesdev.cryptoset.settlement.application.port.out.SettlementRecord;
import br.com.nevvesdev.cryptoset.settlement.application.port.out.SettlementRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SettlementQueryAdapter implements SettlementQuery {

	private final SettlementRepository repository;

	public SettlementQueryAdapter(SettlementRepository repository) {
		this.repository = repository;
	}

	@Override
	public List<SettlementRecord> findAll() {
		return repository.findAll().stream()
				.map(settlement -> new SettlementRecord(
						settlement.id(),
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
