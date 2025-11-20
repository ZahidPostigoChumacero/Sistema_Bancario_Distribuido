package com.banknode.service;

import java.io.IOException;
import java.util.Collection;

import org.springframework.stereotype.Service;

import com.banknode.model.Account;
import com.banknode.repository.FileAccountRepository;

@Service
public class AccountService {

    private final FileAccountRepository repository;

    public AccountService(FileAccountRepository repository) {
        this.repository = repository;
    }

    /**
     * Obtiene una cuenta por su ID o lanza excepción si no existe.
     */
    public Account getAccountOrThrow(String accountId) {
        return repository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada: " + accountId));
    }

    /**
     * Aplica un cambio (delta) al saldo de una cuenta.
     * Delta puede ser positivo (depósito) o negativo (retiro).
     */
    public void applyDelta(String accountId, double delta) throws IOException {
        Account acc = getAccountOrThrow(accountId);
        double newBalance = acc.getBalance() + delta;
        if (newBalance < 0) {
            throw new RuntimeException("Saldo insuficiente en cuenta " + accountId);
        }
        acc.setBalance(newBalance);
        repository.update(acc);
    }

    /**
     * Devuelve todas las cuentas cargadas desde el archivo CSV.
     * Se usa para el endpoint GET /accounts consumido por la interfaz React.
     */
    public Collection<Account> getAllAccounts() {
        return repository.findAll();
    }
}
