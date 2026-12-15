package br.com.nevvesdev.cryptoset.settlement.application.port.out;

import java.util.List;

public interface SettlementQuery {

	List<SettlementRecord> findAll();
}
