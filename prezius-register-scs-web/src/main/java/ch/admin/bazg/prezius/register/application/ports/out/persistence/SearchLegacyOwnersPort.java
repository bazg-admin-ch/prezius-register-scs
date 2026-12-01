package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import lombok.Builder;
import org.springframework.data.domain.Page;

import java.util.function.Function;

public interface SearchLegacyOwnersPort {

    Page<LegacyOwner> search(Function<Input.InputBuilder, Input.InputBuilder> searchInput);

    @Builder
    record Input(
            String name,
            String addressStreet,
            String city,
            String country,
            String number,
            boolean unmatched,
            int pageIndex,
            int pageSize) {}
}
