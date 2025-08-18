package br.com.infnet.service;

import br.com.infnet.dto.TransferDTO;
import br.com.infnet.fees.FeePolicy;
import br.com.infnet.ledger.LedgerEntry;
import br.com.infnet.ledger.LedgerRepository;
import br.com.infnet.ledger.Transaction;
import br.com.infnet.model.Account;
import br.com.infnet.model.AccountId;
import br.com.infnet.model.AccountRepository;
import br.com.infnet.model.Money;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

public class TransferService {
    private final AccountRepository accounts;
    private final LedgerRepository ledger;
    private final FeePolicy fees;
    private final Clock clock;

    public TransferService(AccountRepository accounts, LedgerRepository ledger, FeePolicy fees, Clock clock) {
        this.accounts = accounts; this.ledger = ledger; this.fees = fees; this.clock = clock;
    }
    public String transfer(TransferDTO dto){
//        String opId = UUID.randomUUID().toString();
//        if (ledger.existsByOperationId(opId)) return opId;
//
//        Account src = accounts.findById(dto.from());
//        Account dst = accounts.findById(dto.to());
//
//        var now = Instant.now(clock);
//        var fee = fees.feeForTransfer(dto.amount(), LocalTime.ofInstant(now, ZoneId.systemDefault()));
//
//        src.withdraw(dto.amount().add(fee)); // taxa + valor saem da origem
//        dst.deposit(dto.amount());           // valor entra no destino
//
//        // Versão correta (balanceada)
////        List<LedgerEntry> entries = List.of(
////                new LedgerEntry(from, Money.of(fee.asBigDecimal().negate(), currency)),   // débito taxa
////                new LedgerEntry(from, Money.of(amount.asBigDecimal().negate(), currency)),// débito valor
////                new LedgerEntry(to, amount),                                              // crédito valor
////                new LedgerEntry(AccountingAccounts.FEES_ACCOUNT, fee)                      // crédito receitas
////        );
//
//        /* ############ BUG OPCIONAL (DESCOMENTE PARA CAÇAR NO TESTE) ############
//W
//         Omitir o crédito da taxa => soma != 0 (validateBalanced quebra)
//         */
//        List<LedgerEntry> entries = List.of(
//                new LedgerEntry(dto.from(), Money.of(fee.asBigDecimal().negate(), dto.currency()),
//                new LedgerEntry(dto.from(), Money.of(dto.amount().asBigDecimal().negate(), dto.currency()))),
//                new LedgerEntry(dto.to(), dto.amount())
//        );
        //######################################################################### */

//        var tx = new Transaction(opId, now, "TRANSFER", entries);
//        tx.validateBalanced();
//
//        ledger.append(tx);
//        accounts.save(src);
//        accounts.save(dst);
//
//        return opId;
        return null;
    }

    public String transfer(AccountId from, AccountId to, Money amount, String currency) {
        String opId = UUID.randomUUID().toString();
        if (ledger.existsByOperationId(opId)) return opId;

        Account src = accounts.findById(from);
        Account dst = accounts.findById(to);

        var now = Instant.now(clock);
        var fee = fees.feeForTransfer(amount, LocalTime.ofInstant(now, ZoneId.systemDefault()));

        src.withdraw(amount.add(fee)); // taxa + valor saem da origem
        dst.deposit(amount);           // valor entra no destino

        // Versão correta (balanceada)
//        List<LedgerEntry> entries = List.of(
//                new LedgerEntry(from, Money.of(fee.asBigDecimal().negate(), currency)),   // débito taxa
//                new LedgerEntry(from, Money.of(amount.asBigDecimal().negate(), currency)),// débito valor
//                new LedgerEntry(to, amount),                                              // crédito valor
//                new LedgerEntry(AccountingAccounts.FEES_ACCOUNT, fee)                      // crédito receitas
//        );

        /* ############ BUG OPCIONAL (DESCOMENTE PARA CAÇAR NO TESTE) ############

         Omitir o crédito da taxa => soma != 0 (validateBalanced quebra)
         */
        List<LedgerEntry> entries = List.of(
            new LedgerEntry(from, Money.of(fee.asBigDecimal().negate(), currency)),
            new LedgerEntry(from, Money.of(amount.asBigDecimal().negate(), currency)),
            new LedgerEntry(to, amount)
        );
        //######################################################################### */

        var tx = new Transaction(opId, now, "TRANSFER", entries);
        tx.validateBalanced();

        ledger.append(tx);
        accounts.save(src);
        accounts.save(dst);

        return opId;
    }
}
class AccountingAccounts {
    static final AccountId FEES_ACCOUNT =
            new AccountId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
}
