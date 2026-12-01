package ch.admin.bazg.prezius.register.application.implementation.query;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.out.CheckStoredMarkImagePort;
import ch.admin.bazg.prezius.register.application.ports.out.FetchStoredMarkImagePort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.exception.MarkImageNotFoundException;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class GetMarkImageHandlerIT extends ITBase {

    private static final MarkType MARK_TYPE = MarkType.RESPONSIBILITY_MARK;
    private static final long SEQUENCE_NUMBER = 42L;

    private final GetMarkImageHandler handlerUnderTest;

    @MockitoBean
    private CheckStoredMarkImagePort checkStoredMarkImagePort;

    @MockitoBean
    private FetchStoredMarkImagePort fetchStoredMarkImagePort;

    @Test
    void given_imageExistsInS3_when_getImage_then_returnImageFile() {
        final var imageFile = new MarkImageFile(new byte[]{1, 2, 3, 4, 5}, "image/png");
        when(fetchStoredMarkImagePort.fetch(MARK_TYPE, SEQUENCE_NUMBER)).thenReturn(Optional.of(imageFile));

        final MarkImageFile result = handlerUnderTest.getImage(MARK_TYPE, SEQUENCE_NUMBER);

        assertThat(result).isEqualTo(imageFile);
    }

    @Test
    void given_imageNotInS3_when_getImage_then_throwMarkImageNotFoundException() {
        when(fetchStoredMarkImagePort.fetch(MARK_TYPE, SEQUENCE_NUMBER)).thenReturn(Optional.empty());

        assertThrows(MarkImageNotFoundException.class, () -> handlerUnderTest.getImage(MARK_TYPE, SEQUENCE_NUMBER));
    }
}
