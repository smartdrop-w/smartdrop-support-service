package com.smart.drop.support.infrastructure.outbox;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OutboxEventJpaRepository extends JpaRepository<OutboxEventEntity, String> {
    List<OutboxEventEntity> findTop50ByStatusOrderByOccurredOnUtcAsc(String status);
}
