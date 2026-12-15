package br.com.nevvesdev.cryptoset.reconciliation.domain;

import java.time.Instant;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public record ReconciliationReport(
		Instant generatedAt,
		int paymentCount,
		int settlementCount,
		List<PaymentReconciliationItem> items
) {

	public ReconciliationReport {
		Objects.requireNonNull(generatedAt, "O horário do relatório é obrigatório.");
		items = List.copyOf(items);
		if (paymentCount < 0 || settlementCount < 0) {
			throw new IllegalArgumentException("As quantidades do relatório não podem ser negativas.");
		}
	}

	public Map<ReconciliationStatus, Long> countsByStatus() {
		Map<ReconciliationStatus, Long> counts = new EnumMap<>(ReconciliationStatus.class);
		for (ReconciliationStatus status : ReconciliationStatus.values()) {
			counts.put(status, 0L);
		}
		counts.putAll(items.stream()
				.collect(Collectors.groupingBy(
						PaymentReconciliationItem::status,
						() -> new EnumMap<>(ReconciliationStatus.class),
						Collectors.counting()
				)));
		return Collections.unmodifiableMap(counts);
	}
}
