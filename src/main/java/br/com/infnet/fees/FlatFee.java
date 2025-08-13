package br.com.infnet.fees;

import br.com.infnet.model.Money;

import java.time.LocalTime;

public class FlatFee implements FeePolicy{
    private final Money flat;
    public FlatFee(Money flat) { this.flat = flat; }
    @Override public Money feeForTransfer(Money amount, LocalTime atTime) { return flat; }
}
