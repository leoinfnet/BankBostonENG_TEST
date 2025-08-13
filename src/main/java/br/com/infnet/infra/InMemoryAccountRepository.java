package br.com.infnet.infra;

import br.com.infnet.model.Account;
import br.com.infnet.model.AccountId;
import br.com.infnet.model.AccountRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class InMemoryAccountRepository implements AccountRepository {
    private final List<Account> data = new ArrayList<>();

    public InMemoryAccountRepository(List<Account> seed) {
        if (seed != null) data.addAll(seed);
    }

    @Override
    public Account findById(AccountId id) {
        return data.stream()
                .filter(a -> a.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Conta não encontrada: " + id));
    }

    @Override
    public void save(Account account) {
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).id().equals(account.id())) {
                data.set(i, account);
                return;
            }
        }
        data.add(account);
    }
    public List<Account> findAll() { return List.copyOf(data); }
}
