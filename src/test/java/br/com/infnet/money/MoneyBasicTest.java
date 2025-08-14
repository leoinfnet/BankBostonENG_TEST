package br.com.infnet.money;

import br.com.infnet.model.Money;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MoneyBasicTest {
    @Test
    void somaMesmaMoeda(){
        var a = Money.of(10,"BRL");
        var b = Money.of(5,"BRL");
        var r = a.add(b);
        assertEquals("15.00", r.asBigDecimal().toPlainString());
    }
    @Test
    void subtraiMesmaMoeda(){
        var a = Money.of(10,"BRL");
        var b = Money.of(5,"BRL");
        var r = a.subtract(b);
        assertEquals("5.00", r.asBigDecimal().toPlainString());
    }
    @Test
    void somarMoedasDiferentesDeveDarErro(){
        var a = Money.of(10,"BRL");
        var b = Money.of(5,"USD");
        assertThrows(IllegalArgumentException.class, () -> {
            a.add(b);
        });
    }
    @Test
    void subMoedasDiferentesDeveDarErro(){
        var a = Money.of(10,"BRL");
        var b = Money.of(5,"USD");
        assertThrows(IllegalArgumentException.class, () -> {
            a.subtract(b);
        });
    }

}
