package ru.senla.producer.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.senla.producer.dto.TransferEvent;

@Service
public class TransferProducer {

    private static final Logger log = LoggerFactory.getLogger(TransferProducer.class);

    private final KafkaTemplate<String, TransferEvent> kafkaTemplate;
    private final String transferTopic;

    public TransferProducer(KafkaTemplate<String, TransferEvent> kafkaTemplate,
                            @Value("${topic.transfer}") String transferTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.transferTopic = transferTopic;
    }

    public void send(TransferEvent event) {
        log.info("Начата отправка сообщения: transferId={}, from={}, to={}, amount={}",
                event.getTransferId(),
                event.getFromAccountId(),
                event.getToAccountId(),
                event.getAmount());

        kafkaTemplate.send(transferTopic, event.getFromAccountId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Сообщение отправлено: transferId={}, from={}, to={}, amount={}, partition={}, offset={}",
                                event.getTransferId(),
                                event.getFromAccountId(),
                                event.getToAccountId(),
                                event.getAmount(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    } else {
                        log.error("Ошибка отправки сообщения: transferId={}, message={}",
                                event.getTransferId(),
                                ex.getMessage(),
                                ex);
                    }
                });
    }
}