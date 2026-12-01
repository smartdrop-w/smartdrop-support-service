package com.smart.drop.support.infrastructure.outbox;

import com.smart.drop.support.domain.model.ports.SmsServicePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Worker Transactional Outbox (EIP) en Java 21 / Spring Boot.
 * Drena eventos PENDING de drop_support_db y garantiza entrega al menos una vez (at-least-once)
 * sin perder alertas ante fallos transitorios de red o del adaptador externo.
 */
@Component
public class TransactionalOutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(TransactionalOutboxRelay.class);

    private final OutboxEventJpaRepository outboxRepository;
    private final SmsServicePort smsServicePort;

    public TransactionalOutboxRelay(OutboxEventJpaRepository outboxRepository, SmsServicePort smsServicePort) {
        this.outboxRepository = outboxRepository;
        this.smsServicePort = smsServicePort;
    }

    // shortcut: single-instance polling without distributed lock; add ShedLock or SELECT FOR UPDATE SKIP LOCKED if scaling >1 replica.
    @Scheduled(fixedDelayString = "${smartdrop.outbox.poll-ms:15000}")
    @Transactional
    public int processPendingEvents() {
        List<OutboxEventEntity> pending = outboxRepository.findTop50ByStatusOrderByOccurredOnUtcAsc("PENDING");
        int processed = 0;

        for (OutboxEventEntity event : pending) {
            try {
                smsServicePort.sendSms("OPERATIONS_CHANNEL", "[" + event.getEventType() + "] " + event.getPayloadJson());
                event.markProcessed();
                outboxRepository.save(event);
                processed++;
            } catch (Exception ex) {
                event.recordFailure(ex.getMessage());
                outboxRepository.save(event);
                log.warn("[Outbox] Reintento pendiente para evento {} ({}): {}", event.getId(), event.getEventType(), ex.getMessage());
            }
        }
        return processed;
    }
}
