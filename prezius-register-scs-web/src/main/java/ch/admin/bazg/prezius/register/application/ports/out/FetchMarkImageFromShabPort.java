package ch.admin.bazg.prezius.register.application.ports.out;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;

public interface FetchMarkImageFromShabPort {

    MarkImageFile fetchImage(String imageUrl);
}
