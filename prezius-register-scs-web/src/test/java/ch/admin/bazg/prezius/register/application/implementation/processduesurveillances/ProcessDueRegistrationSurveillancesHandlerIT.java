package ch.admin.bazg.prezius.register.application.implementation.processduesurveillances;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationSurveillanceDueEventPort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class ProcessDueRegistrationSurveillancesHandlerIT extends ITBase {

    private final ProcessDueRegistrationSurveillancesHandler handlerUnderTest;
    @MockitoBean
    private final SendRegistrationSurveillanceDueEventPort sendRegistrationSurveillanceDueEventPort;

    @Test
    void whenPurchaseRegistrationDueToday_thenAdvancesDueDateAndSendsEvent() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_001")));
        final LicenceRegistration due = storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.PURCHASE_REGISTRATION)
                .businessPartner(bp)
                .nextSurveillanceDueOn(LocalDate.now())));

        handlerUnderTest.process();

        final var stored = registrationJpaRepository.findById(due.getId()).orElseThrow();
        assertThat(stored.getNextSurveillanceDueOn()).isEqualTo(LocalDate.now().plusYears(4));
        verify(sendRegistrationSurveillanceDueEventPort).sendRegistrationSurveillanceDueEvent(any(), any());
    }

    @Test
    void whenMeltersLicenceDueToday_thenAdvancesDueDateToNextFirstOfJanuaryAndSendsEvent() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_005")));
        final LicenceRegistration due = storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.MELTERS_LICENCE)
                .businessPartner(bp)
                .nextSurveillanceDueOn(LocalDate.now())));

        handlerUnderTest.process();

        final var stored = registrationJpaRepository.findById(due.getId()).orElseThrow();
        assertThat(stored.getNextSurveillanceDueOn()).isEqualTo(LocalDate.of(LocalDate.now().getYear() + 1, 1, 1));
        verify(sendRegistrationSurveillanceDueEventPort).sendRegistrationSurveillanceDueEvent(any(), any());
    }

    @Test
    void whenAssayerLicenceDueToday_thenAdvancesDueDateToNextFirstOfJanuaryAndSendsEvent() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_006")));
        final LicenceRegistration due = storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.ASSAYER_LICENCE)
                .businessPartner(bp)
                .nextSurveillanceDueOn(LocalDate.now())));

        handlerUnderTest.process();

        final var stored = registrationJpaRepository.findById(due.getId()).orElseThrow();
        assertThat(stored.getNextSurveillanceDueOn()).isEqualTo(LocalDate.of(LocalDate.now().getYear() + 1, 1, 1));
        verify(sendRegistrationSurveillanceDueEventPort).sendRegistrationSurveillanceDueEvent(any(), any());
    }

    @Test
    void whenAdditionalLicenceForTradingInBankingDueToday_thenAdvancesDueDateToNextFirstOfJanuaryAndSendsEvent() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_007")));
        final LicenceRegistration due = storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING)
                .businessPartner(bp)
                .expiresOn(null)
                .nextSurveillanceDueOn(LocalDate.now())));

        handlerUnderTest.process();

        final var stored = registrationJpaRepository.findById(due.getId()).orElseThrow();
        assertThat(stored.getNextSurveillanceDueOn()).isEqualTo(LocalDate.of(LocalDate.now().getYear() + 1, 1, 1));
        verify(sendRegistrationSurveillanceDueEventPort).sendRegistrationSurveillanceDueEvent(any(), any());
    }

    @Test
    void whenPurchaseRegistrationDueInFuture_thenNothingHappens() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_002")));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.PURCHASE_REGISTRATION)
                .businessPartner(bp)
                .nextSurveillanceDueOn(LocalDate.now().plusDays(1))));

        handlerUnderTest.process();

        verify(sendRegistrationSurveillanceDueEventPort, never()).sendRegistrationSurveillanceDueEvent(any(), any());
    }

    @Test
    void whenRegistrationIsNotEligibleForSurveillance_thenIgnored() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_003")));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.INDIVIDUAL_MELTERS_LICENCE)
                .businessPartner(bp)
                .nextSurveillanceDueOn(LocalDate.now())));

        handlerUnderTest.process();

        verify(sendRegistrationSurveillanceDueEventPort, never()).sendRegistrationSurveillanceDueEvent(any(), any());
    }

    @Test
    void whenDueRegistrationHasNoBusinessPartner_thenAdvancesDueDateButSkipsEvent() {
        final LicenceRegistration due = storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.PURCHASE_REGISTRATION)
                .businessPartner(null)
                .nextSurveillanceDueOn(LocalDate.now())));

        handlerUnderTest.process();

        final var stored = registrationJpaRepository.findById(due.getId()).orElseThrow();
        assertThat(stored.getNextSurveillanceDueOn()).isEqualTo(LocalDate.now().plusYears(4));
        verify(sendRegistrationSurveillanceDueEventPort, never()).sendRegistrationSurveillanceDueEvent(any(), any());
    }

    @Test
    void whenMultiplePurchaseRegistrationsDue_thenEventPayloadListsAllActiveBusinessPartnerRegistrations() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_004")));
        final LicenceRegistration due = storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.PURCHASE_REGISTRATION)
                .businessPartner(bp)
                .nextSurveillanceDueOn(LocalDate.now())));
        storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.businessPartner(bp)));

        handlerUnderTest.process();

        verify(sendRegistrationSurveillanceDueEventPort).sendRegistrationSurveillanceDueEvent(
                argThat((Registration triggering) -> triggering.getId().equals(due.getId())),
                argThat((List<Registration> registrations) -> registrations.size() == 2));
    }

}
