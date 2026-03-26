package ru.senla.consumer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.senla.consumer.entity.Transfer;

public interface TransferRepository extends JpaRepository<Transfer, Long> {
    boolean existsByTransferId(Long transferId);
}