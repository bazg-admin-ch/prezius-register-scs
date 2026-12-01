package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class OnboardedBusinessPartnerJpaAdapterIT extends ITBase {

    private final OnboardedBusinessPartnerJpaAdapter adapterUnderTest;
    private final OnboardedBusinessPartnerJpaRepository businessPartnerJpaRepository;

    @Test
    void store_whenStoredWithSetSequenceNumber_thenSetPassedSequenceNumber() {
        final var bpId = "BP_123";
        final var uidValidUntil = LocalDate.of(2026, 6, 30);
        final var businessPartner = OnboardedBusinessPartnerGenerator.generate(bp -> bp
                .id(bpId)
                .uid("CHE-123.456.789")
                .uidValidUntil(uidValidUntil));

        final var created = adapterUnderTest.store(businessPartner);

        final var foundRegistration = businessPartnerJpaRepository.findById(created.getId()).orElseThrow();
        assertThat(foundRegistration.getId()).isEqualTo(bpId);
        assertThat(foundRegistration.getUid()).isEqualTo("CHE-123.456.789");
        assertThat(foundRegistration.getUidValidUntil()).isEqualTo(uidValidUntil);
    }

    @Test
    void getById_whenBpExists_thenReturnBp() {
        final var existingBp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate());

        final var foundBp = adapterUnderTest.getById(existingBp.getId());

        assertThat(foundBp).isPresent();
        assertThat(foundBp.get().getId()).isEqualTo(existingBp.getId());
    }

    @Test
    void getById_whenBpDoesNotExist_thenReturnEmpty() {
        storageHelper.store(OnboardedBusinessPartnerGenerator.generate());

        final var foundBp = adapterUnderTest.getById("1345");

        assertThat(foundBp).isEmpty();
    }

    @Test
    void storeAll_whenStoredWithSetSequenceNumber_thenSetPassedSequenceNumber() {
        final var bpId1 = "BP_123";
        final var bpId2 = "BP_456";
        final var businessPartner1 = OnboardedBusinessPartnerGenerator.generate(bp -> bp.id(bpId1));
        final var businessPartner2 = OnboardedBusinessPartnerGenerator.generate(bp -> bp.id(bpId2));

        final List<OnboardedBusinessPartner> storedBusinessPartners = adapterUnderTest.storeAll(
                List.of(businessPartner1, businessPartner2));

        assertThat(storedBusinessPartners).hasSize(2);

        final var foundRegistration1 = businessPartnerJpaRepository.findById(storedBusinessPartners.getFirst().getId()).orElseThrow();
        final var foundRegistration2 = businessPartnerJpaRepository.findById(storedBusinessPartners.get(1).getId()).orElseThrow();

        assertThat(foundRegistration1.getId()).isEqualTo(bpId1);
        assertThat(foundRegistration2.getId()).isEqualTo(bpId2);
    }

}