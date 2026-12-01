package ch.admin.bazg.prezius.register.adapter.in.kafka;

import ch.admin.bazg.notification.infrastructure.kafka.event.NotificationCreateNotificationCommand;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.event.application.ApplicationType;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationSubtype;
import ch.admin.bazg.prezius.register.application.ports.out.GetRegistrationApplicationPort;
import ch.admin.bazg.prezius.register.application.ports.out.StoreMarkImagePort;
import ch.admin.bazg.prezius.register.application.ports.out.external.GetMarkImageFromInputPort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.common.generators.event.PreziusApplicationApprovedEventGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationApplicationGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CollectiveMarkApprovalIT extends ITBase {

    @Autowired
    private PreziusApplicationApprovedEventAdapter adapter;
    @MockitoBean
    private GetRegistrationApplicationPort applications;
    @MockitoBean
    private GetMarkImageFromInputPort images;
    @MockitoBean
    private StoreMarkImagePort imageStore;
    @MockitoBean
    private TransactionalOutbox outbox;

    private final PreziusApplicationApprovedEventGenerator events = new PreziusApplicationApprovedEventGenerator();

    @Test
    void givenCollectiveMarkApproval_whenDeliveredTwice_thenOneRegistrationAndPrimaryEventAreProduced() {
        final var applicationId = UUID.randomUUID();
        when(applications.getById(applicationId)).thenReturn(RegistrationApplicationGenerator.generate(a -> a
                .id(applicationId).registrationDetailType(MarkType.COLLECTIVE_RESPONSIBILITY_MARK)));
        when(images.getMarkImage(applicationId)).thenReturn(new MarkImageFile(new byte[]{1, 2, 3}, "image/png"));
        final var event = events.generate(applicationId.toString(), ApplicationType.NEW_REGISTRATION);

        adapter.process(event);
        adapter.process(event);

        final var registration = registrationJpaRepository.findAll().getFirst();
        assertThat(registrationJpaRepository.count()).isEqualTo(1);
        assertThat(registration.getBusinessId()).isEqualTo("PMCM-100001");
        assertThat(registration.getExpiresOn()).isEqualTo(registration.getRegisteredOn().plusYears(20));
        final var captured = ArgumentCaptor.forClass(PreziusRegistrationCreatedEvent.class);
        verify(outbox).sendMessage(captured.capture(), eq(PreziusRegistrationCreatedEvent.TypeRef.DEFAULT_TOPIC));
        final var reference = captured.getValue().getReferences().getRegistrationReference();
        assertThat(reference.getRegistrationId()).isEqualTo(registration.getId().toString());
        assertThat(reference.getSubtype()).isEqualTo(RegistrationSubtype.COLLECTIVE_RESPONSIBILITY_MARK);
        assertThat(reference.getIsPrimaryRegistration()).isTrue();
        assertThat(reference.getCreatedByApplicationId()).isEqualTo(applicationId.toString());
        verify(outbox).sendMessage(any(NotificationCreateNotificationCommand.class), eq(NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC));
        verify(imageStore).store(any(), eq(MarkType.COLLECTIVE_RESPONSIBILITY_MARK), eq(100001L));
    }

    @ParameterizedTest
    @EnumSource(value = ApplicationType.class, names = {"RENEWAL", "DELETION"})
    void givenCollectiveMarkLifecycleApproval_whenDeliveredTwice_thenOneUpdateIsProduced(final ApplicationType applicationType) {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_001")));
        final var previousExpiry = LocalDate.now().plusYears(3);
        final var registration = storageHelper.store(RegistrationGenerator.generateAsMark(m -> m
                .markType(MarkType.COLLECTIVE_RESPONSIBILITY_MARK).businessPartner(bp).expiresOn(previousExpiry)));
        final var applicationId = UUID.randomUUID();
        when(applications.getById(applicationId)).thenReturn(RegistrationApplicationGenerator.generate(a -> a
                .id(applicationId).subjectRegistrationId(registration.getId()).registrationDetailType(MarkType.COLLECTIVE_RESPONSIBILITY_MARK)));
        final var event = events.generate(applicationId.toString(), applicationType);

        adapter.process(event);
        adapter.process(event);

        final var updated = registrationJpaRepository.findById(registration.getId()).orElseThrow();
        if (applicationType == ApplicationType.RENEWAL) {
            assertThat(updated.getExpiresOn()).isEqualTo(previousExpiry.plusYears(20));
        } else {
            assertThat(updated.getDeletedOn()).isEqualTo(LocalDate.now());
        }
        assertThat(registrationChangeLogJpaRepository.getByRegistrationId(registration.getId())).hasSize(1);
        final var captured = ArgumentCaptor.forClass(PreziusRegistrationUpdatedEvent.class);
        verify(outbox).sendMessage(captured.capture(), eq(PreziusRegistrationUpdatedEvent.TypeRef.DEFAULT_TOPIC));
        final var reference = captured.getValue().getReferences().getRegistrationReference();
        assertThat(reference.getRegistrationId()).isEqualTo(registration.getId().toString());
        assertThat(reference.getSubtype()).isEqualTo(RegistrationSubtype.COLLECTIVE_RESPONSIBILITY_MARK);
        assertThat(reference.getUpdatedByApplicationId()).isEqualTo(applicationId.toString());
        verify(outbox).sendMessage(any(NotificationCreateNotificationCommand.class), eq(NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC));
    }
}
