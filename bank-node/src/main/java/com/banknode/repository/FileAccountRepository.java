package com.banknode.repository;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.banknode.model.Account;

import jakarta.annotation.PostConstruct;

@Repository
public class FileAccountRepository {

    @Value("${bank.accounts.file:accounts.csv}")
    private String accountsFilePath;

    // Mapa en memoria: idCuenta -> Account
    private final Map<String, Account> accounts = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() throws IOException {
        loadFromFile();
    }

    private void loadFromFile() throws IOException {
        File file = new File(accountsFilePath);
        if (!file.exists()) {
            System.out.println("Archivo de cuentas no encontrado: " + accountsFilePath);
            return;
        }
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { // saltar cabecera
                    first = false;
                    continue;
                }
                String[] parts = line.split(";");
                if (parts.length < 4) {
                    continue;
                }

                Account acc = new Account(
                        parts[0].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        Double.parseDouble(parts[3].trim())
                );
                accounts.put(acc.getAccountId(), acc);
            }
        }
    }

    private void saveToFile() throws IOException {
        File file = new File(accountsFilePath);
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {

            pw.println("idCuenta;idCliente;moneda;saldo");
            for (Account acc : accounts.values()) {
                pw.printf("%s;%s;%s;%.2f%n",
                        acc.getAccountId(),
                        acc.getClientId(),
                        acc.getCurrency(),
                        acc.getBalance()
                );
            }
        }
    }

    public synchronized Optional<Account> findById(String accountId) {
        return Optional.ofNullable(accounts.get(accountId));
    }

    public synchronized void update(Account account) throws IOException {
        accounts.put(account.getAccountId(), account);
        saveToFile();
    }

    public synchronized java.util.Collection<Account> findAll() {
    return new java.util.ArrayList<>(accounts.values());
    }

}
