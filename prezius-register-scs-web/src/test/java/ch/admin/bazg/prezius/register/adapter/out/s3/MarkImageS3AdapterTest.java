package ch.admin.bazg.prezius.register.adapter.out.s3;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MarkImageS3AdapterTest {

    private static final String BUCKET_NAME = "prezius";

    @Mock
    private S3Client s3Client;

    @InjectMocks
    private MarkImageS3Adapter adapterUnderTest;

    @Mock
    private MarkImageS3Properties markImageS3Properties;

    @Test
    void shouldStoreMarkImageWithCorrectKeyAndBucket() {
        final var imageContent = new byte[]{10, 20, 30};
        final var markImageFile = new MarkImageFile(imageContent, "image/png");
        when(markImageS3Properties.bucketName()).thenReturn(BUCKET_NAME);

        adapterUnderTest.store(markImageFile, MarkType.RESPONSIBILITY_MARK, 100042L);

        final var requestCaptor = ArgumentCaptor.forClass(PutObjectRequest.class);
        verify(s3Client).putObject(requestCaptor.capture(), any(RequestBody.class));

        final var capturedRequest = requestCaptor.getValue();
        assertThat(capturedRequest.bucket()).isEqualTo(BUCKET_NAME);
        assertThat(capturedRequest.key()).isEqualTo("register/mark-images/RESPONSIBILITY_MARK/100042");
        assertThat(capturedRequest.contentType()).isEqualTo("image/png");
    }

    @Test
    void shouldPropagateExceptionWhenS3Fails() {
        final var markImageFile = new MarkImageFile(new byte[]{1}, "image/png");
        when(markImageS3Properties.bucketName()).thenReturn(BUCKET_NAME);
        when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenThrow(new RuntimeException("S3 unavailable"));

        assertThatThrownBy(() -> adapterUnderTest.store(markImageFile, MarkType.RESPONSIBILITY_MARK, 100001L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("S3 unavailable");
    }

    @Test
    void shouldBuildCorrectObjectKey() {
        assertThat(MarkImageS3Adapter.buildObjectKey(MarkType.RESPONSIBILITY_MARK, 100001L))
                .isEqualTo("register/mark-images/RESPONSIBILITY_MARK/100001");
        assertThat(MarkImageS3Adapter.buildObjectKey(MarkType.MELTERS_MARK, 200050L))
                .isEqualTo("register/mark-images/MELTERS_MARK/200050");
    }

}
