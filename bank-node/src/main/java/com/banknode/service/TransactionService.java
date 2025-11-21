package com.banknode.service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.banknode.ra.RicartAgrawalaService;

@Service
public class TransactionService {

    private final AccountService accountService;
    private final RicartAgrawalaService raService;
    private final RestTemplate restTemplate = new RestTemplate();

    @Autowired
    public TransactionService(AccountService accountService,
                              RicartAgrawalaService raService) {
        this.accountService = accountService;
        this.raService = raService;
    }

    /**
     * Transferencia local dentro del mismo banco.
     */
    public void localTransfer(String fromAccount,
                              String toAccount,
                              double amount) throws IOException {

        // Sección crítica distribuida (Ricart & Agrawala)
        raService.requestCriticalSection();
        try {
            accountService.applyDelta(fromAccount, -amount); // debita
            accountService.applyDelta(toAccount, amount);    // acredita
        } finally {
            raService.releaseCriticalSection();
        }
    }

    /**
     * Transferencia interbancaria:
     * - Este banco (origen) DEBITA.
     * - El banco destino solo RECIBE un depósito.
     */
    public void crossBankTransfer(String fromAccount,
                                  String toAccount,
                                  double amount,
                                  String targetBankUrl) throws IOException {

        // 1. Sección crítica en el banco origen
        raService.requestCriticalSection();
        try {
            accountService.applyDelta(fromAccount, -amount);
        } finally {
            raService.releaseCriticalSection();
        }

        // 2. Enviar depósito al banco destino
        Map<String, Object> body = new HashMap<>();
        body.put("toAccount", toAccount);
        body.put("amount", amount);

        String endpoint = targetBankUrl + "/transactions/deposit";
        restTemplate.postForEntity(endpoint, body, Void.class);
    }

    /**
     * Depósito local, usado cuando otro banco nos envía una transferencia.
     */
    public void deposit(String toAccount, double amount) throws IOException {
        raService.requestCriticalSection();
        try {
            accountService.applyDelta(toAccount, amount);
        } finally {
            raService.releaseCriticalSection();
        }
    }
}
