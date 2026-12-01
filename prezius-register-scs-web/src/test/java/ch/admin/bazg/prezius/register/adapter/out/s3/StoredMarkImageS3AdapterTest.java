package ch.admin.bazg.prezius.register.adapter.out.s3;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StoredMarkImageS3AdapterTest {

    private static final String BUCKET_NAME = "prezius";

    @Mock
    private S3Client s3Client;

    @Mock
    private MarkImageS3Properties markImageS3Properties;

    @InjectMocks
    private StoredMarkImageS3Adapter adapterUnderTest;

    @Test
    void given_imageExistsInS3_when_imageExists_then_returnTrue() {
        when(markImageS3Properties.bucketName()).thenReturn(BUCKET_NAME);
        when(s3Client.headObject(any(HeadObjectRequest.class))).thenReturn(HeadObjectResponse.builder().build());

        final boolean result = adapterUnderTest.imageExists(MarkType.RESPONSIBILITY_MARK, 100042L);

        assertThat(result).isTrue();
        final var requestCaptor = ArgumentCaptor.forClass(HeadObjectRequest.class);
        verify(s3Client).headObject(requestCaptor.capture());
        assertThat(requestCaptor.getValue().bucket()).isEqualTo(BUCKET_NAME);
        assertThat(requestCaptor.getValue().key()).isEqualTo("register/mark-images/RESPONSIBILITY_MARK/100042");
    }

    @Test
    void given_imageNotInS3_when_imageExists_then_returnFalse() {
        when(markImageS3Properties.bucketName()).thenReturn(BUCKET_NAME);
        when(s3Client.headObject(any(HeadObjectRequest.class))).thenThrow(NoSuchKeyException.builder().build());

        final boolean result = adapterUnderTest.imageExists(MarkType.RESPONSIBILITY_MARK, 100042L);

        assertThat(result).isFalse();
    }

    @Test
    void given_imageExistsInS3_when_fetch_then_returnImageFile() {
        final var imageContent = new byte[]{10, 20, 30};
        when(markImageS3Properties.bucketName()).thenReturn(BUCKET_NAME);
        when(s3Client.getObjectAsBytes(any(GetObjectRequest.class)))
                .thenReturn(ResponseBytes.fromByteArray(GetObjectResponse.builder().contentType("image/png").build(), imageContent));

        final Optional<MarkImageFile> result = adapterUnderTest.fetch(MarkType.RESPONSIBILITY_MARK, 100042L);

        assertThat(result).isPresent();
        assertThat(result.get().content()).isEqualTo(imageContent);
        assertThat(result.get().contentType()).isEqualTo("image/png");
        final var requestCaptor = ArgumentCaptor.forClass(GetObjectRequest.class);
        verify(s3Client).getObjectAsBytes(requestCaptor.capture());
        assertThat(requestCaptor.getValue().bucket()).isEqualTo(BUCKET_NAME);
        assertThat(requestCaptor.getValue().key()).isEqualTo("register/mark-images/RESPONSIBILITY_MARK/100042");
    }

    @Test
    void given_imageNotInS3_when_fetch_then_returnEmpty() {
        when(markImageS3Properties.bucketName()).thenReturn(BUCKET_NAME);
        when(s3Client.getObjectAsBytes(any(GetObjectRequest.class)))
                .thenThrow(NoSuchKeyException.builder().build());

        final Optional<MarkImageFile> result = adapterUnderTest.fetch(MarkType.RESPONSIBILITY_MARK, 100042L);

        assertThat(result).isEmpty();
    }
}
