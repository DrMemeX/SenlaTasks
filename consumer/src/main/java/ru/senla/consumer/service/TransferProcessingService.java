package ru.senla.consumer.service;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import ru.senla.consumer.dto.TransferEvent;
import ru.senla.consumer.entity.Account;
import ru.senla.consumer.entity.Transfer;
import ru.senla.consumer.enums.TransferStatus;
import ru.senla.consumer.repository.AccountRepository;
import ru.senla.consumer.repository.TransferRepository;

import java.util.Optional;

@Service
public class TransferProcessingService {

    private static final Logger log = LoggerFactory.getLogger(TransferProcessingService.class);

    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;

    public TransferProcessingService(AccountRepository accountRepository,
                                     TransferRepository transferRepository) {
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
    }

    @Transactional
    public void process(TransferEvent event) {

        if (transferRepository.existsByTransferId(event.getTransferId())) {
            log.warn("Сообщение уже было обработано ранее, пропуск: transferId={}", event.getTransferId());
            return;
        }

        Optional<Account> fromAccountOpt = accountRepository.findById(event.getFromAccountId());
        Optional<Account> toAccountOpt = accountRepository.findById(event.getToAccountId());

        if (fromAccountOpt.isEmpty() || toAccountOpt.isEmpty()) {
            log.warn("Ошибка валидации: один из счетов не найден. transferId={}", event.getTransferId());
            saveErrorTransfer(event);
            return;
        }

        Account fromAccount = fromAccountOpt.get();
        Account toAccount = toAccountOpt.get();

        if (fromAccount.getBalance().compareTo(event.getAmount()) < 0) {
            log.warn("Ошибка валидации: недостаточно средств на счете списания. transferId={}", event.getTransferId());
            saveErrorTransfer(event);
            return;
        }

        try {
            performTransfer(event, fromAccount, toAccount);
            log.info("Успешно обработано сообщение: transferId={}", event.getTransferId());
        } catch (Exception e) {
            log.error("Ошибка транзакции обработки: transferId={}, message={}",
                    event.getTransferId(),
                    e.getMessage(),
                    e);
            saveErrorTransfer(event);
        }
    }

    public void performTransfer(TransferEvent event, Account fromAccount, Account toAccount) {
        fromAccount.setBalance(fromAccount.getBalance().subtract(event.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(event.getAmount()));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        Transfer transfer = new Transfer(
                event.getTransferId(),
                event.getFromAccountId(),
                event.getToAccountId(),
                event.getAmount(),
                TransferStatus.READY
        );

        try {
            transferRepository.save(transfer);
        } catch (DataIntegrityViolationException e) {
            log.warn("Дубликат перевода, игнорируем: transferId={}", event.getTransferId());
        }
    }

    @Transactional
    public void saveErrorTransfer(TransferEvent event) {
        if (transferRepository.existsByTransferId(event.getTransferId())) {
            log.warn("ERROR-запись уже существует, повторно не сохраняем: transferId={}", event.getTransferId());
            return;
        }

        Transfer transfer = new Transfer(
                event.getTransferId(),
                event.getFromAccountId(),
                event.getToAccountId(),
                event.getAmount(),
                TransferStatus.ERROR
        );

        transferRepository.save(transfer);
        log.warn("Сохранена ERROR-запись перевода: transferId={}", event.getTransferId());
    }
}