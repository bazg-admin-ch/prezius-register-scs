package ch.admin.bazg.prezius.register.application.services;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class RegistrationDeletionGuardIT extends ITBase {

    private final RegistrationDeletionGuard guardUnderTest;

    @Test
    void givenLicenceRegistration_whenCanDelete_thenAlwaysDeletable() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_LICENCE")));
        final var licence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b.businessPartner(bp)));

        assertThat(guardUnderTest.canDelete(licence)).isTrue();
    }

    @Test
    void givenMarkTypeNotLinkedToLicence_whenCanDelete_thenDeletableEvenIfSoleActiveMark() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_NOT_GUARDED")));
        final var mark = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .businessPartner(bp)
                .markType(MarkType.RESPONSIBILITY_MARK)));

        assertThat(guardUnderTest.canDelete(mark)).isTrue();
    }

    @Test
    void givenGuardedMarkTypeAndOnlyActiveMarkOfType_whenCanDelete_thenNotDeletable() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_SOLE_MARK")));
        final var mark = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .businessPartner(bp)
                .markType(MarkType.MELTERS_MARK)));

        assertThat(guardUnderTest.canDelete(mark)).isFalse();
    }

    @Test
    void givenGuardedMarkTypeAndAnotherActiveMarkOfSameType_whenCanDelete_thenDeletable() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_TWO_MARKS")));
        final var mark = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .businessPartner(bp)
                .markType(MarkType.MELTERS_MARK)
                .shabSequenceNumber(200001)));
        storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .businessPartner(bp)
                .markType(MarkType.MELTERS_MARK)
                .shabSequenceNumber(200002)));

        assertThat(guardUnderTest.canDelete(mark)).isTrue();
    }

    @Test
    void givenGuardedMarkTypeAndOtherMarkIsInactive_whenCanDelete_thenNotDeletable() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_ONE_INACTIVE")));
        final var mark = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .businessPartner(bp)
                .markType(MarkType.MELTERS_MARK)
                .shabSequenceNumber(200003)));
        final var inactiveMark = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .businessPartner(bp)
                .markType(MarkType.MELTERS_MARK)
                .shabSequenceNumber(200004)));
        inactiveMark.delete();
        storageHelper.store(inactiveMark);

        assertThat(guardUnderTest.canDelete(mark)).isFalse();
    }

    @Test
    void givenMarkWithoutBusinessPartner_whenCanDelete_thenDeletable() {
        final var mark = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .businessPartner(null)
                .markType(MarkType.MELTERS_MARK)));

        assertThat(guardUnderTest.canDelete(mark)).isTrue();
    }
}
