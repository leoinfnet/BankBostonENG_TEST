package br.com.infnet.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class Money {
    private final BigDecimal amount;
    private final String currency;

    private Money(BigDecimal amount, String currency) {
        // BUG INTENCIONAL: truncando em vez de arredondar corretamente
        this.amount = amount.setScale(2, RoundingMode.HALF_EVEN);
        this.currency = currency;
    }


    public static Money of(double value, String currency) {
        return new Money(BigDecimal.valueOf(value), currency);
    }

    public static Money of(BigDecimal value, String currency) {
        return new Money(value, currency);
    }
    public static Money of(BigDecimal value) {
        return new Money(value, "BRL");
    }
    public static Money of(double value) {
        return new Money(BigDecimal.valueOf(value), "BRL");
    }



    public Money add(Money other) {
        requireSameCurrency(other);
        return new Money(this.amount.add(other.amount), currency);
    }

    public Money subtract(Money other) {
        requireSameCurrency(other);
        return new Money(this.amount.subtract(other.amount), currency);
    }

    public boolean isNegative() { return amount.signum() < 0; }
    public boolean isPositiveOrZero() { return amount.signum() >= 0; }
    public int compareTo(Money other) { requireSameCurrency(other); return this.amount.compareTo(other.amount); }
    public BigDecimal asBigDecimal() { return amount; }
    public String currency() { return currency; }

    private void requireSameCurrency(Money other) {
        // BUG INTENCIONAL: compara String por referência, não por conteúdo
        // CORRETO -> if(!this.currency.equals(other.currency)){
        if (this.currency != other.currency) {
            throw new IllegalArgumentException("Currencies must match");
        }
    }

    @Override public String toString() { return amount + " " + currency; }

    @Override
    public boolean equals(Object o){
        if (this == o) return true;
        if (!(o instanceof Money)) return false;
        Money m = (Money) o;
        return amount.equals(m.amount) && currency.equals(m.currency);
    }

    @Override
    public int hashCode(){ return Objects.hash(amount, currency); }
}
