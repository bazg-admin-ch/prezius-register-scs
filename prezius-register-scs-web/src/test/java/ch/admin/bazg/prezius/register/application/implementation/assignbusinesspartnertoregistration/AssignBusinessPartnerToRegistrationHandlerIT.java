package ch.admin.bazg.prezius.register.application.implementation.assignbusinesspartnertoregistration;

import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.RegistrationJpaRepository;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationUpdatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.message.SendNotificationPort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.exception.BusinessPartnerNotFoundException;
import ch.admin.bazg.prezius.register.domain.exception.CannotReassignBusinessPartnerException;
import ch.admin.bazg.prezius.register.domain.exception.LegacyOwnerNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class AssignBusinessPartnerToRegistrationHandlerIT extends ITBase {

    private static final String BUSINESS_PARTNER_ID1 = "BP_TEST_001";
    private static final String BUSINESS_PARTNER_ID2 = "BP_TEST_002";

    private final AssignBusinessPartnerToRegistrationHandler handlerUnderTest;

    private final RegistrationJpaRepository registrationJpaRepository;
    @MockitoBean
    private final SendNotificationPort sendNotificationPort;
    @MockitoBean
    private final SendRegistrationUpdatedEventPort sendRegistrationUpdatedEventPort;

    @Test
    void whenBusinessPartnerDoesNotExist_thenThrowException() {
        final var ids = List.of(UUID.randomUUID());
        assertThrows(BusinessPartnerNotFoundException.class, () -> handlerUnderTest.assign("RANDOM_ID", ids));
    }

    @Test
    void whenLegacyOwnerDoesNotExist_thenThrowException() {
        storeOnboardedBusinessPartners();
        final var ids = List.of(UUID.randomUUID());

        assertThrows(LegacyOwnerNotFoundException.class, () -> handlerUnderTest.assign(BUSINESS_PARTNER_ID1, ids));
    }

    @Test
    void whenMatchedBusinessPartnerIsSetAndValueChanges_thenThrowException() {
        storeOnboardedBusinessPartners();
        final var legacyOwners = storeLegacyOwners();
        final var ids = List.of(legacyOwners.get(1).getId());

        assertThrows(CannotReassignBusinessPartnerException.class, () -> handlerUnderTest.assign(BUSINESS_PARTNER_ID1, ids));
    }

    @Test
    void whenMatchedBusinessPartnerIsSetAndValueDoesNotChange_thenDoNothing() {
        storeOnboardedBusinessPartners();
        final var legacyOwners = storeLegacyOwners();

        handlerUnderTest.assign(BUSINESS_PARTNER_ID1, List.of(legacyOwners.getFirst().getId()));

        final var legacyOwner = legacyOwnerJpaRepository.findById(legacyOwners.getFirst().getId());
        assertThat(legacyOwner).isPresent();
        assertThat(legacyOwner.get().getMatchedBusinessPartner().getId()).isEqualTo(BUSINESS_PARTNER_ID1);
        verify(sendRegistrationUpdatedEventPort, never()).sendRegistrationUpdatedEvent(any());
    }

    @Test
    void whenMatchedBusinessPartnerIsNoSet_thenSetMatchedBusinessPartnerAndPublishEvent() {
        storeOnboardedBusinessPartners();
        final var legacyOwners = storeLegacyOwners();
        storeRegistrations(legacyOwners.get(2));

        handlerUnderTest.assign(BUSINESS_PARTNER_ID1, List.of(legacyOwners.get(2).getId()));

        final var legacyOwner = legacyOwnerJpaRepository.findById(legacyOwners.get(2).getId());
        assertThat(legacyOwner).isPresent();
        assertThat(legacyOwner.get().getMatchedBusinessPartner().getId()).isEqualTo(BUSINESS_PARTNER_ID1);
        final var registrations = registrationJpaRepository.findAll();
        assertThat(registrations)
                .hasSize(2)
                .allMatch(registration -> registration.getBusinessPartner().getId().equals(BUSINESS_PARTNER_ID1));
        verify(sendNotificationPort, times(1)).sendMarksAuthorizationsTransferredNotification(BUSINESS_PARTNER_ID1);
        verify(sendRegistrationUpdatedEventPort, times(2)).sendRegistrationUpdatedEvent(any());
    }

    private void storeOnboardedBusinessPartners() {
        storageHelper.store(OnboardedBusinessPartnerGenerator.generate(obp -> obp.id(BUSINESS_PARTNER_ID1)));
        storageHelper.store(OnboardedBusinessPartnerGenerator.generate(obp -> obp.id(BUSINESS_PARTNER_ID2)));
    }

    private List<LegacyOwner> storeLegacyOwners() {
        final var bp1 = onboardedBusinessPartnerJpaRepository.findById(BUSINESS_PARTNER_ID1).orElse(null);
        final var bp2 = onboardedBusinessPartnerJpaRepository.findById(BUSINESS_PARTNER_ID2).orElse(null);
        return List.of(
                storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.matchedBusinessPartner(bp1).legacySequenceNumber(123L))),
                storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.matchedBusinessPartner(bp2).legacySequenceNumber(456L))),
                storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.matchedBusinessPartner(null).legacySequenceNumber(789L))));
    }

    private void storeRegistrations(final LegacyOwner legacyOwner) {
        storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.legacyOwner(legacyOwner).businessPartner(null)));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.legacyOwner(legacyOwner).businessPartner(null)));
    }
}
