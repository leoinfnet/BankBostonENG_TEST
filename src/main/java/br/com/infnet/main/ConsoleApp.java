package br.com.infnet.main;

import br.com.infnet.fees.AfterHoursSurcharge;
import br.com.infnet.fees.FeePolicy;
import br.com.infnet.fees.PercentWithMin;
import br.com.infnet.infra.InMemoryAccountRepository;
import br.com.infnet.infra.InMemoryLedgerRepository;
import br.com.infnet.ledger.Transaction;
import br.com.infnet.model.Account;
import br.com.infnet.model.AccountId;
import br.com.infnet.model.Money;
import br.com.infnet.service.TransferService;

import java.time.Clock;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class ConsoleApp {
    private final InMemoryAccountRepository accounts;
    private final InMemoryLedgerRepository ledger;
    private final TransferService transferService;
    private final String CURRENCY = "BRL";

    public ConsoleApp() {
        var a1 = new Account(new AccountId(UUID.fromString("11111111-1111-1111-1111-111111111111")),
                Money.of(1000, CURRENCY), Money.of(-500, CURRENCY));
        var a2 = new Account(new AccountId(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                Money.of(250, CURRENCY), Money.of(-300, CURRENCY));
        var a3 = new Account(new AccountId(UUID.fromString("33333333-3333-3333-3333-333333333333")),
                Money.of(0, CURRENCY), Money.of(-1000, CURRENCY));

        this.accounts = new InMemoryAccountRepository(List.of(a1, a2, a3));
        this.ledger = new InMemoryLedgerRepository();

        // Política com bugs (PercentWithMin + AfterHoursSurcharge bugada)
        FeePolicy fee = new AfterHoursSurcharge(new PercentWithMin(0.02, Money.of(2.50, CURRENCY)));
        this.transferService = new TransferService(accounts, ledger, fee, Clock.systemDefaultZone());
    }

    public void run() {
        var sc = new Scanner(System.in);
        boolean loop = true;
        while (loop) {
            printHeader();
            printMenu();
            System.out.print("Escolha: ");
            String op = sc.nextLine().trim();

            try {
                switch (op) {
                    case "1" -> listarContas();
                    case "2" -> consultarSaldo(sc);
                    case "3" -> depositar(sc);
                    case "4" -> sacar(sc);
                    case "5" -> transferir(sc);
                    case "6" -> aplicarJuros(sc);
                    case "7" -> congelar(sc);
                    case "8" -> fecharConta(sc);
                    case "9" -> extratoSimplificado();
                    case "0" -> loop = false;
                    default -> System.out.println("Opção inválida.");
                }
            } catch (Exception e) {
                System.out.println("⚠️  Erro: " + e.getMessage());
            }
            if (loop) {
                System.out.println("\nPressione ENTER para continuar...");
                sc.nextLine();
            }
        }
        System.out.println("\nAté mais! 👋");
    }

    private void printHeader() {
        System.out.println("\n======================================");
        System.out.println("      🏦  Banco Demo – Console");
        System.out.println("======================================");
    }

    private void printMenu() {
        System.out.println("""
            1) Listar contas
            2) Consultar saldo
            3) Depositar
            4) Sacar
            5) Transferir
            6) Aplicar juros diário (somente saldo negativo)
            7) Congelar conta
            8) Fechar conta
            9) Extrato simplificado (ledger)
            0) Sair
            """);
    }

    private void listarContas() {
        System.out.println("\nContas cadastradas:");
        for (var a : accounts.findAll()) {
            System.out.printf("- %s | saldo: %s | estado: %s%n",
                    a.id().value(), a.balance(), a.status());
        }
    }

    private Account pedirConta(Scanner sc, String label) {
        System.out.print(label + " (UUID): ");
        var id = UUID.fromString(sc.nextLine().trim());
        return accounts.findById(new AccountId(id));
    }

    private Money pedirValor(Scanner sc, String label) {
        System.out.print(label + " (ex: 123.45): ");
        var v = Double.parseDouble(sc.nextLine().trim());
        return Money.of(v, CURRENCY);
    }

    private void consultarSaldo(Scanner sc) {
        var a = pedirConta(sc, "Conta");
        System.out.printf("Saldo de %s: %s | estado: %s%n", a.id().value(), a.balance(), a.status());
    }

    private void depositar(Scanner sc) {
        var a = pedirConta(sc, "Conta");
        var v = pedirValor(sc, "Valor do depósito");
        a.deposit(v);
        accounts.save(a);
        System.out.println("✅ Depósito realizado. Novo saldo: " + a.balance());
    }

    private void sacar(Scanner sc) {
        var a = pedirConta(sc, "Conta");
        var v = pedirValor(sc, "Valor do saque");
        a.withdraw(v);
        accounts.save(a);
        System.out.println("✅ Saque realizado. Novo saldo: " + a.balance());
    }

    private void transferir(Scanner sc) {
        System.out.println("Transferência:");
        var from = pedirConta(sc, "Conta origem");
        var to = pedirConta(sc, "Conta destino");
        var v = pedirValor(sc, "Valor da transferência");
        var opId = transferService.transfer(from.id(), to.id(), v, CURRENCY);
        System.out.println("✅ Transferência OK. Operation ID: " + opId);
        System.out.println("Saldo origem: " + accounts.findById(from.id()).balance());
        System.out.println("Saldo destino: " + accounts.findById(to.id()).balance());
    }

    private void aplicarJuros(Scanner sc) {
        var a = pedirConta(sc, "Conta");
        System.out.print("Taxa diária (ex: 0.01 = 1%): ");
        var rate = Double.parseDouble(sc.nextLine().trim());
        a.applyDailyInterest(rate, Clock.systemDefaultZone());
        accounts.save(a);
        System.out.println("✅ Juros aplicado (se aplicável). Saldo: " + a.balance());
    }

    private void congelar(Scanner sc) {
        var a = pedirConta(sc, "Conta");
        a.freeze();
        accounts.save(a);
        System.out.println("Conta congelada.");
    }

    private void fecharConta(Scanner sc) {
        var a = pedirConta(sc, "Conta");
        a.close();
        accounts.save(a);
        System.out.println("Conta fechada.");
    }

    private void extratoSimplificado() {
        System.out.println("\nÚltimas transações (simplificadas):");
        for (Transaction tx : ledger.all()) {
            System.out.printf("- %s @ %s | %s | lançamentos: %d%n",
                    tx.operationId(), tx.at(), tx.type(), tx.entries().size());
        }
    }

    public static void main(String[] args) {
        new ConsoleApp().run();
    }
}
