package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class MarkRegistrationJpaAdapterIT extends ITBase {

    private final MarkRegistrationJpaAdapter adapterUnderTest;

    @Test
    void getById_whenCalledWithValidId_thenReturnsLicenceRegistration() {
        final long sequenceNumber1 = 3031L;
        final long sequenceNumber2 = 3032L;
        final long sequenceNumberToBeIgnored = 3039L;
        final var storedMarkRegistration1 = storageHelper.store(
                RegistrationGenerator.generateAsMark(r -> r.shabSequenceNumber(sequenceNumber1).markType(MarkType.RESPONSIBILITY_MARK)));
        storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.shabSequenceNumber(sequenceNumber1).markType(MarkType.COLLECTIVE_RESPONSIBILITY_MARK)));
        storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.shabSequenceNumber(sequenceNumber1).markType(MarkType.INDIVIDUAL_MELTERS_MARK)));
        storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.shabSequenceNumber(sequenceNumber2).markType(MarkType.ASSAYERS_MARK)));
        storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.shabSequenceNumber(sequenceNumberToBeIgnored)));

        final var result = adapterUnderTest.getById(storedMarkRegistration1.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(storedMarkRegistration1.getId());
    }

    @Test
    void getByShabSequenceNumbers_whenCalledWithValidLegacySequenceNumbers_thenReturnsMarkRegistrations() {
        final long sequenceNumber1 = 3031L;
        final long sequenceNumber2 = 3032L;
        final long sequenceNumberToBeIgnored = 3039L;
        final var storedMarkRegistration1 = storageHelper.store(
                RegistrationGenerator.generateAsMark(r -> r.shabSequenceNumber(sequenceNumber1).markType(MarkType.RESPONSIBILITY_MARK)));
        final var storedMarkRegistration2 = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.shabSequenceNumber(sequenceNumber1).markType(MarkType.COLLECTIVE_RESPONSIBILITY_MARK)));
        final var storedMarkRegistration3 = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.shabSequenceNumber(sequenceNumber1).markType(MarkType.INDIVIDUAL_MELTERS_MARK)));
        final var storedMarkRegistration4 = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.shabSequenceNumber(sequenceNumber2).markType(MarkType.ASSAYERS_MARK)));
        final var storedMarkRegistrationToBeIgnored = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.shabSequenceNumber(sequenceNumberToBeIgnored)));

        final var resultList = adapterUnderTest.getByShabSequenceNumbers(List.of(sequenceNumber1, sequenceNumber2));

        assertThat(resultList)
                .hasSize(4)
                .map(MarkRegistration::getId)
                .contains(storedMarkRegistration1.getId(), storedMarkRegistration2.getId(), storedMarkRegistration3.getId(), storedMarkRegistration4.getId())
                .doesNotContain(storedMarkRegistrationToBeIgnored.getId());
    }

    @Test
    void getByShabSequenceNumbers_whenNoMarkRegistrationWithGivenIdIsPresent_thenReturnsEmpty() {
        storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.shabSequenceNumber(100L)));

        final var resultList = adapterUnderTest.getByShabSequenceNumbers(List.of(101L));

        assertThat(resultList).isEmpty();
    }

    @Test
    void getByShabSequenceNumbersWithEagerlyFetchedObjects_whenCalledWithValidLegacySequenceNumbers_thenReturnsMarkRegistrations() {
        // Given
        final long sequenceNumber1 = 3031L;
        final long sequenceNumberToBeIgnored = 3039L;
        final var storedMarkRegistration1 = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.shabSequenceNumber(sequenceNumber1).markType(MarkType.RESPONSIBILITY_MARK)));
        final var storedMarkRegistration2 = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.shabSequenceNumber(sequenceNumber1).markType(MarkType.COLLECTIVE_RESPONSIBILITY_MARK)));
        final var storedMarkRegistrationToBeIgnored = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.shabSequenceNumber(sequenceNumberToBeIgnored)));
        final var storedMarkDescriptor = storageHelper.store(MarkDescriptorGenerator.generate());
        final var storedMarkFrame = storageHelper.store(MarkFrameGenerator.generate());
        storageHelper.store(MarkDescriptorToMarkRegistration.createNew(storedMarkDescriptor, storedMarkRegistration1));
        storageHelper.store(MarkFrameToMarkRegistration.createNew(storedMarkFrame, storedMarkRegistration1));

        // WHen
        final var resultList = adapterUnderTest.getByShabSequenceNumbersWithEagerlyFetchedObjects(List.of(sequenceNumber1));

        // Then
        assertThat(resultList)
                .hasSize(2)
                .map(MarkRegistration::getId)
                .contains(storedMarkRegistration1.getId(), storedMarkRegistration2.getId())
                .doesNotContain(storedMarkRegistrationToBeIgnored.getId());
        assertThat(resultList.getFirst().getMarkDescriptorToMarkRegistrationSet())
                .hasSize(1);
        assertThat(resultList.getFirst().getMarkFrameToMarkRegistrationSet())
                .hasSize(1);
        assertThat(resultList.get(1).getMarkDescriptorToMarkRegistrationSet())
                .isEmpty();
        assertThat(resultList.get(1).getMarkFrameToMarkRegistrationSet())
                .isEmpty();
    }

    @Test
    void getByShabSequenceNumbersWithEagerlyFetchedObjects_whenNoMarkRegistrationWithGivenIdIsPresent_thenReturnsEmpty() {
        storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.shabSequenceNumber(100L)));

        final var resultList = adapterUnderTest.getByShabSequenceNumbersWithEagerlyFetchedObjects(List.of(101L));

        assertThat(resultList).isEmpty();
    }

    @Test
    void getByShabSequenceNumberAndType_whenCalledWithValidLegacySequenceNumbers_thenReturnsMarkRegistration() {
        final long sequenceNumber1 = 3031L;
        final long sequenceNumber2 = 3032L;
        final var storedMarkRegistration1 = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r
                .shabSequenceNumber(sequenceNumber1).markType(MarkType.RESPONSIBILITY_MARK)));
        storageHelper.store(RegistrationGenerator.generateAsMark(r -> r
                .shabSequenceNumber(sequenceNumber1).markType(MarkType.COLLECTIVE_RESPONSIBILITY_MARK)));
        storageHelper.store(RegistrationGenerator.generateAsMark(r -> r
                .shabSequenceNumber(sequenceNumber2).markType(MarkType.RESPONSIBILITY_MARK)));

        final var resultList = adapterUnderTest.getByShabSequenceNumberAndType(sequenceNumber1, MarkType.RESPONSIBILITY_MARK);

        assertThat(resultList)
                .isPresent()
                .map(MarkRegistration::getId)
                .contains(storedMarkRegistration1.getId());
    }

    @Test
    void getByShabSequenceNumberAndType_whenNoMarkRegistrationWithGivenIdIsPresent_thenReturnsEmpty() {
        storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.shabSequenceNumber(100L).markType(MarkType.RESPONSIBILITY_MARK)));

        final var resultList = adapterUnderTest.getByShabSequenceNumberAndType(101L, MarkType.MELTERS_MARK);

        assertThat(resultList).isEmpty();
    }

    @Test
    void getByLegacyOwnerId_whenCalledWithValidLegacyOwnerId_thenReturnsLicenceRegistrations() {
        final var legacyOwners = Stream.of(1, 2, 3)
                .map(i -> LegacyOwnerGenerator.generate())
                .peek(lo -> storageHelper.store(lo)).toList();
        Stream.of(  legacyOwners.getFirst(),
                    legacyOwners.get(1),
                    legacyOwners.get(1),
                    legacyOwners.get(1),
                    legacyOwners.getLast())
                .forEach(lo -> storageHelper.store(
                        RegistrationGenerator.generateAsMark(r -> r.legacyOwner(lo))));

        final var resultList = adapterUnderTest.getByLegacyOwnerId(legacyOwners.get(1).getId());

        assertThat(resultList).hasSize(3);
        assertThat(resultList).extracting(mr -> mr.getLegacyOwner().getId()).containsOnly(legacyOwners.get(1).getId());
    }

    @Test
    void getAllByBusinessPartnerIdAndMarkType_whenCalledWithValidBusinessPartnerIdAndMarkType_thenReturnsMatchingMarkRegistrations() {
        final var businessPartner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_ADAPTER_TEST")));
        final var otherBusinessPartner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_ADAPTER_TEST_OTHER")));
        final var storedMarkRegistration1 = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r
                .businessPartner(businessPartner).markType(MarkType.MELTERS_MARK).shabSequenceNumber(300001)));
        final var storedMarkRegistration2 = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r
                .businessPartner(businessPartner).markType(MarkType.MELTERS_MARK).shabSequenceNumber(300002)));
        final var storedMarkRegistrationOtherType = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r
                .businessPartner(businessPartner).markType(MarkType.ASSAYERS_MARK).shabSequenceNumber(300003)));
        final var storedMarkRegistrationOtherBusinessPartner = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r
                .businessPartner(otherBusinessPartner).markType(MarkType.MELTERS_MARK).shabSequenceNumber(300004)));

        final var resultList = adapterUnderTest.getAllByBusinessPartnerIdAndMarkType(businessPartner.getId(), MarkType.MELTERS_MARK);

        assertThat(resultList)
                .hasSize(2)
                .map(MarkRegistration::getId)
                .contains(storedMarkRegistration1.getId(), storedMarkRegistration2.getId())
                .doesNotContain(storedMarkRegistrationOtherType.getId(), storedMarkRegistrationOtherBusinessPartner.getId());
    }

    @Test
    void getAllByBusinessPartnerIdAndMarkType_whenNoMarkRegistrationMatches_thenReturnsEmpty() {
        final var businessPartner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_ADAPTER_TEST_EMPTY")));
        storageHelper.store(RegistrationGenerator.generateAsMark(r -> r
                .businessPartner(businessPartner).markType(MarkType.ASSAYERS_MARK).shabSequenceNumber(300005)));

        final var resultList = adapterUnderTest.getAllByBusinessPartnerIdAndMarkType(businessPartner.getId(), MarkType.MELTERS_MARK);

        assertThat(resultList).isEmpty();
    }

}