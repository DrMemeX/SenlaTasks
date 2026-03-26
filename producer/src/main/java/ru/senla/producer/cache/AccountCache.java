package ru.senla.producer.cache;

import org.springframework.stereotype.Component;
import ru.senla.producer.entity.Account;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AccountCache {

    private final Map<Long, Account> accounts = new ConcurrentHashMap<>();
    private volatile boolean initialized = false;

    public void putAll(Collection<Account> accountList) {
        accounts.clear();
        for (Account account : accountList) {
            accounts.put(account.getId(), account);
        }
        initialized = true;
    }

    public Account getById(Long id) {
        return accounts.get(id);
    }

    public List<Long> getAllIds() {
        return new ArrayList<>(accounts.keySet());
    }

    public int size() {
        return accounts.size();
    }

    public boolean isInitialized() {
        return initialized;
    }
}