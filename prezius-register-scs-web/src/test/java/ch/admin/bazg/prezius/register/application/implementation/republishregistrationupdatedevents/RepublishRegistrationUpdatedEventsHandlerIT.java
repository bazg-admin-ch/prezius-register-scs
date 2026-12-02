package ch.admin.bazg.prezius.register.application.implementation.republishregistrationupdatedevents;


import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.LicenceRegistrationJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.MarkRegistrationJpaRepository;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationUpdatedEventPort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.persisted.registration.DocumentId;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.togglz.core.context.FeatureContext;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class RepublishRegistrationUpdatedEventsHandlerIT extends ITBase {

    private final RepublishRegistrationUpdatedEventsHandler handlerUnderTest;
    @MockitoBean
    private final SendRegistrationUpdatedEventPort sendRegistrationUpdatedEventPort;
    @Autowired
    private LicenceRegistrationJpaRepository licenceRegistrationJpaRepository;
    @Autowired
    private MarkRegistrationJpaRepository markRegistrationJpaRepository;

    @Test
    void givenNoFilter_whenProcess_thenDocumentIdsUnchanged() {
        final var licenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence());
        final var markRegistration = storageHelper.store(RegistrationGenerator.generateAsMark());

        handlerUnderTest.process(null);

        assertThat(licenceRegistrationJpaRepository.findById(licenceRegistration.getId()))
                .get()
                .satisfies(updatedLicenceRegistration ->
                        assertAllDocumentIdsEqual(updatedLicenceRegistration.getPdfDocumentId(), licenceRegistration.getPdfDocumentId())
                );
        assertThat(markRegistrationJpaRepository.findById(markRegistration.getId()))
                .get()
                .satisfies(updatedMarkRegistration ->
                        assertAllDocumentIdsEqual(updatedMarkRegistration.getPdfDocumentId(), markRegistration.getPdfDocumentId())
                );
    }

    @Test
    void givenNoFilter_whenProcess_thenUpdatedEventsSentForAllRegistrations() {
        // arrange
        final var licenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence());
        final var markRegistration = storageHelper.store(RegistrationGenerator.generateAsMark());

        // act
        handlerUnderTest.process(null);

        // assert
        verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(argThat(argument -> argument.getId().equals(licenceRegistration.getId())));
        verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(argThat(argument -> argument.getId().equals(markRegistration.getId())));
    }

    @Test
    void givenFilter_whenProcess_thenDocumentIdsUnchanged() {
        final var selectedLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence());
        final var selectedMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark());
        final var skippedLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence());
        final var skippedMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark());

        handlerUnderTest.process(List.of(selectedMarkRegistration.getId(), selectedLicenceRegistration.getId()));

        assertThat(licenceRegistrationJpaRepository.findById(selectedLicenceRegistration.getId()))
                .get()
                .satisfies(updatedLicenceRegistration ->
                        assertAllDocumentIdsEqual(updatedLicenceRegistration.getPdfDocumentId(), selectedLicenceRegistration.getPdfDocumentId())
                );
        assertThat(markRegistrationJpaRepository.findById(selectedMarkRegistration.getId()))
                .get()
                .satisfies(updatedMarkRegistration ->
                        assertAllDocumentIdsEqual(updatedMarkRegistration.getPdfDocumentId(), selectedMarkRegistration.getPdfDocumentId())
                );
        assertThat(licenceRegistrationJpaRepository.findById(skippedLicenceRegistration.getId()))
                .get()
                .satisfies(licenceRegistration ->
                        assertAllDocumentIdsEqual(licenceRegistration.getPdfDocumentId(), skippedLicenceRegistration.getPdfDocumentId())
                );
        assertThat(markRegistrationJpaRepository.findById(skippedMarkRegistration.getId()))
                .get()
                .satisfies(markRegistration ->
                        assertAllDocumentIdsEqual(markRegistration.getPdfDocumentId(), skippedMarkRegistration.getPdfDocumentId())
                );
    }

    @Test
    void givenFilter_whenProcess_thenUpdatedEventsSentForSelectedRegistrations() {
        // arrange
        final var selectedLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence());
        final var selectedMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark());
        storageHelper.store(RegistrationGenerator.generateAsLicence());
        storageHelper.store(RegistrationGenerator.generateAsMark());

        // act
        handlerUnderTest.process(List.of(selectedLicenceRegistration.getId(), selectedMarkRegistration.getId()));

        // assert
        verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(argThat(argument -> argument.getId().equals(selectedLicenceRegistration.getId())));
        verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(argThat(argument -> argument.getId().equals(selectedMarkRegistration.getId())));
        verifyNoMoreInteractions(sendRegistrationUpdatedEventPort);
    }

    @Nested
    class WhenFeatureFlagDFEA3318BegleitdokumenteDisabled {

        @BeforeEach
        void disableFeatureFlag() {
            FeatureContext.getFeatureManager().disable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
        }

        @AfterEach
        void enableFeatureFlag() {
            FeatureContext.getFeatureManager().enable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
        }

        @Test
        void givenDFEA3318BegleitdokumenteDisabled_whenProcessWithoutFilter_thenAllDocumentIdsRegenerated() {
            final var licenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence());
            final var markRegistration = storageHelper.store(RegistrationGenerator.generateAsMark());

            handlerUnderTest.process(null);

            assertThat(licenceRegistrationJpaRepository.findById(licenceRegistration.getId()))
                    .get()
                    .satisfies(updatedLicenceRegistration ->
                            assertAllDocumentIdsNotEqual(updatedLicenceRegistration.getPdfDocumentId(), licenceRegistration.getPdfDocumentId())
                    );
            assertThat(markRegistrationJpaRepository.findById(markRegistration.getId()))
                    .get()
                    .satisfies(updatedMarkRegistration ->
                            assertAllDocumentIdsNotEqual(updatedMarkRegistration.getPdfDocumentId(), markRegistration.getPdfDocumentId())
                    );
        }

        @Test
        void givenDFEA3318BegleitdokumenteDisabled_whenProcessWithoutFilter_thenUpdatedEventsSentForAllRegistrations() {
            final var licenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence());
            final var markRegistration = storageHelper.store(RegistrationGenerator.generateAsMark());

            handlerUnderTest.process(null);

            verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(argThat(argument -> argument.getId().equals(licenceRegistration.getId())));
            verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(argThat(argument -> argument.getId().equals(markRegistration.getId())));
        }

        @Test
        void givenDFEA3318BegleitdokumenteDisabled_whenProcessWithFilter_thenSelectedDocumentIdsRegeneratedAndOthersUnchanged() {
            final var selectedLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence());
            final var selectedMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark());
            final var skippedLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence());
            final var skippedMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark());

            handlerUnderTest.process(List.of(selectedMarkRegistration.getId(), selectedLicenceRegistration.getId()));

            assertThat(licenceRegistrationJpaRepository.findById(selectedLicenceRegistration.getId()))
                    .get()
                    .satisfies(updatedLicenceRegistration ->
                            assertAllDocumentIdsNotEqual(updatedLicenceRegistration.getPdfDocumentId(), selectedLicenceRegistration.getPdfDocumentId())
                    );
            assertThat(markRegistrationJpaRepository.findById(selectedMarkRegistration.getId()))
                    .get()
                    .satisfies(updatedMarkRegistration ->
                            assertAllDocumentIdsNotEqual(updatedMarkRegistration.getPdfDocumentId(), selectedMarkRegistration.getPdfDocumentId())
                    );
            assertThat(licenceRegistrationJpaRepository.findById(skippedLicenceRegistration.getId()))
                    .get()
                    .satisfies(licenceRegistration ->
                            assertAllDocumentIdsEqual(licenceRegistration.getPdfDocumentId(), skippedLicenceRegistration.getPdfDocumentId())
                    );
            assertThat(markRegistrationJpaRepository.findById(skippedMarkRegistration.getId()))
                    .get()
                    .satisfies(markRegistration ->
                            assertAllDocumentIdsEqual(markRegistration.getPdfDocumentId(), skippedMarkRegistration.getPdfDocumentId())
                    );
        }
    }

    private static void assertAllDocumentIdsEqual(final DocumentId documentId1, final DocumentId documentId2) {
        assertThat(documentId1.getDe()).isEqualTo(documentId2.getDe());
        assertThat(documentId1.getFr()).isEqualTo(documentId2.getFr());
        assertThat(documentId1.getIt()).isEqualTo(documentId2.getIt());
        assertThat(documentId1.getEn()).isEqualTo(documentId2.getEn());
    }

    private static void assertAllDocumentIdsNotEqual(final DocumentId documentId1, final DocumentId documentId2) {
        assertThat(documentId1.getDe()).isNotEqualTo(documentId2.getDe());
        assertThat(documentId1.getFr()).isNotEqualTo(documentId2.getFr());
        assertThat(documentId1.getIt()).isNotEqualTo(documentId2.getIt());
        assertThat(documentId1.getEn()).isNotEqualTo(documentId2.getEn());
    }

}