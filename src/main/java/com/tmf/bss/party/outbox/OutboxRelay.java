package com.tmf.bss.party.outbox;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class OutboxRelay {
    private static final Logger logger = LoggerFactory.getLogger(OutboxRelay.class);

    private static final long KAFKA_SEND_TIMEOUT_SECONDS = 5L;

    private final OutboxEventRepository eventRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topicName;
    private final int batchSize;
    private final int maxAttempts;

    public OutboxRelay(OutboxEventRepository eventRepository,
                       KafkaTemplate<String, String> kafkaTemplate,
                       @Value("${outbox.kafka.topic:party-events}") String topicName,
                       @Value("${outbox.polling.batch-size:10}") int batchSize,
                       @Value("${outbox.max-attempts:10}") int maxAttempts) {
        this.eventRepository = eventRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
        this.batchSize = batchSize;
        this.maxAttempts = maxAttempts;
    }

    private OutboxEventPublishTask dispatchToKafka(OutboxEvent event) {
        ProducerRecord<String, String> record = new ProducerRecord<>(
                topicName,
                event.getAggregateId().toString(),
                event.getPayload()
        );

        record.headers().add(
                new RecordHeader(
                        "X-Event-Id",
                        event.getId().toString().getBytes(StandardCharsets.UTF_8)
                ));

        try {
            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(record);
            return new OutboxEventPublishTask(event, future);
        } catch (Exception ex) {
            CompletableFuture<SendResult<String, String>> future = CompletableFuture.failedFuture(ex);
            return new OutboxEventPublishTask(event, future);
        }
    }


    @Transactional
    @Scheduled(fixedDelay = 1000)
    public void sendEvents() {
        List<OutboxEvent> pendingEvents = eventRepository.getPendingEvents(batchSize);
        if (pendingEvents.isEmpty()) return;

        List<OutboxEventPublishTask> tasks = pendingEvents.stream()
                .filter(e -> !e.isFailed())
                .map(this::dispatchToKafka).toList();

        for (OutboxEventPublishTask task : tasks) {
            OutboxEvent event = task.event();

            try {
                task.future().get(KAFKA_SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                task.event().markSent();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("Failed to publish outbox event {} (attempt {})", event.getId(), event.getAttempts(), e);
                return;
            } catch (ExecutionException | TimeoutException e) {
                event.recordFailure(maxAttempts);
                if (event.isFailed()) {
                    logger.error("Outbox event {} FAILED permanently after {} attempts", event.getId(), event.getAttempts(), e);
                } else {
                    logger.warn("Failed to publish outbox event {} (attempt {}/{})", event.getId(), event.getAttempts(), maxAttempts, e);
                }
            }
        }
    }
}
