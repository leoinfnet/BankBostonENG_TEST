package br.com.infnet.model;

public interface AccountRepository {
    Account findById(AccountId id);
    void save(Account account);
}
