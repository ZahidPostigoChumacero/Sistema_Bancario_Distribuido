package com.banknode.model;

import lombok.Data;

@Data
public class TransferRequest {

    private String fromAccount;
    private String toAccount;
    private double amount;
    private String targetBankUrl; // URL del banco destino si es interbancaria
}
