package br.com.nevvesdev.cryptoset.settlement.application;

import br.com.nevvesdev.cryptoset.settlement.application.port.in.GetSettlementUseCase;
import br.com.nevvesdev.cryptoset.settlement.application.port.in.SettlementNotFoundException;
import br.com.nevvesdev.cryptoset.settlement.application.port.out.SettlementRepository;
import br.com.nevvesdev.cryptoset.settlement.domain.Settlement;

import java.util.Objects;
import java.util.UUID;

public class GetSettlementService implements GetSettlementUseCase {

	private final SettlementRepository repository;

	public GetSettlementService(SettlementRepository repository) {
		this.repository = Objects.requireNonNull(repository);
	}

	@Override
	public Settlement getByPaymentRequestId(UUID paymentRequestId) {
		return repository.findByPaymentRequestId(paymentRequestId)
				.orElseThrow(() -> new SettlementNotFoundException(paymentRequestId));
	}
}
