package ru.senla.consumer.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.senla.consumer.dto.TransferEvent;
import ru.senla.consumer.service.TransferProcessingService;

import java.util.List;

@Component
public class TransferConsumer {

    private static final Logger log = LoggerFactory.getLogger(TransferConsumer.class);

    private final TransferProcessingService transferProcessingService;

    public TransferConsumer(TransferProcessingService transferProcessingService) {
        this.transferProcessingService = transferProcessingService;
    }

    @KafkaListener(topics = "${topic.transfer}", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(List<TransferEvent> events) {
        log.info("Получена пачка сообщений, size={}", events.size());

        for (TransferEvent event : events) {
            if (event == null) {
                log.warn("Пропущено null-сообщение из пачки");
                continue;
            }

            log.info("Начата обработка сообщения: transferId={}, from={}, to={}, amount={}",
                    event.getTransferId(),
                    event.getFromAccountId(),
                    event.getToAccountId(),
                    event.getAmount());

            transferProcessingService.process(event);
        }
    }
}