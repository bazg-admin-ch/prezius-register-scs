package ch.admin.bazg.prezius.register.domain.valueobjects;

import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Validated
@Builder(toBuilder = true)
public record RegistrationApplication (
        @NotNull UUID id,
        @NotNull String businessPartnerId,
        RegistrationDetailType registrationDetailType,
        @NotNull LocalDate submittedAt,
        UUID markImageSourceRegistrationId,
        UUID subjectRegistrationId,
        UUID requiredRegistrationId,
        String charactersCombination,
        String numbersCombination,
        List<UUID> markFrameIds,
        List<UUID> markDescriptorIds
) {}
