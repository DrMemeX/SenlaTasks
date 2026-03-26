package ru.senla.producer.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.senla.producer.cache.AccountCache;
import ru.senla.producer.dto.TransferEvent;
import ru.senla.producer.kafka.TransferProducer;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class TransferGenerationService {

    private final AccountCache accountCache;
    private final TransferProducer transferProducer;

    public TransferGenerationService(AccountCache accountCache, TransferProducer transferProducer) {
        this.accountCache = accountCache;
        this.transferProducer = transferProducer;
    }

    @Scheduled(fixedDelay = 200)
    public void generateAndSendTransfer() {
        if (!accountCache.isInitialized()) {
            return;
        }

        if (accountCache.size() < 2) {
            return;
        }

        List<Long> accountIds = accountCache.getAllIds();

        Long fromAccountId = getRandomAccountId(accountIds);
        Long toAccountId = getRandomAccountId(accountIds);

        while (fromAccountId.equals(toAccountId)) {
            toAccountId = getRandomAccountId(accountIds);
        }

        BigDecimal amount = generateRandomAmount();
        Long transferId = ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE);
        TransferEvent event = new TransferEvent(
                transferId,
                fromAccountId,
                toAccountId,
                amount
        );

        transferProducer.send(event);
    }

    private Long getRandomAccountId(List<Long> accountIds) {
        int index = ThreadLocalRandom.current().nextInt(accountIds.size());
        return accountIds.get(index);
    }

    private BigDecimal generateRandomAmount() {
        double value = ThreadLocalRandom.current().nextDouble(1.0, 1000.0);
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }
}