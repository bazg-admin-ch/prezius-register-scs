package ch.admin.bazg.prezius.register.domain.legacy;

import java.time.LocalDate;

public interface Registrierung {
    LocalDate getEintrag();
    LocalDate getGeloescht();
    LocalDate getVerfall();
}
