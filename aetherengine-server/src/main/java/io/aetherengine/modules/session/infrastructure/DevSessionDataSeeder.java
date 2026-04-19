package io.aetherengine.modules.session.infrastructure;

import io.aetherengine.modules.session.domain.SessionLifecycle;
import io.aetherengine.shared.ids.IdGenerator;
import io.aetherengine.shared.time.TimeProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.Instant;

@Configuration
@Profile("dev")
public class DevSessionDataSeeder {

    @Bean
    CommandLineRunner seedSessions(RoomRepository roomRepository,
                                   SessionRepository sessionRepository,
                                   IdGenerator idGenerator,
                                   TimeProvider timeProvider) {
        return args -> {
            if (sessionRepository.count() > 0) {
                return;
            }

            Instant now = timeProvider.now();

            RoomEntity alphaRoom = roomRepository.save(RoomEntity.create(
                    idGenerator.nextId(),
                    "Arena Alpha",
                    8,
                    now.minusSeconds(300)
            ));

            RoomEntity betaRoom = roomRepository.save(RoomEntity.create(
                    idGenerator.nextId(),
                    "Dungeon Beta",
                    4,
                    now.minusSeconds(120)
            ));

            sessionRepository.save(SessionEntity.create(
                    idGenerator.nextId(),
                    alphaRoom,
                    SessionLifecycle.ACTIVE,
                    now.minusSeconds(300)
            ));

            sessionRepository.save(SessionEntity.create(
                    idGenerator.nextId(),
                    betaRoom,
                    SessionLifecycle.ACTIVE,
                    now.minusSeconds(120)
            ));
        };
    }
}
