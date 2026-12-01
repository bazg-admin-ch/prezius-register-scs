package ch.admin.bazg.prezius.register.application.implementation.synchronizebusinesspartners;

import ch.admin.bazg.prezius.register.application.ports.out.external.GetBusinessPartnersRemotePort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.ArrayList;
import java.util.Collections;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class SynchronizeBusinessPartnersHandlerIT extends ITBase {

    private static final String NEW_ID = "newId";
    private static final String NEW_NAME = "newName";
    private static final String NON_EXISTENT_ID = "nonExistentId";
    private static final String NEW_STREET = "newStreet";
    private static final String NEW_STREET_NUMBER = "newStreetNumber";
    private static final String NEW_ZIP = "newZip";
    private static final String NEW_CITY = "newCity";
    private static final String NEW_COUNTRY = "newCountry";
    private static final String NEW_PHONE_NUMBER = "newPhoneNumber";
    private static final String NEW_EMAIL = "newEmail";
    private static final String NEW_CORRESPONDENCE_LANGUAGE = "cLanguage";
    private static final String NEW_UID = "CHE-123.456.789";
    private static final LocalDate NEW_UID_VALID_UNTIL = LocalDate.of(2026, 6, 30);

    private final SynchronizeBusinessPartnersHandler handlerUnderTest;

    @MockitoBean
    private final GetBusinessPartnersRemotePort getBusinessPartnersRemotePort;

    private TestAppender testAppender;

    @BeforeEach
    void setup() {
        final LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
        final Logger logger = loggerContext.getLogger(SynchronizeBusinessPartnersHandler.class);
        testAppender = new TestAppender();
        testAppender.setContext(loggerContext);
        testAppender.start();
        logger.addAppender(testAppender);
        testAppender.clearEvents();
    }

    @Test
    void synchronizeOne_whenBusinessPartnerExists_thenUpdateData() {
        final OnboardedBusinessPartner businessPartnerBefore = storeBusinessPartner();
        createDatahubBusinessPartner(businessPartnerBefore.getId());

        handlerUnderTest.synchronizeOne(businessPartnerBefore.getId());

        final Optional<OnboardedBusinessPartner> businessPartnerAfter = this.onboardedBusinessPartnerJpaRepository.findById(businessPartnerBefore.getId());
        assertThat(businessPartnerAfter).isPresent();
        assertThat(businessPartnerAfter.get().getId()).isEqualTo(businessPartnerBefore.getId());
        assertThat(businessPartnerAfter.get().getName()).isEqualTo(NEW_NAME);
        assertThat(businessPartnerAfter.get().getAddressStreet()).isEqualTo(NEW_STREET);
        assertThat(businessPartnerAfter.get().getAddressNumber()).isEqualTo(NEW_STREET_NUMBER);
        assertThat(businessPartnerAfter.get().getAddressZipCode()).isEqualTo(NEW_ZIP);
        assertThat(businessPartnerAfter.get().getAddressCity()).isEqualTo(NEW_CITY);
        assertThat(businessPartnerAfter.get().getAddressCountry()).isEqualTo(NEW_COUNTRY);
        assertThat(businessPartnerAfter.get().getPhoneNumber()).isEqualTo(NEW_PHONE_NUMBER);
        assertThat(businessPartnerAfter.get().getEmail()).isEqualTo(NEW_EMAIL);
        assertThat(businessPartnerAfter.get().getCorrespondenceLanguage()).isEqualTo(NEW_CORRESPONDENCE_LANGUAGE);
        assertThat(businessPartnerAfter.get().getUid()).isEqualTo(NEW_UID);
        assertThat(businessPartnerAfter.get().getUidValidUntil()).isEqualTo(NEW_UID_VALID_UNTIL);
    }

    @Test
    void synchronizeOne_whenBusinessPartnerNotExists_thenCreateData() {
        createDatahubBusinessPartner(NEW_ID);

        handlerUnderTest.synchronizeOne(NEW_ID);

        final Optional<OnboardedBusinessPartner> businessPartnerAfter = this.onboardedBusinessPartnerJpaRepository.findById(NEW_ID);
        assertThat(businessPartnerAfter).isPresent();
        assertThat(businessPartnerAfter.get().getId()).isEqualTo(NEW_ID);
        assertThat(businessPartnerAfter.get().getName()).isEqualTo(NEW_NAME);
        assertThat(businessPartnerAfter.get().getAddressStreet()).isEqualTo(NEW_STREET);
        assertThat(businessPartnerAfter.get().getAddressNumber()).isEqualTo(NEW_STREET_NUMBER);
        assertThat(businessPartnerAfter.get().getAddressZipCode()).isEqualTo(NEW_ZIP);
        assertThat(businessPartnerAfter.get().getAddressCity()).isEqualTo(NEW_CITY);
        assertThat(businessPartnerAfter.get().getAddressCountry()).isEqualTo(NEW_COUNTRY);
        assertThat(businessPartnerAfter.get().getPhoneNumber()).isEqualTo(NEW_PHONE_NUMBER);
        assertThat(businessPartnerAfter.get().getEmail()).isEqualTo(NEW_EMAIL);
        assertThat(businessPartnerAfter.get().getCorrespondenceLanguage()).isEqualTo(NEW_CORRESPONDENCE_LANGUAGE);
        assertThat(businessPartnerAfter.get().getUid()).isEqualTo(NEW_UID);
        assertThat(businessPartnerAfter.get().getUidValidUntil()).isEqualTo(NEW_UID_VALID_UNTIL);
    }

    @Test
    void synchronizeAll_whenBusinessPartnerExists_thenUpdateData() {
        final OnboardedBusinessPartner businessPartnerBefore = storeBusinessPartner();
        createDatahubBusinessPartner(businessPartnerBefore.getId());

        handlerUnderTest.synchronizeAll();

        final Optional<OnboardedBusinessPartner> businessPartnerAfter = this.onboardedBusinessPartnerJpaRepository.findById(businessPartnerBefore.getId());
        assertThat(businessPartnerAfter).isPresent();
        assertThat(businessPartnerAfter.get().getId()).isEqualTo(businessPartnerBefore.getId());
        assertThat(businessPartnerAfter.get().getName()).isEqualTo(NEW_NAME);
        assertThat(businessPartnerAfter.get().getAddressStreet()).isEqualTo(NEW_STREET);
        assertThat(businessPartnerAfter.get().getAddressNumber()).isEqualTo(NEW_STREET_NUMBER);
        assertThat(businessPartnerAfter.get().getAddressZipCode()).isEqualTo(NEW_ZIP);
        assertThat(businessPartnerAfter.get().getAddressCity()).isEqualTo(NEW_CITY);
        assertThat(businessPartnerAfter.get().getAddressCountry()).isEqualTo(NEW_COUNTRY);
        assertThat(businessPartnerAfter.get().getPhoneNumber()).isEqualTo(NEW_PHONE_NUMBER);
        assertThat(businessPartnerAfter.get().getEmail()).isEqualTo(NEW_EMAIL);
        assertThat(businessPartnerAfter.get().getCorrespondenceLanguage()).isEqualTo(NEW_CORRESPONDENCE_LANGUAGE);
    }

    @Test
    void synchronizeAll_whenBusinessPartnerNotExists_thenCreateData() {
        createDatahubBusinessPartner(NEW_ID);

        handlerUnderTest.synchronizeAll();

        final Optional<OnboardedBusinessPartner> businessPartner = this.onboardedBusinessPartnerJpaRepository.findById(NEW_ID);
        assertThat(businessPartner).isPresent();
        assertThat(businessPartner.get().getId()).isEqualTo(NEW_ID);
        assertThat(businessPartner.get().getName()).isEqualTo(NEW_NAME);
    }

    @Test
    void synchronizeOne_whenBusinessPartnerDoesNotExistInRemoteDatahub_thenLogsWarning() {
        when(this.getBusinessPartnersRemotePort.getById(NON_EXISTENT_ID)).thenReturn(Optional.empty());

        handlerUnderTest.synchronizeOne(NON_EXISTENT_ID);

        assertThat(testAppender.containsMessageAndLevel(
                String.format("Synchronization failed: Business partner with ID '%s' not found in remote data hub.", NON_EXISTENT_ID),
                Level.WARN
                                                       )).isTrue();

        final Optional<OnboardedBusinessPartner> businessPartner = this.onboardedBusinessPartnerJpaRepository.findById(NON_EXISTENT_ID);
        assertThat(businessPartner).isNotPresent();
    }

    @Test
    void synchronizeOne_whenBusinessPartnerChangesFromCompanyToPerson_thenCompanyFieldsAreCleared() {
        final OnboardedBusinessPartner companyBefore = this.storageHelper.store(
                OnboardedBusinessPartnerGenerator.generate(b -> b.companyName("Rolex").legalForm("AA")));
        createDatahubBusinessPartner(companyBefore.getId());

        handlerUnderTest.synchronizeOne(companyBefore.getId());

        final OnboardedBusinessPartner after = this.onboardedBusinessPartnerJpaRepository.findById(companyBefore.getId()).orElseThrow();
        assertThat(after.getCompanyName()).isNull();
        assertThat(after.getLegalForm()).isNull();
        assertThat(after.getPersonFirstName()).isEqualTo("newFirst");
        assertThat(after.getPersonLastName()).isEqualTo("newLast");
    }

    @Test
    void synchronizeOne_whenBusinessPartnerChangesFromPersonToCompany_thenPersonFieldsAreCleared() {
        final OnboardedBusinessPartner personBefore = this.storageHelper.store(
                OnboardedBusinessPartnerGenerator.generate(b -> b.companyName(null).legalForm(null)
                                                                 .personFirstName("Jean").personLastName("Dupont")));
        final var company = personBefore.toBuilder().name(NEW_NAME).companyName(NEW_NAME).legalForm("BH")
                                        .personFirstName(null).personLastName(null).build();
        when(this.getBusinessPartnersRemotePort.getById(personBefore.getId())).thenReturn(Optional.of(company));

        handlerUnderTest.synchronizeOne(personBefore.getId());

        final OnboardedBusinessPartner after = this.onboardedBusinessPartnerJpaRepository.findById(personBefore.getId()).orElseThrow();
        assertThat(after.getCompanyName()).isEqualTo(NEW_NAME);
        assertThat(after.getLegalForm()).isEqualTo("BH");
        assertThat(after.getPersonFirstName()).isNull();
        assertThat(after.getPersonLastName()).isNull();
    }

    @Getter public static class TestAppender extends AppenderBase<ILoggingEvent> {

        private final List<ILoggingEvent> events = Collections.synchronizedList(new ArrayList<>());

        @Override
        protected void append(final ILoggingEvent eventObject) {
            events.add(eventObject);
        }

        public void clearEvents() {
            events.clear();
        }

        public boolean containsMessageAndLevel(final String message, final Level level) {
            return events.stream()
                         .anyMatch(event -> event.getLevel().equals(level) && event.getFormattedMessage().contains(message));
        }
    }

    private OnboardedBusinessPartner storeBusinessPartner() {
        return this.storageHelper.store(OnboardedBusinessPartnerGenerator.generate());
    }

    private void createDatahubBusinessPartner(final String id) {
        final var businessPartner = new OnboardedBusinessPartner(id, NEW_NAME, NEW_STREET, NEW_STREET_NUMBER, NEW_ZIP,
                                                                 NEW_CITY, NEW_COUNTRY, NEW_PHONE_NUMBER, NEW_EMAIL, NEW_CORRESPONDENCE_LANGUAGE,
                                                                 NEW_UID, NEW_UID_VALID_UNTIL,
                                                                 null, "newFirst", "newLast", null);
        when(this.getBusinessPartnersRemotePort.getById(id)).thenReturn(Optional.of(businessPartner));
        when(this.getBusinessPartnersRemotePort.getAll()).thenReturn(List.of(businessPartner));
    }
}
