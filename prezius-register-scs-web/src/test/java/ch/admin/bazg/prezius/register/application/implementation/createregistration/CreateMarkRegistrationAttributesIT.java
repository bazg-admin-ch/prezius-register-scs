package ch.admin.bazg.prezius.register.application.implementation.createregistration;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.common.exceptions.PreziusValidationException;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.CreateRegistrationUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.FetchStoredMarkImagePort;
import ch.admin.bazg.prezius.register.application.ports.out.GetRegistrationApplicationPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationCreatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.StoreMarkImagePort;
import ch.admin.bazg.prezius.register.application.ports.out.external.GetMarkImageFromInputPort;
import ch.admin.bazg.prezius.register.application.ports.out.message.SendNotificationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationSequenceNumberPort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.exception.MarkImageNotFoundException;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationApplicationGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CreateMarkRegistrationAttributesIT extends ITBase {
    @Autowired private CreateRegistrationUseCase createRegistration;
    @MockitoBean private GetRegistrationApplicationPort applications;
    @MockitoBean private GetMarkImageFromInputPort uploadedImages;
    @MockitoBean(extraInterfaces = ch.admin.bazg.prezius.register.application.ports.out.CheckStoredMarkImagePort.class)
    private FetchStoredMarkImagePort storedImages;
    @MockitoBean private StoreMarkImagePort imageWrites;
    @Autowired private GetRegistrationSequenceNumberPort sequences;
    @MockitoBean private SendRegistrationCreatedEventPort events;
    @MockitoBean private SendNotificationPort notifications;

    private static final MarkImageFile IMAGE = new MarkImageFile(new byte[]{1, 2, 3}, "image/png");

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void givenApplicationAttributes_whenCreating_thenPersistsAttributesOnMarkAndPublishesThem(final boolean withLicence) {
        final var frame = storageHelper.store(MarkFrameGenerator.generate());
        final var firstDescriptor = storageHelper.store(MarkDescriptorGenerator.generate());
        final var secondDescriptor = storageHelper.store(MarkDescriptorGenerator.generate());
        final RegistrationDetailType type = withLicence ? LicenceType.INDIVIDUAL_MELTERS_LICENCE : MarkType.RESPONSIBILITY_MARK;
        final var application = RegistrationApplicationGenerator.generate(b -> b.registrationDetailType(type)
                .charactersCombination("AB").numbersCombination("0012")
                .markFrameIds(List.of(frame.getId(), frame.getId()))
                .markDescriptorIds(List.of(firstDescriptor.getId(), secondDescriptor.getId(), firstDescriptor.getId())));
        when(applications.getById(application.id())).thenReturn(application);
        when(uploadedImages.getMarkImage(application.id())).thenReturn(IMAGE);

        createRegistration.create(application.id());

        final var mark = markRegistrationJpaRepository.findAll().getFirst();
        assertThat(mark.getCharactersCombination()).isEqualTo("AB");
        assertThat(mark.getNumbersCombination()).isEqualTo("0012");
        assertThat(mark.getMarkType()).isEqualTo(withLicence ? MarkType.INDIVIDUAL_MELTERS_MARK : MarkType.RESPONSIBILITY_MARK);
        assertThat(licenceRegistrationJpaRepository.count()).isEqualTo(withLicence ? 1 : 0);
        assertThat(markFrameToMarkRegistrationJpaRepository.findAll()).singleElement().satisfies(link -> {
            assertThat(link.getId().getMarkFrameId()).isEqualTo(frame.getId());
            assertThat(link.getId().getMarkRegistrationId()).isEqualTo(mark.getId());
        });
        assertThat(markDescriptorToMarkRegistrationJpaRepository.findAll())
                .extracting(link -> link.getId().getMarkDescriptorId()).containsExactlyInAnyOrder(firstDescriptor.getId(), secondDescriptor.getId());
        verify(events).sendRegistrationCreatedEvent(argThat(registration -> registration instanceof MarkRegistration m
                && "AB".equals(m.getCharactersCombination()) && m.getMarkDescriptorToMarkRegistrationSet().size() == 2), eq(application.id()), eq(!withLicence));
        verify(imageWrites).store(IMAGE, mark.getMarkType(), mark.getShabSequenceNumber());
        verifyNoInteractions(storedImages);
    }

    @Test
    void givenNoAttributesOrSource_whenCreating_thenPersistsEmptyAttributesAndUsesUploadedImage() {
        final var application = RegistrationApplicationGenerator.generate();
        when(applications.getById(application.id())).thenReturn(application);
        when(uploadedImages.getMarkImage(application.id())).thenReturn(IMAGE);

        createRegistration.create(application.id());

        final var mark = markRegistrationJpaRepository.findAll().getFirst();
        assertThat(mark.getCharactersCombination()).isNull();
        assertThat(mark.getNumbersCombination()).isNull();
        assertThat(mark.getMarkImageSourceRegistrationId()).isNull();
        assertThat(markFrameToMarkRegistrationJpaRepository.count()).isZero();
        assertThat(markDescriptorToMarkRegistrationJpaRepository.count()).isZero();
        verify(uploadedImages).getMarkImage(application.id());
        verify(imageWrites).store(IMAGE, mark.getMarkType(), mark.getShabSequenceNumber());
        verifyNoInteractions(storedImages);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void givenSourceMark_whenCreating_thenCopiesItsImageAndAttributesWithoutChangingSource(final boolean withAttributes) {
        final var source = RegistrationGenerator.generateAsMark(b -> b.markType(MarkType.RESPONSIBILITY_MARK)
                .shabSequenceNumber(777).charactersCombination(null).numbersCombination(null));
        if (withAttributes) {
            final var frame = storageHelper.store(MarkFrameGenerator.generate());
            final var descriptor = storageHelper.store(MarkDescriptorGenerator.generate());
            source.updateAttributes("SOURCE", "09", Set.of(MarkFrameToMarkRegistration.createNew(frame, source)),
                    Set.of(MarkDescriptorToMarkRegistration.createNew(descriptor, source)));
        }
        storageHelper.store(source);
        final var application = RegistrationApplicationGenerator.generate(b -> b.registrationDetailType(LicenceType.INDIVIDUAL_MELTERS_LICENCE)
                .markImageSourceRegistrationId(source.getId()).charactersCombination("IGNORED").markFrameIds(List.of(UUID.randomUUID())));
        when(applications.getById(application.id())).thenReturn(application);
        when(storedImages.fetch(source.getMarkType(), source.getShabSequenceNumber())).thenReturn(Optional.of(IMAGE));

        createRegistration.create(application.id());

        final var created = markRegistrationJpaRepository.findAll().stream().filter(m -> !m.getId().equals(source.getId())).findFirst().orElseThrow();
        assertThat(created.getCharactersCombination()).isEqualTo(withAttributes ? "SOURCE" : null);
        assertThat(created.getNumbersCombination()).isEqualTo(withAttributes ? "09" : null);
        assertThat(created.getMarkImageSourceRegistrationId()).isEqualTo(source.getId());
        assertThat(markFrameToMarkRegistrationJpaRepository.count()).isEqualTo(withAttributes ? 2 : 0);
        assertThat(markDescriptorToMarkRegistrationJpaRepository.count()).isEqualTo(withAttributes ? 2 : 0);
        assertThat(markRegistrationJpaRepository.findById(source.getId()).orElseThrow().getCharactersCombination()).isEqualTo(withAttributes ? "SOURCE" : null);
        verify(imageWrites).store(IMAGE, MarkType.INDIVIDUAL_MELTERS_MARK, 100002L);
        verifyNoInteractions(uploadedImages);
    }

    @ParameterizedTest
    @ValueSource(strings = {"frame", "descriptor", "source", "image"})
    void givenInvalidReference_whenCreatingLicenceWithMark_thenFailsBeforeAnyCreationSideEffect(final String missing) {
        final var builder = RegistrationApplicationGenerator.generate().toBuilder().registrationDetailType(LicenceType.INDIVIDUAL_MELTERS_LICENCE);
        if (missing.equals("frame")) builder.markFrameIds(List.of(UUID.randomUUID()));
        if (missing.equals("descriptor")) builder.markDescriptorIds(List.of(UUID.randomUUID()));
        if (missing.equals("source")) builder.markImageSourceRegistrationId(UUID.randomUUID());
        if (missing.equals("image")) {
            final var source = storageHelper.store(RegistrationGenerator.generateAsMark());
            builder.markImageSourceRegistrationId(source.getId());
        }
        final var before = registrationJpaRepository.count();
        final var application = builder.build();
        when(applications.getById(application.id())).thenReturn(application);
        when(uploadedImages.getMarkImage(any())).thenReturn(IMAGE);

        final var expectedException = switch (missing) {
            case "frame", "descriptor" -> PreziusValidationException.class;
            case "source" -> RegistrationNotFoundException.class;
            case "image" -> MarkImageNotFoundException.class;
            default -> throw new IllegalArgumentException(missing);
        };
        assertThatThrownBy(() -> createRegistration.create(application.id())).isInstanceOf(expectedException);

        assertThat(registrationJpaRepository.count()).isEqualTo(before);
        assertThat(registrationChangeLogJpaRepository.count()).isZero();
        verifyNoInteractions(imageWrites, events, notifications, uploadedImages);
        // cleanup.sql starts the real sequence at 100001; failure must leave that value available.
        assertThat(sequences.incrementAndGetSequenceNumber()).isEqualTo(100001L);
    }
}
