package br.com.infnet.account;

import br.com.infnet.model.Account;
import br.com.infnet.model.AccountId;
import br.com.infnet.model.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class AccountBasicTest {
    private Account novaConta(double saldoInicial, double limite){
       return  new Account(new AccountId(UUID.randomUUID()),
                Money.of(saldoInicial, "BRL"),
                Money.of((limite * -1), "BRL"));
    }
    @Test
    @DisplayName("Deposito valido deve aumentar saldo")
    public void depositarValorAumentaSaldo(){
        var account = novaConta(100, 100);
        account.deposit(Money.of(50,"BRL"));
        assertEquals("150.00",account.balance().asBigDecimal().toPlainString());
    }
    @Test
    @DisplayName("Depositar valor negativo causa Exception")
    public void depositarValorNegativoException(){
        var account = novaConta(100, 100);
        assertThrows(IllegalArgumentException.class,() ->{
            account.deposit(Money.of(-1,"BRL"));
        });
    }
    @Test
    @DisplayName("Saque de valor valido deve funcionar")
    public void sacarValorValido(){
        var account = novaConta(100, 100);
        //TODO Verificar coerencia em usar limite com menos.
        account.withdraw(Money.of(80,"BRL"));
        assertEquals("20.00",account.balance().asBigDecimal().toPlainString());
    }
    @Test
    @DisplayName("[Ilegal State EX]Saque com valor acima do limite")
    public void deveDarExceptionPorValorExcedido(){
        var account = novaConta(100, 100);
        assertThrows(IllegalStateException.class,() ->{
            account.withdraw(Money.of(300,"BRL"));
        });
    }

}
