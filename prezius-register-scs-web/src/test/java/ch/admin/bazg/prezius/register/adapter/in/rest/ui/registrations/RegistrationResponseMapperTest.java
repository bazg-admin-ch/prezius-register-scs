package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationType;
import ch.admin.bazg.prezius.register.api.ui.model.RegistrationsListItemDto;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.SearchRegistrationsUseCase;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RegistrationResponseMapperTest {

    private final RegistrationResponseMapper mapper = new RegistrationResponseMapperImpl();

    @ParameterizedTest
    @CsvSource({"Compagnie SA, , , Compagnie SA", ", Jean Pierre, Du Pont, Jean Pierre Du Pont"})
    void givenCompanyOrPersonOwner_whenMappingRegistrationListItem_thenReturnExpectedPartnerName(
            final String companyName, final String firstName, final String lastName, final String expectedName) throws IllegalAccessException {
        final UUID id = UUID.randomUUID();

        final var businessPartner = OnboardedBusinessPartner.builder()
                                                            .id("GEN-001")
                                                            .companyName(companyName)
                                                            .personFirstName(firstName)
                                                            .personLastName(lastName)
                                                            .build();

        final LocalDate registeredOn = LocalDate.now();
        final var mark = MarkRegistration.builder()
                                         .businessId("GEN-001")
                                         .businessPartner(businessPartner)
                                         .registeredOn(registeredOn)
                                         .markType(MarkType.RESPONSIBILITY_MARK)
                                         .build();
        FieldUtils.writeField(mark, "id", id, true);

        final var output = new SearchRegistrationsUseCase.Output(mark, businessPartner, RegistrationStatus.ACTIVE);

        final RegistrationsListItemDto dto = mapper.toDto(output);

        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getBusinessId()).isEqualTo("GEN-001");
        assertThat(dto.getBusinessPartnerName()).isEqualTo(expectedName);
        assertThat(dto.getBusinessPartnerBusinessType()).isEmpty();
        assertThat(dto.getRegisteredOn()).isEqualTo(registeredOn);
        assertThat(dto.getStatus().name()).isEqualTo(RegistrationStatus.ACTIVE.name());
        assertThat(dto.getSubType().name()).isEqualTo(MarkType.RESPONSIBILITY_MARK.name());
        assertThat(dto.getType().name()).isEqualTo(RegistrationType.MARK.name());
    }
}
