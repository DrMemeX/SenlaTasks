package ru.senla.producer.init;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.senla.producer.cache.AccountCache;
import ru.senla.producer.entity.Account;
import ru.senla.producer.repository.AccountRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class AccountDataInitializer implements CommandLineRunner {

    private final AccountRepository accountRepository;
    private final AccountCache accountCache;

    public AccountDataInitializer(AccountRepository accountRepository, AccountCache accountCache) {
        this.accountRepository = accountRepository;
        this.accountCache = accountCache;
    }

    @Override
    public void run(String... args) {
        List<Account> accounts;

        if (accountRepository.count() == 0) {
            accounts = new ArrayList<>();

            for (int i = 0; i < 1000; i++) {
                accounts.add(new Account(new BigDecimal("10000.00")));
            }

            accounts = accountRepository.saveAll(accounts);
            System.out.println("Создано 1000 счетов.");
        } else {
            accounts = accountRepository.findAll();
            System.out.println("Счета уже существуют. Загружены из БД.");
        }

        accountCache.putAll(accounts);
        System.out.println("В локальный Map загружено счетов: " + accountCache.size());
    }
}