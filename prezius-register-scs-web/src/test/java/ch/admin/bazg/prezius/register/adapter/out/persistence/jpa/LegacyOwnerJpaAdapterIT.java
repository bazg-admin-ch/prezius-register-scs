package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.common.TestContainerITBase;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.StorageHelper;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class LegacyOwnerJpaAdapterIT extends TestContainerITBase {

    private final StorageHelper storageHelper;
    private final LegacyOwnerJpaAdapter adapterUnderTest;
    private final LegacyOwnerJpaRepository legacyOwnerJpaRepository;
    private final RegistrationChangeLogJpaRepository registrationChangeLogJpaRepository;
    private final RegistrationJpaRepository registrationJpaRepository;

    @BeforeEach
    void cleanUp() {
        // the regular cleanup script is h2-specific (referential_integrity), hence a manual cleanup in this test
        registrationChangeLogJpaRepository.deleteAll();
        registrationJpaRepository.deleteAll();
        legacyOwnerJpaRepository.deleteAll();
    }

    @Test
    void store_whenStoredWithSetSequenceNumber_thenSetPassedSequenceNumber() {
        final var legacyOwner = LegacyOwnerGenerator.generate();

        final var created = adapterUnderTest.store(legacyOwner);

        final var foundLegacyOwner = legacyOwnerJpaRepository.findById(created.getId()).orElseThrow();
        assertThat(foundLegacyOwner.getId()).isEqualTo(created.getId());
        assertThat(foundLegacyOwner.getCreatedAt()).isNotNull();
    }

    @Test
    void getAllByLegacySequenceNumbers_whenCalledWithValidLegacySequenceNumbers_thenReturnsLegacyOwners() {
        final long sequenceNumber1 = 1001L;
        final long sequenceNumber2 = 1002L;
        final long sequenceNumber3 = 1003L;
        final var storedLegacyOwner1 = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber1)));
        final var storedLegacyOwner2 = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber2)));
        final var storedLegacyOwner3 = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber3)));

        final var resultList = adapterUnderTest.getAllByLegacySequenceNumbers(List.of(sequenceNumber1, sequenceNumber2, sequenceNumber3));

        assertThat(resultList)
                .hasSize(3)
                .map(LegacyOwner::getId)
                .contains(storedLegacyOwner1.getId(), storedLegacyOwner2.getId(), storedLegacyOwner3.getId());
    }

    @Test
    void getAllByLegacySequenceNumbers_whenNoLegacyOwnerWithGivenIdIsPresent_thenReturnsEmpty() {
        storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(99L)));

        final var resultList = adapterUnderTest.getAllByLegacySequenceNumbers(List.of(3L));

        assertThat(resultList).isEmpty();
    }

    @Test
    void getByLegacySequenceNumber_whenCalledWithValidLegacySequenceNumber_thenReturnsLegacyOwners() {
        final long sequenceNumber = 1001L;
        final var storedLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber)));

        final var resultList = adapterUnderTest.getByLegacySequenceNumber(sequenceNumber);

        assertThat(resultList)
                .isPresent()
                .map(LegacyOwner::getId)
                .contains(storedLegacyOwner.getId());
    }

    @Test
    void getByLegacySequenceNumber_whenNoLegacyOwnerWithGivenIdIsPresent_thenReturnsEmpty() {
        storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(99L)));

        final var resultList = adapterUnderTest.getByLegacySequenceNumber(3L);

        assertThat(resultList).isEmpty();
    }

    @Test
    void getById_whenLegacyOwnerExists_thenReturnLegacyOwner() {
        final var existingLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate());

        final var foundLegacyOwner = adapterUnderTest.getById(existingLegacyOwner.getId());

        assertThat(foundLegacyOwner).isPresent();
        assertThat(foundLegacyOwner.get().getId()).isEqualTo(existingLegacyOwner.getId());
    }

    @Test
    void getById_whenLegacyOwnerDoesNotExist_thenReturnEmpty() {
        storageHelper.store(LegacyOwnerGenerator.generate());

        final var foundLegacyOwner = adapterUnderTest.getById(UUID.randomUUID());

        assertThat(foundLegacyOwner).isEmpty();
    }

    @Test
    void search_whenNameIsSet_thenReturnRightResults() {
        final var savedLegacyOwners = storeLegacyOwners();

        final var results = adapterUnderTest.search(input -> input
                .name("doe")
                .pageIndex(0)
                .pageSize(5));

        assertThat(results)
                .hasSize(2)
                .map(LegacyOwner::getId)
                .containsExactlyInAnyOrder(savedLegacyOwners.getFirst().getId(), savedLegacyOwners.get(1).getId());
    }

    @Test
    void search_whenAddressStreetIsSet_thenReturnRightResults() {
        final var savedLegacyOwners = storeLegacyOwners();

        final var results = adapterUnderTest.search(input -> input
                .addressStreet("Street")
                .pageIndex(0)
                .pageSize(5));

        assertThat(results)
                .hasSize(2)
                .map(LegacyOwner::getId)
                .containsExactlyInAnyOrder(savedLegacyOwners.getFirst().getId(), savedLegacyOwners.get(1).getId());
    }

    @Test
    void search_whenCityIsSet_thenReturnRightResults() {
        final var savedLegacyOwners = storeLegacyOwners();

        final var results = adapterUnderTest.search(input -> input
                .city("Don")
                .pageIndex(0)
                .pageSize(5));

        assertThat(results)
                .hasSize(2)
                .map(LegacyOwner::getId)
                .containsExactlyInAnyOrder(savedLegacyOwners.getFirst().getId(), savedLegacyOwners.get(1).getId());
    }

    @Test
    void search_whenCountryIsSet_thenReturnRightResults() {
        final var savedLegacyOwners = storeLegacyOwners();

        final var results = adapterUnderTest.search(input -> input
                .country("KiNGdOm")
                .pageIndex(0)
                .pageSize(5));

        assertThat(results)
                .hasSize(2)
                .map(LegacyOwner::getId)
                .containsExactlyInAnyOrder(savedLegacyOwners.getFirst().getId(), savedLegacyOwners.get(1).getId());
    }

    @Test
    void search_whenNumberIsSet_thenReturnRightResults() {
        final var savedLegacyOwners = storeLegacyOwners();

        final var results = adapterUnderTest.search(input -> input
                .number("45")
                .pageIndex(0)
                .pageSize(5));

        assertThat(results)
                .hasSize(2)
                .map(LegacyOwner::getId)
                .containsExactlyInAnyOrder(savedLegacyOwners.getFirst().getId(), savedLegacyOwners.get(1).getId());
    }

    @Test
    void search_whenUnmatchedIsSet_thenReturnRightResults() {
        final var savedLegacyOwners = storeLegacyOwners();

        final var results = adapterUnderTest.search(input -> input
                .unmatched(true)
                .pageIndex(0)
                .pageSize(5));

        assertThat(results)
                .hasSize(3)
                .map(LegacyOwner::getId)
                .containsExactlyInAnyOrder(savedLegacyOwners.getFirst().getId(), savedLegacyOwners.get(1).getId(), savedLegacyOwners.get(2).getId());
    }

    @Test
    void search_whenPageIsSet_thenReturnRightResults() {
        final var savedLegacyOwners = storeLegacyOwners();

        final var results = adapterUnderTest.search(input -> input
                .pageIndex(1)
                .pageSize(2));

        assertThat(results)
                .hasSize(2)
                .map(LegacyOwner::getId)
                .containsExactly(savedLegacyOwners.get(3).getId(), savedLegacyOwners.get(1).getId());
    }

    private List<LegacyOwner> storeLegacyOwners() {
        final var businessPartner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate());

        return storageHelper.storeAll(
                LegacyOwnerGenerator.generate(lo -> lo
                        .name("John Doe")
                        .addressStreet1("Baker Street")
                        .addressStreet2("221B")
                        .addressStreet3("")
                        .addressCity("London")
                        .addressCountry("United Kingdom")
                        .legacySequenceNumber(12345L)
                        .matchedBusinessPartner(null)),
                LegacyOwnerGenerator.generate(lo -> lo
                        .name("Doe")
                        .addressStreet1("Street")
                        .addressStreet2("1B")
                        .addressStreet3("")
                        .addressCity("don")
                        .addressCountry("Kingdom")
                        .legacySequenceNumber(45L)
                        .matchedBusinessPartner(null)),
                LegacyOwnerGenerator.generate(lo -> lo
                        .name("Paul Atréides")
                        .addressStreet1("Rue du Sable")
                        .addressStreet2("666")
                        .addressStreet3("")
                        .addressCity("Arrakeen")
                        .addressCountry("Dune")
                        .legacySequenceNumber(324109)
                        .matchedBusinessPartner(null)),
                LegacyOwnerGenerator.generate(lo -> lo
                        .name("Never")
                        .addressStreet1("Return")
                        .addressStreet2("This")
                        .addressStreet3("Item")
                        .addressCity("Because")
                        .addressCountry("It is matched")
                        .legacySequenceNumber(99L)
                        .matchedBusinessPartner(businessPartner)));
    }
}