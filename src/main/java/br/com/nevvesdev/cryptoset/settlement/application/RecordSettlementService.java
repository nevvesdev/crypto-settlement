package br.com.nevvesdev.cryptoset.settlement.application;

import br.com.nevvesdev.cryptoset.settlement.application.port.in.RecordSettlementCommand;
import br.com.nevvesdev.cryptoset.settlement.application.port.in.RecordSettlementUseCase;
import br.com.nevvesdev.cryptoset.settlement.application.port.out.SettlementRepository;
import br.com.nevvesdev.cryptoset.settlement.domain.Settlement;

import java.util.Objects;

public class RecordSettlementService implements RecordSettlementUseCase {

	private final SettlementRepository repository;

	public RecordSettlementService(SettlementRepository repository) {
		this.repository = Objects.requireNonNull(repository);
	}

	@Override
	public Settlement record(RecordSettlementCommand command) {
		Objects.requireNonNull(command, "O comando de liquidação é obrigatório.");
		return repository.saveIfAbsent(Settlement.create(
				command.paymentRequestId(),
				command.transactionReference(),
				command.bitcoinAmount(),
				command.exchangeRateBrlPerBtc(),
				command.quoteCapturedAt(),
				command.settledAt()
		));
	}
}
