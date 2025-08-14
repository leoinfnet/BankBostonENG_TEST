package br.com.infnet.account;

import br.com.infnet.model.Account;
import br.com.infnet.model.AccountId;
import br.com.infnet.model.Money;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AccountInterestHappyPath {
    private Clock clockFixo(){
        return Clock.fixed(
                Instant.parse("2025-08-10T10:00:00Z"),
                ZoneOffset.UTC);
    }
    @Test
    void saldoNegativoRecebeJurosUmaVezAoDia(){
        var acc = new Account(new AccountId(UUID.randomUUID()),
                Money.of(-100, "BRL"),
                Money.of(-500, "BRL"));
        acc.applyDailyInterest(0.01,clockFixo()); // %1 de 100 = 1
        assertEquals("-101.00",acc.balance().asBigDecimal().toPlainString());
        acc.applyDailyInterest(0.01,clockFixo()); // %1 de 100 = 1
        assertEquals("-101.00",acc.balance().asBigDecimal().toPlainString());
    }
    @Test
    void saldoZeroEPositivoNaoDeveAplicarJuros(){
        var acc = new Account(new AccountId(UUID.randomUUID()),
                Money.of(100, "BRL"),
                Money.of(-500, "BRL"));
        acc.applyDailyInterest(0.01,clockFixo()); // %1 de 100 = 1
        assertEquals("100.00",acc.balance().asBigDecimal().toPlainString());
        acc = new Account(new AccountId(UUID.randomUUID()),
                Money.of(0, "BRL"),
                Money.of(-500, "BRL"));
        acc.applyDailyInterest(0.01,clockFixo()); // %1 de 100 = 1
        assertEquals("0.00",acc.balance().asBigDecimal().toPlainString());


    }
}
