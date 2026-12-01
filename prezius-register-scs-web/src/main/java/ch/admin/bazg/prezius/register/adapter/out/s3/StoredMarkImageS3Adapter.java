package ch.admin.bazg.prezius.register.adapter.out.s3;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.out.CheckStoredMarkImagePort;
import ch.admin.bazg.prezius.register.application.ports.out.FetchStoredMarkImagePort;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

import java.util.Objects;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
class StoredMarkImageS3Adapter implements CheckStoredMarkImagePort, FetchStoredMarkImagePort {

    private final S3Client s3Client;
    private final MarkImageS3Properties markImageS3Properties;

    @Override
    public boolean imageExists(final MarkType markType, final long shabSequenceNumber) {
        final String objectKey = MarkImageS3Adapter.buildObjectKey(markType, shabSequenceNumber);
        log.debug("Checking mark image existence in S3: bucket={}, key={}", markImageS3Properties.bucketName(), objectKey);

        final var headObjectRequest = HeadObjectRequest.builder()
                .bucket(markImageS3Properties.bucketName())
                .key(objectKey)
                .build();

        try {
            s3Client.headObject(headObjectRequest);
            return true;
        } catch (final NoSuchKeyException e) {
            return false;
        }
    }

    @Override
    public Optional<MarkImageFile> fetch(final MarkType markType, final long shabSequenceNumber) {
        final String objectKey = MarkImageS3Adapter.buildObjectKey(markType, shabSequenceNumber);
        log.info("Fetching mark image from S3: bucket={}, key={}", markImageS3Properties.bucketName(), objectKey);

        final var getObjectRequest = GetObjectRequest.builder()
                .bucket(markImageS3Properties.bucketName())
                .key(objectKey)
                .build();

        try {
            final var s3Response = s3Client.getObjectAsBytes(getObjectRequest);
            final byte[] bytes = s3Response.asByteArray();
            final String contentType = Objects.requireNonNullElse(
                    s3Response.response().contentType(), MediaType.IMAGE_PNG_VALUE);
            return Optional.of(new MarkImageFile(bytes, contentType));
        } catch (final NoSuchKeyException e) {
            return Optional.empty();
        }
    }
}
