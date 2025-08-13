package br.com.infnet.ledger;

public interface LedgerRepository {
    void append(Transaction tx);
    boolean existsByOperationId(String operationId);
}
