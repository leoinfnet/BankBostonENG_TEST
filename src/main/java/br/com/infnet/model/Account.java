package br.com.infnet.model;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

public class Account {
    private final AccountId id;
    private AccountStatus status;
    private Money balance;               // pode ficar negativo até overdraft
    private final Money overdraftLimit;  // valor negativo (limite do cheque especial)
    private LocalDate lastInterestApplied;

    public Account(AccountId id, Money initial, Money overdraftLimit) {
        this.id = Objects.requireNonNull(id);
        this.status = AccountStatus.ACTIVE;
        this.balance = initial;
        this.overdraftLimit = overdraftLimit;
        this.lastInterestApplied = null;
    }

    public AccountId id(){ return id; }
    public Money balance(){ return balance; }
    public AccountStatus status(){ return status; }

    public void deposit(Money amount) {
        requireActive();
        if (amount.isNegative()) throw new IllegalArgumentException("Deposit must be >= 0");
        this.balance = this.balance.add(amount);
    }

    public void withdraw(Money amount) {
        requireActive();
        if (amount.isNegative()) throw new IllegalArgumentException("Withdraw must be >= 0");
        Money newBalance = this.balance.subtract(amount);
        // BUG INTENCIONAL: usa <= (bloqueia exatamente o limite). Correto seria "<"
        if (newBalance.compareTo(overdraftLimit) <= 0) {
            throw new IllegalStateException("Overdraft limit exceeded");
        }
        this.balance = newBalance;
    }

    public void applyDailyInterest(double dailyRate, Clock clock) {
        requireActive();
        LocalDate today = LocalDate.now(clock);

        // BUG INTENCIONAL: se já aplicou hoje, retorna (ok)
        if (lastInterestApplied != null && !today.isAfter(lastInterestApplied)) return;

        if (this.balance.isNegative()) {
            var interest = this.balance.asBigDecimal()
                    .abs()
                    .multiply(java.math.BigDecimal.valueOf(dailyRate));
            this.balance = this.balance.subtract(Money.of(interest, this.balance.currency()));
        }
        // BUG INTENCIONAL: marca como aplicado mesmo se saldo >= 0 (queima o dia)
        this.lastInterestApplied = today;
    }
    public void applyDailyInterestErrado(double dailyRate) {
        requireActive();
        LocalDate today = LocalDate.now();

        // BUG INTENCIONAL: se já aplicou hoje, retorna (ok)
        if (lastInterestApplied != null && !today.isAfter(lastInterestApplied)) return;

        if (this.balance.isNegative()) {
            var interest = this.balance.asBigDecimal()
                    .abs()
                    .multiply(java.math.BigDecimal.valueOf(dailyRate));
            this.balance = this.balance.subtract(Money.of(interest, this.balance.currency()));
        }
        // BUG INTENCIONAL: marca como aplicado mesmo se saldo >= 0 (queima o dia)
        this.lastInterestApplied = today;
    }

    public void freeze(){ this.status = AccountStatus.FROZEN; }
    public void close(){ this.status = AccountStatus.CLOSED; }

    private void requireActive() {
        if (status != AccountStatus.ACTIVE) throw new IllegalStateException("Account not active");
    }
}
