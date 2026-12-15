package br.com.nevvesdev.cryptoset.reconciliation.application.port.out;

import java.util.List;

public interface SettlementSnapshotProvider {

	List<SettlementSnapshot> findAll();
}
