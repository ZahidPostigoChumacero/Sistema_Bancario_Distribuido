package com.banknode.service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class TransactionService {

    private final AccountService accountService;
    private final RestTemplate restTemplate = new RestTemplate();

    public TransactionService(AccountService accountService) {
        this.accountService = accountService;
    }

    public void localTransfer(String fromAccount, String toAccount, double amount) throws IOException {
        accountService.applyDelta(fromAccount, -amount);
        accountService.applyDelta(toAccount, amount);
    }

    public void crossBankTransfer(String fromAccount,
                                  String toAccount,
                                  double amount,
                                  String targetBankUrl) throws IOException {

        // 1. Debitar cuenta local (banco origen)
        accountService.applyDelta(fromAccount, -amount);

        // 2. Construir payload para el banco destino
        Map<String, Object> body = new HashMap<>();
        // En el banco destino será una transferencia local hacia toAccount
        body.put("fromAccount", toAccount); // puede ser una cuenta "Banco" si quieres
        body.put("toAccount", toAccount);
        body.put("amount", amount);

        // 3. Llamar al endpoint del banco destino
        String endpoint = targetBankUrl + "/transactions/local";
        restTemplate.postForEntity(endpoint, body, Void.class);
    }
}
