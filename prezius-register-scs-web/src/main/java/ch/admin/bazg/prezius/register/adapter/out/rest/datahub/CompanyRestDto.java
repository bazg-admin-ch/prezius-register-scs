package ch.admin.bazg.prezius.register.adapter.out.rest.datahub;

import javax.annotation.Nullable;
import java.util.List;

record CompanyRestDto(
        String name,
        @Nullable
        String legalForm,
        @Nullable
        List<CompanyIdRestDto> companyIds
) {}
