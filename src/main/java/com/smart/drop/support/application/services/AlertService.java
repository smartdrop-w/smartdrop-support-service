package com.smart.drop.support.application.services;

import com.smart.drop.support.domain.model.entities.Alert;
import com.smart.drop.support.domain.model.repositories.AlertRepository;
import com.smart.drop.support.infrastructure.outbox.OutboxEventEntity;
import com.smart.drop.support.infrastructure.outbox.OutboxEventJpaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AlertService {

    private final AlertRepository alertRepository;
    private final OutboxEventJpaRepository outboxRepository;

    public AlertService(AlertRepository alertRepository) {
        this(alertRepository, null);
    }

    @Autowired
    public AlertService(AlertRepository alertRepository, OutboxEventJpaRepository outboxRepository) {
        this.alertRepository = alertRepository;
        this.outboxRepository = outboxRepository;
    }

    public Alert createAlert(Integer userId, String type, String title, String description) {
        Alert saved = alertRepository.save(Alert.create(userId, type, title, description));
        if (outboxRepository != null) {
            String payload = "{\"alertId\":" + saved.alertId()
                    + ",\"userId\":" + saved.userId()
                    + ",\"type\":\"" + escapeJson(saved.type())
                    + "\",\"title\":\"" + escapeJson(saved.title()) + "\"}";
            outboxRepository.save(new OutboxEventEntity("ALERT_CREATED", payload));
        }
        return saved;
    }

    @Transactional(readOnly = true)
    public Optional<Alert> getById(Integer alertId) {
        return alertRepository.findById(alertId);
    }

    @Transactional(readOnly = true)
    public List<Alert> getByUserId(Integer userId) {
        return alertRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Alert> getAll() {
        return alertRepository.findAll();
    }

    public Alert resolveAlert(Integer alertId) {
        Alert current = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found: " + alertId));

        return alertRepository.save(current.resolve());
    }

    public void deleteById(Integer alertId) {
        alertRepository.deleteById(alertId);
    }

    private String escapeJson(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
