package ch.admin.bazg.prezius.register.application.implementation.query;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetMarkImageQuery;
import ch.admin.bazg.prezius.register.application.ports.out.FetchStoredMarkImagePort;
import ch.admin.bazg.prezius.register.domain.exception.MarkImageNotFoundException;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class GetMarkImageHandler implements GetMarkImageQuery {

    private final FetchStoredMarkImagePort fetchStoredMarkImagePort;

    @Override
    public MarkImageFile getImage(final MarkType markType, final long shabSequenceNumber) {
        return fetchStoredMarkImagePort.fetch(markType, shabSequenceNumber)
                                      .orElseThrow(() -> new MarkImageNotFoundException(markType, shabSequenceNumber));
    }
}
