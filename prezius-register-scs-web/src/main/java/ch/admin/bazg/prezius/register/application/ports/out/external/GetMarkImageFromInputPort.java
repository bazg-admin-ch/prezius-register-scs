package ch.admin.bazg.prezius.register.application.ports.out.external;

import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;

import java.util.UUID;

public interface GetMarkImageFromInputPort {

    MarkImageFile getMarkImage(UUID applicationId);
}
