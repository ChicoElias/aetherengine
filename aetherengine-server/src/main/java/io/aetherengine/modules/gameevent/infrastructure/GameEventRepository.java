package io.aetherengine.modules.gameevent.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameEventRepository extends JpaRepository<GameEventEntity, String> {

    List<GameEventEntity> findBySessionIdOrderByCreatedAtDesc(String sessionId);

    long countBySessionId(String sessionId);

    long count();
}

