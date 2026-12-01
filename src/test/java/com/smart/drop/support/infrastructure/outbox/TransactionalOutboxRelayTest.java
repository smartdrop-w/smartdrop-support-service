package com.smart.drop.support.infrastructure.outbox;

import com.smart.drop.support.domain.model.ports.SmsServicePort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - Patrón Transactional Outbox Relay (Java 21)")
class TransactionalOutboxRelayTest {

    @Mock
    private OutboxEventJpaRepository outboxRepository;

    @Mock
    private SmsServicePort smsServicePort;

    @InjectMocks
    private TransactionalOutboxRelay relay;

    @Test
    @DisplayName("Debe despachar eventos PENDING y marcarlos PROCESSED")
    void shouldDispatchPendingEventAndMarkProcessed() {
        OutboxEventEntity event = new OutboxEventEntity("ALERT_CREATED", "{\"alertId\":10}");
        when(outboxRepository.findTop50ByStatusOrderByOccurredOnUtcAsc("PENDING")).thenReturn(List.of(event));

        int processed = relay.processPendingEvents();

        assertThat(processed).isEqualTo(1);
        assertThat(event.getStatus()).isEqualTo("PROCESSED");
        assertThat(event.getProcessedOnUtc()).isNotNull();
        verify(smsServicePort).sendSms(anyString(), contains("ALERT_CREATED"));
        verify(outboxRepository).save(event);
    }

    @Test
    @DisplayName("Debe mantener el evento en PENDING e incrementar retryCount si el adaptador falla")
    void shouldKeepPendingAndIncrementRetryOnFailure() {
        OutboxEventEntity event = new OutboxEventEntity("ALERT_CREATED", "{\"alertId\":11}");
        when(outboxRepository.findTop50ByStatusOrderByOccurredOnUtcAsc("PENDING")).thenReturn(List.of(event));
        when(smsServicePort.sendSms(anyString(), anyString())).thenThrow(new RuntimeException("Twilio timeout"));

        int processed = relay.processPendingEvents();

        assertThat(processed).isEqualTo(0);
        assertThat(event.getStatus()).isEqualTo("PENDING");
        assertThat(event.getRetryCount()).isEqualTo(1);
        assertThat(event.getLastError()).contains("Twilio timeout");
        verify(outboxRepository).save(event);
    }
}
