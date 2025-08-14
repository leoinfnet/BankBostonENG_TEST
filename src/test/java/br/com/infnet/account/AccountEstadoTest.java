package br.com.infnet.account;

import br.com.infnet.model.Account;
import br.com.infnet.model.AccountId;
import br.com.infnet.model.Money;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class AccountEstadoTest {
    private Account novaConta(){
        return  new Account(new AccountId(UUID.randomUUID()),
                Money.of(100, "BRL"),
                Money.of(100, "BRL"));
    }
    @Test
    public void falhaEmContaFreeze(){
        var acc = novaConta();
        acc.freeze();
        assertThrows
            (IllegalStateException.class,
             ()-> acc.deposit(Money.of(150,"BRL"))
        );
    }
    @Test
    public void falhaEmContaClosed(){
        var acc = novaConta();
        acc.close();
        assertThrows
                (IllegalStateException.class,
                        ()-> acc.deposit(Money.of(150,"BRL"))
                );
    }

}
