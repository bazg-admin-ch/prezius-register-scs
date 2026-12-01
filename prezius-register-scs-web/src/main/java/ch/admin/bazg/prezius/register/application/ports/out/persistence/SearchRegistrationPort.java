package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationType;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import lombok.Builder;
import lombok.Singular;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;

public interface SearchRegistrationPort {

    Page<Registration> search(UnaryOperator<Input.InputBuilder> searchInput);

    @Builder
    record Input(RegistrationType registrationType,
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
                 String businessId,
                 List<RegistrationDetailType> markAndLicenceTypes,
                 String businessPartnerId,
                 String sortColumn,
                 boolean sortAsc,
                 int pageIndex,
                 int pageSize) {}
}
