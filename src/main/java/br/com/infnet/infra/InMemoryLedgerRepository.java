package br.com.infnet.infra;

import br.com.infnet.ledger.LedgerRepository;
import br.com.infnet.ledger.Transaction;
import br.com.infnet.model.AccountRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class InMemoryLedgerRepository implements LedgerRepository {
    private final List<Transaction> txs = new ArrayList<>();
    private final Set<String> opIds = new HashSet<>();

    @Override
    public void append(Transaction tx) {
        txs.add(tx);
        opIds.add(tx.operationId());
    }

    @Override
    public boolean existsByOperationId(String operationId) {
        return opIds.contains(operationId);
    }

    public List<Transaction> all() { return List.copyOf(txs); }
}
