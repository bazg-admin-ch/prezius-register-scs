package ch.admin.bazg.prezius.register.adapter.out.s3;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.out.StoreMarkImagePort;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Slf4j
@Component
@RequiredArgsConstructor
class MarkImageS3Adapter implements StoreMarkImagePort {

    private static final String OBJECT_KEY_PREFIX = "register/mark-images";

    private final S3Client s3Client;
    private final MarkImageS3Properties markImageS3Properties;

    @Override
    public void store(final MarkImageFile markImageFile, final MarkType markType, final long shabSequenceNumber) {
        final String objectKey = buildObjectKey(markType, shabSequenceNumber);
        log.info("Storing mark image to S3: bucket={}, key={}", markImageS3Properties.bucketName(), objectKey);

        final var putObjectRequest = PutObjectRequest.builder()
                .bucket(markImageS3Properties.bucketName())
                .key(objectKey)
                .contentType(markImageFile.contentType())
                .build();

        s3Client.putObject(putObjectRequest, RequestBody.fromBytes(markImageFile.content()));
        log.info("Successfully stored mark image to S3: key={}", objectKey);
    }

    static String buildObjectKey(final MarkType markType, final long shabSequenceNumber) {
        return "%s/%s/%d".formatted(OBJECT_KEY_PREFIX, markType.name(), shabSequenceNumber);
    }
}
