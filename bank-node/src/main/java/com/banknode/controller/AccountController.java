package com.banknode.controller;

import com.banknode.model.Account;
import com.banknode.service.AccountService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;

@RestController
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/accounts")
    public Collection<Account> getAllAccounts() {
        return accountService.getAllAccounts();
    }
}
