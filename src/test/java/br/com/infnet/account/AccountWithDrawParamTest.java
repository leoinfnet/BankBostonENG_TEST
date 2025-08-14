package br.com.infnet.account;

import br.com.infnet.model.Account;
import br.com.infnet.model.AccountId;
import br.com.infnet.model.Money;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class AccountWithDrawParamTest {
    private Account novaConta(double saldoInicial, double limite) {
        return new Account(new AccountId(UUID.randomUUID()),
                Money.of(saldoInicial, "BRL"),
                Money.of(limite, "BRL"));
    }
    @ParameterizedTest(name = "[OK] saldo={0}, limite={1}, saque={2} => novo saldo {3}")
    @CsvSource({
        "100.00,-200.00,80.00,20.00",
        "100.00,-200.00,250.00,-150.00",
        "100.00,-200.00,300.00,-200.00",
    })
    void saquePermitido(double saldo, double limite, double saque, String saldoEsperado){
        var acc = novaConta(saldo,limite);
        acc.withdraw(Money.of(saque,"BRL"));
        assertEquals(saldoEsperado,acc.balance().asBigDecimal().toPlainString());
    }
    @ParameterizedTest(name = "[ERRO]  saldo={0}, limite={1}, saque={2} => Deve Lancar")
    @CsvSource({
            "100.00,-200.00,300.01",
            "0.00,100.00,250.00,100.01",
            "-50.00,-60.00,300.00,11.00"
    })
    void saqueUltrapassaOLimite(double saldo, double limite, double saque){
        var acc = novaConta(saldo, limite);
        assertThrows(IllegalStateException.class,
                () -> acc.withdraw(Money.of(saque))
                );
    }

}
