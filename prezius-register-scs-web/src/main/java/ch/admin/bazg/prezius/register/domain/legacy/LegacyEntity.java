package ch.admin.bazg.prezius.register.domain.legacy;

import java.time.LocalDate;

@SuppressWarnings("java:S119")
public abstract class LegacyEntity<ID> {

    public abstract ID getId();
    public abstract LocalDate getDm();
    public LocalDate getModifiedAt() {
        return getDm();
    }
}
