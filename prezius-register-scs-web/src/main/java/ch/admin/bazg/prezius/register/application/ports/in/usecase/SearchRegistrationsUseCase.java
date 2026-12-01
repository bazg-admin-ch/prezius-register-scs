package ch.admin.bazg.prezius.register.application.ports.in.usecase;

import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.BusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Singular;
import org.springframework.data.domain.Page;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Validated
public interface SearchRegistrationsUseCase {

    Page<Output> search(@NotNull @Valid Input input);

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
            List<RegistrationDetailType> markAndLicenceTypes,
            String businessId,
            String businessPartnerId,
            String sortColumn,
            boolean sortAsc,
            int pageIndex,
            int pageSize) {}


    record Output(Registration registration, BusinessPartner businessPartner, RegistrationStatus status) {}

}
