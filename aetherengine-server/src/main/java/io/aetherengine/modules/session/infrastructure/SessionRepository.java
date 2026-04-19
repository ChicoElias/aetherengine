package io.aetherengine.modules.session.infrastructure;

import io.aetherengine.modules.session.domain.SessionLifecycle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SessionRepository extends JpaRepository<SessionEntity, String> {

    List<SessionEntity> findByLifecycleOrderByCreatedAtDesc(SessionLifecycle lifecycle);

    long countByLifecycle(SessionLifecycle lifecycle);
}
