package ch.admin.bazg.prezius.register.adapter.out.s3;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("adapter.s3.register")
record MarkImageS3Properties(
        @NotBlank String bucketName
) {}
