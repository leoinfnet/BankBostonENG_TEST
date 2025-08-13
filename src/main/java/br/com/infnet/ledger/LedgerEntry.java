package br.com.infnet.ledger;

import br.com.infnet.model.AccountId;
import br.com.infnet.model.Money;

import java.util.Objects;

public class LedgerEntry {
    private final AccountId account;
    private final
    Money amount; // + = crédito, − = débito

    public LedgerEntry(AccountId account, Money amount) {
        this.account = Objects.requireNonNull(account);
        this.amount = Objects.requireNonNull(amount);
    }

    public AccountId account() { return account; }
    public Money amount() { return amount; }
}
