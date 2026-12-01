package ch.admin.bazg.prezius.register.domain.persisted.registration;


import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import lombok.Cleanup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.togglz.core.context.FeatureContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegistrationTest {

    @BeforeEach
    void setUp() {
        FeatureContext.getFeatureManager().enable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
    }

    @Test
    void updateBusinessPartnerId_whenCalled_updateValue() {
        final var registration = RegistrationGenerator.generateAsLicence(r -> r.businessPartner(null));
        final var businessPartner = OnboardedBusinessPartnerGenerator.generate();

        registration.updateBusinessPartner(businessPartner);

        assertThat(registration.getBusinessPartner()).isSameAs(businessPartner);
    }

    @ParameterizedTest(name = "When deletedOn = {0} and expiresOn = {1}, then return {2}")
    @MethodSource("provideIsActiveInput")
    void isActive(final LocalDate deletedOn, final LocalDate expiredOn, final boolean expectedResult, final RegistrationStatus expectedStatus) {
        final TestRegistration testRegistration = new TestRegistration();
        testRegistration.deletedOn = deletedOn;
        testRegistration.expiresOn = expiredOn;

        assertThat(testRegistration.isActive()).isEqualTo(expectedResult);
        assertThat(testRegistration.getStatus()).isEqualTo(expectedStatus);
    }

    private static Stream<Arguments> provideIsActiveInput() {
        return Stream.of(
                Arguments.of(LocalDate.now(), LocalDate.now(), false, RegistrationStatus.INACTIVE),
                Arguments.of(null, LocalDate.now(), false, RegistrationStatus.INACTIVE),
                Arguments.of(LocalDate.now(), null, false, RegistrationStatus.INACTIVE),
                Arguments.of(null, LocalDate.now().plusDays(1), true, RegistrationStatus.ACTIVE),
                Arguments.of(null, null, true, RegistrationStatus.ACTIVE)
                        );
    }

    @Test
    void newRegistration_whenCreated_thenExpiryNotificationFieldsAreNull() {
        final var registration = RegistrationGenerator.generateAsLicence();

        assertThat(registration.getExpirationWarningSentAt()).isNull();
        assertThat(registration.getExpirationNoticeSentAt()).isNull();
    }

    @Test
    void newRegistration_whenBuiltWithExpiryFields_thenFieldsAreSet() {
        final LocalDateTime warningSentAt = LocalDateTime.of(2025, Month.JANUARY, 15, 10, 0);
        final LocalDateTime noticeSentAt = LocalDateTime.of(2025, Month.MARCH, 1, 10, 0);

        final var registration = RegistrationGenerator.generateAsLicence(
                r -> r.expirationWarningSentAt(warningSentAt).expirationNoticeSentAt(noticeSentAt));

        assertThat(registration.getExpirationWarningSentAt()).isEqualTo(warningSentAt);
        assertThat(registration.getExpirationNoticeSentAt()).isEqualTo(noticeSentAt);
    }

    @Test
    void markExpirationWarningSent_whenCalled_thenSetsExpirationWarningSentAt() {
        final var registration = RegistrationGenerator.generateAsMark();
        final var now = LocalDateTime.of(2025, Month.JUNE, 1, 10, 0);

        registration.markExpirationWarningSent(now);

        assertThat(registration.getExpirationWarningSentAt()).isEqualTo(now);
    }

    @Test
    void markExpirationNoticeSent_whenCalled_thenSetsExpirationNoticeSentAt() {
        final var registration = RegistrationGenerator.generateAsMark();
        final var now = LocalDateTime.of(2025, Month.JUNE, 1, 10, 0);

        registration.markExpirationNoticeSent(now);

        assertThat(registration.getExpirationNoticeSentAt()).isEqualTo(now);
    }

    @Test
    void deactivate_whenCalled_thenSetsDeletedOn() {
        final var registration = RegistrationGenerator.generateAsMark();
        assertThat(registration.getDeletedOn()).isNull();

        registration.deactivate();

        assertThat(registration.getDeletedOn()).isEqualTo(LocalDate.now());
    }

    @Test
    void delete_whenCalled_thenSetsDeletedOn() {
        final var registration = RegistrationGenerator.generateAsMark();
        final var originalPdfDocumentId = registration.getPdfDocumentId();
        assertThat(registration.getDeletedOn()).isNull();

        registration.delete();

        assertThat(registration.getDeletedOn()).isEqualTo(LocalDate.now());
        assertThat(registration.getPdfDocumentId()).usingRecursiveComparison().isEqualTo(originalPdfDocumentId);
    }

    @Test
    void delete_whenFF3318isDisabled_thenSetsDeletedOnAndRegeneratesPdfDocumentId() {
        FeatureContext.getFeatureManager().disable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
        final var registration = RegistrationGenerator.generateAsMark();
        final var originalPdfDocumentId = registration.getPdfDocumentId();
        assertThat(registration.getDeletedOn()).isNull();

        registration.delete();

        assertThat(registration.getDeletedOn()).isEqualTo(LocalDate.now());
        assertThat(registration.getPdfDocumentId()).usingRecursiveComparison().isNotEqualTo(originalPdfDocumentId);
    }

    @Test
    void renew_whenCalled_thenUpdatesFields() {
        final var warningSentAt = LocalDateTime.of(2025, Month.JANUARY, 15, 10, 0);
        final var noticeSentAt = LocalDateTime.of(2025, Month.MARCH, 1, 10, 0);
        final var registration = RegistrationGenerator.generateAsMark(r ->
                r.expiresOn(LocalDate.of(2030, Month.JANUARY, 1))
                        .deletedOn(LocalDate.now())
                        .expirationWarningSentAt(warningSentAt)
                        .expirationNoticeSentAt(noticeSentAt));
        final var originalPdfDocumentId = registration.getPdfDocumentId();
        final var newExpiresOn = LocalDate.of(2050, Month.JANUARY, 1);

        registration.renew(newExpiresOn);

        assertThat(registration.getExpiresOn()).isEqualTo(newExpiresOn);
        assertThat(registration.getDeletedOn()).isNull();
        assertThat(registration.getLastRenewalOn()).isEqualTo(LocalDate.now());
        assertThat(registration.getPdfDocumentId()).usingRecursiveComparison().isEqualTo(originalPdfDocumentId);
        assertThat(registration.getExpirationWarningSentAt()).isNull();
        assertThat(registration.getExpirationNoticeSentAt()).isNull();
    }

    @Test
    void renew_whenFF3318isDisabled_thenUpdatesFieldsAndRegeneratesPdfDocumentId() {
        FeatureContext.getFeatureManager().disable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
        final var warningSentAt = LocalDateTime.of(2025, Month.JANUARY, 15, 10, 0);
        final var noticeSentAt = LocalDateTime.of(2025, Month.MARCH, 1, 10, 0);
        final var registration = RegistrationGenerator.generateAsMark(r ->
                                                                              r.expiresOn(LocalDate.of(2030, Month.JANUARY, 1))
                                                                               .deletedOn(LocalDate.now())
                                                                               .expirationWarningSentAt(warningSentAt)
                                                                               .expirationNoticeSentAt(noticeSentAt));
        final var originalPdfDocumentId = registration.getPdfDocumentId();
        final var newExpiresOn = LocalDate.of(2050, Month.JANUARY, 1);

        registration.renew(newExpiresOn);

        assertThat(registration.getExpiresOn()).isEqualTo(newExpiresOn);
        assertThat(registration.getDeletedOn()).isNull();
        assertThat(registration.getLastRenewalOn()).isEqualTo(LocalDate.now());
        assertThat(registration.getPdfDocumentId()).usingRecursiveComparison().isNotEqualTo(originalPdfDocumentId);
        assertThat(registration.getExpirationWarningSentAt()).isNull();
        assertThat(registration.getExpirationNoticeSentAt()).isNull();
    }

    @Test
    void renewSurveillance_whenCalledOnRegistrationWithoutOverride_thenThrowsUnsupportedOperationException() {
        final TestRegistration testRegistration = new TestRegistration();

        assertThatThrownBy(testRegistration::renewSurveillance)
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void isPdfDocumentOutdated_whenLastGenerationIsOlderThan29Days_thenIsOutdated() {
        final LocalDateTime now = LocalDateTime.now();
        final var registration = RegistrationGenerator.generateAsMark(b -> b
                        .modifiedAt(now.minusDays(30))
                        .pdfDocumentId(new DocumentId(null, null, null, null, now.minusDays(29).minusMinutes(1))));

        assertThat(registration.isPdfDocumentOutdated()).isTrue();
    }

    @Test
    void isPdfDocumentOutdated_whenRegistrationWasModifiedAfterLastGeneration_thenIsOutdated() {
        final LocalDateTime now = LocalDateTime.now();
        final var registration = RegistrationGenerator.generateAsMark(builder -> builder
                .modifiedAt(now.minusDays(29).plusMinutes(2))
                .pdfDocumentId(new DocumentId(null, null, null, null, now.minusDays(29).plusMinutes(1))));

        assertThat(registration.isPdfDocumentOutdated()).isTrue();
    }

    @Test
    void isPdfDocumentOutdated_whenRegistrationWasNotGeneratedYet_thenIsOutdated() {
        final LocalDateTime now = LocalDateTime.of(2025, Month.JUNE, 30, 10, 0);
        final var registration = RegistrationGenerator.generateAsMark(builder -> builder
                .modifiedAt(now.minusDays(29))
                .pdfDocumentId(new DocumentId(null, null, null, null, null)));

        assertThat(registration.isPdfDocumentOutdated()).isTrue();
    }

    @Test
    void isPdfDocumentOutdated_whenLastGenerationIsRecentAndRegistrationWasNotModified_thenIsUpToDate() {
        final LocalDateTime now = LocalDateTime.now();
        final var registration = RegistrationGenerator.generateAsMark(builder -> builder
                .modifiedAt(now.minusDays(29))
                .pdfDocumentId(new DocumentId(null, null, null, null, now.minusDays(29).plusMinutes(1))));

        assertThat(registration.isPdfDocumentOutdated()).isFalse();
    }

    @Test
    void regeneratePdfDocumentId_whenCalled_thenRegeneratesPdfDocumentIdWithTimestampNow() {
        final LocalDateTime fixedDateTime = LocalDateTime.of(2023, Month.OCTOBER, 15, 0, 0);
        @Cleanup
        final MockedStatic<LocalDateTime> mockedStatic = Mockito.mockStatic(LocalDateTime.class, Mockito.CALLS_REAL_METHODS);
        mockedStatic.when(LocalDateTime::now).thenReturn(fixedDateTime);

        final var registration = RegistrationGenerator.generateAsMark();
        final var originalPdfDocumentId = registration.getPdfDocumentId();

        registration.regeneratePdfDocumentId();

        assertThat(registration.getPdfDocumentId()).isNotEqualTo(originalPdfDocumentId);
        assertThat(registration.getPdfDocumentId().getDe())
                .isNotNull()
                .isNotEqualTo(originalPdfDocumentId.getDe());
        assertThat(registration.getPdfDocumentId().getFr()).isNotNull();
        assertThat(registration.getPdfDocumentId().getIt()).isNotNull();
        assertThat(registration.getPdfDocumentId().getEn()).isNotNull();
        assertThat(registration.getPdfDocumentId().getLastGeneratedAt()).isEqualTo(fixedDateTime);
    }

    static class TestRegistration extends Registration {

        @Override
        public RegistrationDetailType getDetailType() {
            return null;
        }
    }

}