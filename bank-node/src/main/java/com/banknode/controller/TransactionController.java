package com.banknode.controller;

import java.io.IOException;
import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.banknode.service.TransactionService;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/local")
    public void local(@RequestBody Map<String, Object> payload) throws IOException {
        String fromAccount = (String) payload.get("fromAccount");
        String toAccount   = (String) payload.get("toAccount");
        double amount      = ((Number) payload.get("amount")).doubleValue();

        transactionService.localTransfer(fromAccount, toAccount, amount);
    }

    @PostMapping("/cross")
    public void cross(@RequestBody Map<String, Object> payload) throws IOException {
        String fromAccount   = (String) payload.get("fromAccount");
        String toAccount     = (String) payload.get("toAccount");
        double amount        = ((Number) payload.get("amount")).doubleValue();
        String targetBankUrl = (String) payload.get("targetBankUrl");

        transactionService.crossBankTransfer(fromAccount, toAccount, amount, targetBankUrl);
    }

    @PostMapping("/deposit")
    public void deposit(@RequestBody Map<String, Object> payload) throws IOException {
        String toAccount = (String) payload.get("toAccount");
        double amount    = ((Number) payload.get("amount")).doubleValue();

        transactionService.deposit(toAccount, amount);
    }
}
