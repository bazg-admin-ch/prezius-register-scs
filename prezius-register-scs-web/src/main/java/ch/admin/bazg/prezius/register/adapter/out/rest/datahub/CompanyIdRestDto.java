package ch.admin.bazg.prezius.register.adapter.out.rest.datahub;

import javax.annotation.Nullable;
import java.time.LocalDate;

record CompanyIdRestDto(
        String id,
        String type,
        @Nullable
        LocalDate validFrom,
        @Nullable
        LocalDate validTo
) {
}
