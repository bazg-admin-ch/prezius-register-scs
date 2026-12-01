package ch.admin.bazg.prezius.register.domain.persisted;

import java.time.LocalDateTime;

public interface HasTimestamps {

    LocalDateTime getModifiedAt();
    LocalDateTime getCreatedAt();
}
