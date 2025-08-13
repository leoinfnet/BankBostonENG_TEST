package br.com.infnet.fees;

import br.com.infnet.model.Money;

import java.math.RoundingMode;
import java.time.LocalTime;

public class PercentWithMin  implements FeePolicy {
    private final double percent; // ex.: 0.02 = 2%
    private final Money minimum;

    public PercentWithMin(double percent, Money minimum) {
        this.percent = percent; this.minimum = minimum;
    }

    @Override
    public Money feeForTransfer(Money amount, LocalTime atTime) {
        var pct = amount.asBigDecimal()
                .multiply(java.math.BigDecimal.valueOf(percent))
                // BUG INTENCIONAL: deveria HALF_EVEN; aqui usa DOWN
                .setScale(2, RoundingMode.DOWN);
        Money fee = Money.of(pct, amount.currency());
        return (fee.compareTo(minimum) < 0) ? minimum : fee;
    }
}
