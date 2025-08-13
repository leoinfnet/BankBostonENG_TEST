package br.com.infnet.ledger;

import br.com.infnet.model.Money;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class Transaction {
    private final String operationId;
    private final Instant at;
    private final String type;
    private final List<LedgerEntry> entries;

    public Transaction(String operationId, Instant at, String type, List<LedgerEntry> entries) {
        this.operationId = Objects.requireNonNull(operationId);
        this.at = Objects.requireNonNull(at);
        this.type = Objects.requireNonNull(type);
        this.entries = List.copyOf(Objects.requireNonNull(entries));
    }

    public String operationId() { return operationId; }
    public Instant at() { return at; }
    public String type() { return type; }
    public List<LedgerEntry> entries() { return entries; }

    public void validateBalanced() {
        var total = entries.stream()
                .map(LedgerEntry::amount)
                .map(Money::asBigDecimal)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        if (total.compareTo(java.math.BigDecimal.ZERO) != 0) {
            throw new IllegalStateException("Transaction not balanced");
        }
    }

}
