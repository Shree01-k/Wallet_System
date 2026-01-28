package com.wallet.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class TransferRequest {
    private Long toWalletId;
    private Double amount;
    // getters & setters
}
