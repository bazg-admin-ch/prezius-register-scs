package ch.admin.bazg.prezius.register.application.ports.out;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;

import java.util.Optional;

public interface FetchStoredMarkImagePort {

    Optional<MarkImageFile> fetch(MarkType markType, long shabSequenceNumber);
}
