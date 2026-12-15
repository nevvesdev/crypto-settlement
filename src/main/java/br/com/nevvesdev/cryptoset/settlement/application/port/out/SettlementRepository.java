package br.com.nevvesdev.cryptoset.settlement.application.port.out;

import br.com.nevvesdev.cryptoset.settlement.domain.Settlement;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SettlementRepository {

	Settlement saveIfAbsent(Settlement settlement);

	Optional<Settlement> findByPaymentRequestId(UUID paymentRequestId);

	List<Settlement> findAll();
}
