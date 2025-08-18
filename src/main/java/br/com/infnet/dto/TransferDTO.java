package br.com.infnet.dto;

import br.com.infnet.model.AccountId;
import br.com.infnet.model.Money;

public record TransferDTO(AccountId from, AccountId to, Money amount, String currency) {
}
