package br.com.infnet.fees;

import br.com.infnet.model.Money;

import java.time.LocalTime;

public class AfterHoursSurcharge  implements FeePolicy {
    private final FeePolicy base;
    public AfterHoursSurcharge(FeePolicy base) { this.base = base; }

    @Override
    public Money feeForTransfer(Money amount, LocalTime atTime) {
        Money fee = base.feeForTransfer(amount, atTime);
        // BUG INTENCIONAL: after-hours começa às 21:00 (deveria 20:00)
        boolean afterHours = atTime.isAfter(LocalTime.of(21,0)) || atTime.isBefore(LocalTime.of(6,0));
        if (afterHours) {
            fee = fee.add(Money.of(1.50, fee.currency()));
        }
        return fee;
    }
}
