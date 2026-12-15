package br.com.nevvesdev.cryptoset.settlement.application.port.in;

import br.com.nevvesdev.cryptoset.settlement.domain.Settlement;

import java.util.UUID;

public interface GetSettlementUseCase {

	Settlement getByPaymentRequestId(UUID paymentRequestId);
}
