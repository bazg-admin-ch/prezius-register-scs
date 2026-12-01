package ch.admin.bazg.prezius.register.application.ports.in.usecase;

import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import org.springframework.data.domain.Page;
import org.springframework.validation.annotation.Validated;

@Validated
public interface SearchUnmatchedLegacyOwnersUseCase {

    Page<LegacyOwner> search(@NotNull Input input);

    @Builder
    record Input(
            String name,
            String addressStreet,
            String city,
            String country,
            String number,
            int pageIndex,
            int pageSize) {}
}
