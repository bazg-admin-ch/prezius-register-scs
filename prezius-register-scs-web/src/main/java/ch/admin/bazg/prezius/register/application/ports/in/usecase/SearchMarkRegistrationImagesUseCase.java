package ch.admin.bazg.prezius.register.application.ports.in.usecase;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Singular;
import org.springframework.validation.annotation.Validated;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Validated
public interface SearchMarkRegistrationImagesUseCase {

    Output search(@NotNull Input input);

    @Builder
    record Input(
            LocalDate registeredOnStartDate,
            LocalDate registeredOnEndDate,
            RegistrationStatus registrationStatus,
            String owner,
            String charactersCombination,
            String numbersCombination,
            @Singular("markDescriptorId")
            List<UUID> markDescriptorIds,
            @Singular("markFrameId")
            List<UUID> markFrameIds,
            List<MarkType> markTypes,
            String businessId,
            String sortColumn,
            boolean sortAsc,
            int limit) {}

    record Output(int totalHits, List<MarkImage> items) {
        public record MarkImage(UUID id, URI imageUrl) {}
    }
}
