package br.com.infnet.model;

import java.util.Objects;
import java.util.UUID;

public class AccountId {
    private final UUID value;

    public AccountId(UUID value) {
        this.value = Objects.requireNonNull(value);
    }

    public static AccountId newId() { return new AccountId(UUID.randomUUID()); }
    public UUID value() { return value; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AccountId)) return false;
        return value.equals(((AccountId) o).value);
    }
    @Override public int hashCode() { return value.hashCode(); }
    @Override public String toString() { return value.toString(); }
}
