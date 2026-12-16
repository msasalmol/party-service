package com.tmf.bss.party.outbox;

import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;

public record OutboxEventPublishTask(OutboxEvent event, CompletableFuture<SendResult<String, String>> future) {
}
