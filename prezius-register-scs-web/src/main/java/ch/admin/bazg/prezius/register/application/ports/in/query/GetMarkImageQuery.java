package ch.admin.bazg.prezius.register.application.ports.in.query;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;

public interface GetMarkImageQuery {

    MarkImageFile getImage(MarkType markType, long shabSequenceNumber);
}
