package br.com.nevvesdev.cryptoset.settlement.application.port.in;

import br.com.nevvesdev.cryptoset.settlement.domain.Settlement;

public interface RecordSettlementUseCase {

	Settlement record(RecordSettlementCommand command);
}
