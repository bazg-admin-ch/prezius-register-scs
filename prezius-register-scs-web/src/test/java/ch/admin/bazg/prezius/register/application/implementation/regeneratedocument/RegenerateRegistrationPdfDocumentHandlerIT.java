package ch.admin.bazg.prezius.register.application.implementation.regeneratedocument;

import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationDocumentOutdatedEventPort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.registration.DocumentIdGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.togglz.core.context.FeatureContext;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class RegenerateRegistrationPdfDocumentHandlerIT extends ITBase {

    @MockitoBean
    private SendRegistrationDocumentOutdatedEventPort sendRegistrationDocumentOutdatedEventPort;

    private final RegenerateRegistrationPdfDocumentHandler handlerUnderTest;

    @Test
    void whenDocumentIsOutdated_thenMarkAsGeneratedAndPublishEvent() {
        final var registration = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .modifiedAt(LocalDateTime.now().minusDays(1))));
        final var originalPdfDocumentId = registration.getPdfDocumentId();

        handlerUnderTest.process(registration.getId());

        final var foundRegistration = registrationJpaRepository.findById(registration.getId()).orElseThrow();
        assertThat(foundRegistration.getPdfDocumentId()).isNotEqualTo(originalPdfDocumentId);
        assertThat(foundRegistration.getPdfDocumentId().getLastGeneratedAt()).isNotNull();
        verify(sendRegistrationDocumentOutdatedEventPort).sendRegistrationDocumentOutdatedEvent(
                argThat(argument -> argument.getId().equals(registration.getId())));
    }

    @Test
    void whenDocumentIsUpToDate_thenDoNotPublishEvent() {
        final var originalDocument = DocumentIdGenerator.generate(b -> b.lastGeneratedAt(LocalDateTime.now().plusMinutes(2)));
        final var registration = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                        .modifiedAt(LocalDateTime.now().minusHours(2))
                        .pdfDocumentId(originalDocument)));

        handlerUnderTest.process(registration.getId());

        final var foundRegistration = registrationJpaRepository.findById(registration.getId()).orElseThrow();
        assertThat(foundRegistration.getPdfDocumentId().getDe()).isEqualTo(originalDocument.getDe());
        assertThat(foundRegistration.getPdfDocumentId().getLastGeneratedAt()).isEqualToIgnoringNanos(originalDocument.getLastGeneratedAt());
        verify(sendRegistrationDocumentOutdatedEventPort, never()).sendRegistrationDocumentOutdatedEvent(registration);
    }

    @Test
    void whenRegistrationDoesNotExist_thenThrowNotFoundException() {
        final UUID registrationId = UUID.randomUUID();

        assertThatThrownBy(() -> handlerUnderTest.process(registrationId))
                .isInstanceOf(RegistrationNotFoundException.class);
    }

    @Test
    void whenFF3318isDisabled_thenDoNothing() {
        FeatureContext.getFeatureManager().disable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
        final var registration = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .modifiedAt(LocalDateTime.now().minusDays(1))));
        final var originalPdfDocumentId = registration.getPdfDocumentId();

        handlerUnderTest.process(registration.getId());

        final var foundRegistration = registrationJpaRepository.findById(registration.getId()).orElseThrow();
        assertThat(foundRegistration.getPdfDocumentId()).usingRecursiveComparison().isEqualTo(originalPdfDocumentId);
        verify(sendRegistrationDocumentOutdatedEventPort, never()).sendRegistrationDocumentOutdatedEvent(registration);
    }

    @AfterEach
    void enableFeatureFlag() {
        FeatureContext.getFeatureManager().enable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
    }

}
