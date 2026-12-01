package ch.admin.bazg.prezius.register.domain.persisted.registration;

import com.fasterxml.uuid.Generators;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Builder(toBuilder = true)
@Embeddable
public class DocumentId {

    private static final int PDF_DOCUMENT_MAX_AGE_DAYS = 29;

    private UUID en;
    private UUID de;
    private UUID fr;
    private UUID it;
    protected LocalDateTime lastGeneratedAt;

    public static DocumentId createNew() {
        return new DocumentId(
                Generators.timeBasedEpochGenerator().generate(),
                Generators.timeBasedEpochGenerator().generate(),
                Generators.timeBasedEpochGenerator().generate(),
                Generators.timeBasedEpochGenerator().generate(),
                null
        );
    }

    public static DocumentId createLastGeneratedNow() {
        return new DocumentId(
                Generators.timeBasedEpochGenerator().generate(),
                Generators.timeBasedEpochGenerator().generate(),
                Generators.timeBasedEpochGenerator().generate(),
                Generators.timeBasedEpochGenerator().generate(),
                LocalDateTime.now().truncatedTo(ChronoUnit.MICROS)
        );
    }

    public boolean isExpired() {
        if (lastGeneratedAt == null) {
            return true;
        }
        return lastGeneratedAt.plusDays(PDF_DOCUMENT_MAX_AGE_DAYS).isBefore(LocalDateTime.now());
    }

}
