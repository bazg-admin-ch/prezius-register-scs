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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class SynchronizeBusinessPartnersHandlerIT extends ITBase {

    private static final String OLD_NAME = "Retained legacy name";
    private static final String NEW_COMPANY_NAME = "New Company SA";
    private static final String NEW_FIRST_NAME = "Jean Pierre";
    private static final String NEW_LAST_NAME = "Du Pont";
    private static final String NEW_PERSON_NAME = "Jean Pierre Du Pont";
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
    private final JdbcTemplate jdbcTemplate;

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
    void givenExistingPartner_whenSynchronizingOne_thenUpdateDataWithoutWritingLegacyName() {
        final OnboardedBusinessPartner businessPartnerBefore = this.storageHelper.store(OnboardedBusinessPartnerGenerator.generate());
        jdbcTemplate.update("UPDATE business_partner SET name = ? WHERE id = ?", OLD_NAME, businessPartnerBefore.getId());
        createDatahubBusinessPartner(businessPartnerBefore.getId());

        handlerUnderTest.synchronizeOne(businessPartnerBefore.getId());

        final Optional<OnboardedBusinessPartner> businessPartnerAfter = this.onboardedBusinessPartnerJpaRepository.findById(businessPartnerBefore.getId());
        assertThat(businessPartnerAfter).isPresent();
        assertThat(businessPartnerAfter.get().getId()).isEqualTo(businessPartnerBefore.getId());
        assertThat(businessPartnerAfter.get().getName()).isEqualTo(NEW_PERSON_NAME);
        assertThat(businessPartnerAfter.get().getPersonFirstName()).isEqualTo(NEW_FIRST_NAME);
        assertThat(businessPartnerAfter.get().getPersonLastName()).isEqualTo(NEW_LAST_NAME);
        assertThat(readLegacyName(businessPartnerBefore.getId())).isEqualTo(OLD_NAME);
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
    void givenNewPartner_whenSynchronizingOne_thenCreateDataWithoutWritingLegacyName() {
        final String newId = UUID.randomUUID().toString();
        createDatahubBusinessPartner(newId);

        handlerUnderTest.synchronizeOne(newId);

        final Optional<OnboardedBusinessPartner> businessPartnerAfter = this.onboardedBusinessPartnerJpaRepository.findById(newId);
        assertThat(businessPartnerAfter).isPresent();
        assertThat(businessPartnerAfter.get().getId()).isEqualTo(newId);
        assertThat(businessPartnerAfter.get().getName()).isEqualTo(NEW_PERSON_NAME);
        assertThat(readLegacyName(newId)).isNull();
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
    void givenExistingCompanyAndPersonWithOnlyLegacyNames_whenSynchronizingAll_thenPopulateStructuredFields() {
        final String personId = UUID.randomUUID().toString();
        final String companyId = UUID.randomUUID().toString();
        jdbcTemplate.update("INSERT INTO business_partner (id, name) VALUES (?, ?)", personId, OLD_NAME);
        jdbcTemplate.update("INSERT INTO business_partner (id, name) VALUES (?, ?)", companyId, OLD_NAME);
        final var datahubCompany = OnboardedBusinessPartner.builder()
                .id(companyId).companyName(NEW_COMPANY_NAME).legalForm("BH").build();
        when(getBusinessPartnersRemotePort.getAll()).thenReturn(List.of(datahubPerson(personId), datahubCompany));

        handlerUnderTest.synchronizeAll();

        final var person = onboardedBusinessPartnerJpaRepository.findById(personId).orElseThrow();
        assertThat(person.getName()).isEqualTo(NEW_PERSON_NAME);
        assertThat(person.getPersonFirstName()).isEqualTo(NEW_FIRST_NAME);
        assertThat(person.getPersonLastName()).isEqualTo(NEW_LAST_NAME);
        assertThat(person.getCompanyName()).isNull();
        assertThat(person.getLegalForm()).isNull();
        assertThat(readLegacyName(personId)).isEqualTo(OLD_NAME);

        final var company = onboardedBusinessPartnerJpaRepository.findById(companyId).orElseThrow();
        assertThat(company.getName()).isEqualTo(NEW_COMPANY_NAME);
        assertThat(company.getCompanyName()).isEqualTo(NEW_COMPANY_NAME);
        assertThat(company.getLegalForm()).isEqualTo("BH");
        assertThat(company.getPersonFirstName()).isNull();
        assertThat(company.getPersonLastName()).isNull();
        assertThat(readLegacyName(companyId)).isEqualTo(OLD_NAME);
    }

    @Test
    void synchronizeAll_whenBusinessPartnerNotExists_thenCreateData() {
        final String newId = UUID.randomUUID().toString();
        createDatahubBusinessPartner(newId);

        handlerUnderTest.synchronizeAll();

        final Optional<OnboardedBusinessPartner> businessPartner = this.onboardedBusinessPartnerJpaRepository.findById(newId);
        assertThat(businessPartner).isPresent();
        assertThat(businessPartner.get().getId()).isEqualTo(newId);
        assertThat(businessPartner.get().getName()).isEqualTo(NEW_PERSON_NAME);
        assertThat(readLegacyName(newId)).isNull();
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
        assertThat(after.getPersonFirstName()).isEqualTo(NEW_FIRST_NAME);
        assertThat(after.getPersonLastName()).isEqualTo(NEW_LAST_NAME);
    }

    @Test
    void synchronizeOne_whenBusinessPartnerChangesFromPersonToCompany_thenPersonFieldsAreCleared() {
        final OnboardedBusinessPartner personBefore = this.storageHelper.store(
                OnboardedBusinessPartnerGenerator.generate(b -> b.companyName(null).legalForm(null)
                                                                 .personFirstName("Jean").personLastName("Dupont")));
        final var company = personBefore.toBuilder().companyName(NEW_COMPANY_NAME).legalForm("BH")
                                        .personFirstName(null).personLastName(null).build();
        when(this.getBusinessPartnersRemotePort.getById(personBefore.getId())).thenReturn(Optional.of(company));

        handlerUnderTest.synchronizeOne(personBefore.getId());

        final OnboardedBusinessPartner after = this.onboardedBusinessPartnerJpaRepository.findById(personBefore.getId()).orElseThrow();
        assertThat(after.getCompanyName()).isEqualTo(NEW_COMPANY_NAME);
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

    private String readLegacyName(final String id) {
        return jdbcTemplate.queryForObject("SELECT name FROM business_partner WHERE id = ?", String.class, id);
    }

    private void createDatahubBusinessPartner(final String id) {
        final var businessPartner = datahubPerson(id);
        when(this.getBusinessPartnersRemotePort.getById(id)).thenReturn(Optional.of(businessPartner));
        when(this.getBusinessPartnersRemotePort.getAll()).thenReturn(List.of(businessPartner));
    }

    private OnboardedBusinessPartner datahubPerson(final String id) {
        return OnboardedBusinessPartner.createNew(id, NEW_STREET, NEW_STREET_NUMBER, NEW_ZIP, NEW_CITY, NEW_COUNTRY, NEW_PHONE_NUMBER,
                NEW_EMAIL, NEW_CORRESPONDENCE_LANGUAGE, NEW_UID, NEW_UID_VALID_UNTIL, null, NEW_FIRST_NAME, NEW_LAST_NAME, null);
    }
}
