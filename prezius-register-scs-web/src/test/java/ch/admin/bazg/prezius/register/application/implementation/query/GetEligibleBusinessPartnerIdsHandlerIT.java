package ch.admin.bazg.prezius.register.application.implementation.query;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class GetEligibleBusinessPartnerIdsHandlerIT extends ITBase {

    private final GetEligibleBusinessPartnerIdsHandler handlerUnderTest;

    @Test
    void givenActiveRegistration_whenFindingEligibleBusinessPartnerIds_thenReturnBusinessPartnerId() {
        final var businessPartner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("1234567890")));
        storageHelper.store(RegistrationGenerator.generateAsLicence(registration -> registration
                .businessPartner(businessPartner)
                .licenceType(LicenceType.MELTERS_LICENCE)));

        final var result = handlerUnderTest.get(List.of(LicenceType.MELTERS_LICENCE));

        assertThat(result).containsExactly("1234567890");
    }
}
