package ch.admin.bazg.prezius.register.application.ports.out;

import ch.admin.bazg.prezius.common.domain.register.MarkType;

public interface CheckStoredMarkImagePort {

    boolean imageExists(MarkType markType, long shabSequenceNumber);
}
