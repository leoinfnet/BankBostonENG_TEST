package br.com.infnet.fees;

import br.com.infnet.model.Money;

import java.time.LocalTime;

public interface FeePolicy {
    Money feeForTransfer(Money amount, LocalTime atTime);
}
