package ch.admin.bazg.prezius.register.application.implementation.searchunmatchedlegacyowners;

import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.LegacyOwnerJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.RegistrationChangeLogJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.RegistrationJpaRepository;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.SearchUnmatchedLegacyOwnersUseCase;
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

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SearchUnmatchedLegacyOwnersHandlerIT extends TestContainerITBase {

    private final StorageHelper storageHelper;
    private final SearchUnmatchedLegacyOwnersHandler handlerUnderTest;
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
    void search_whenNameIsSet_thenReturnRightResults() {
        final var savedLegacyOwners = storeLegacyOwners();

        final var results = handlerUnderTest.search(SearchUnmatchedLegacyOwnersUseCase.Input.builder()
                                                                                            .name("doe")
                                                                                            .pageIndex(0)
                                                                                            .pageSize(5)
                                                                                            .build());

        assertThat(results)
                .hasSize(2)
                .map(LegacyOwner::getId)
                .containsExactlyInAnyOrder(savedLegacyOwners.getFirst().getId(), savedLegacyOwners.get(1).getId());
    }

    @Test
    void search_whenAddressStreetIsSet_thenReturnRightResults() {
        final var savedLegacyOwners = storeLegacyOwners();

        final var results = handlerUnderTest.search(SearchUnmatchedLegacyOwnersUseCase.Input.builder()
                                                                                            .addressStreet("Street")
                                                                                            .pageIndex(0)
                                                                                            .pageSize(5)
                                                                                            .build());

        assertThat(results)
                .hasSize(2)
                .map(LegacyOwner::getId)
                .containsExactlyInAnyOrder(savedLegacyOwners.getFirst().getId(), savedLegacyOwners.get(1).getId());
    }

    @Test
    void search_whenCityIsSet_thenReturnRightResults() {
        final var savedLegacyOwners = storeLegacyOwners();

        final var results = handlerUnderTest.search(SearchUnmatchedLegacyOwnersUseCase.Input.builder()
                                                                                            .city("Don")
                                                                                            .pageIndex(0)
                                                                                            .pageSize(5)
                                                                                            .build());

        assertThat(results)
                .hasSize(2)
                .map(LegacyOwner::getId)
                .containsExactlyInAnyOrder(savedLegacyOwners.getFirst().getId(), savedLegacyOwners.get(1).getId());
    }

    @Test
    void search_whenCountryIsSet_thenReturnRightResults() {
        final var savedLegacyOwners = storeLegacyOwners();

        final var results = handlerUnderTest.search(SearchUnmatchedLegacyOwnersUseCase.Input.builder()
                                                                                            .country("KiNGdOm")
                                                                                            .pageIndex(0)
                                                                                            .pageSize(5)
                                                                                            .build());

        assertThat(results)
                .hasSize(2)
                .map(LegacyOwner::getId)
                .containsExactlyInAnyOrder(savedLegacyOwners.getFirst().getId(), savedLegacyOwners.get(1).getId());
    }

    @Test
    void search_whenNumberIsSet_thenReturnRightResults() {
        final var savedLegacyOwners = storeLegacyOwners();

        final var results = handlerUnderTest.search(SearchUnmatchedLegacyOwnersUseCase.Input.builder()
                                                                                            .number("45")
                                                                                            .pageIndex(0)
                                                                                            .pageSize(5)
                                                                                            .build());

        assertThat(results)
                .hasSize(2)
                .map(LegacyOwner::getId)
                .containsExactlyInAnyOrder(savedLegacyOwners.getFirst().getId(), savedLegacyOwners.get(1).getId());
    }

    @Test
    void search_whenUnmatchedIsSet_thenReturnRightResults() {
        final var savedLegacyOwners = storeLegacyOwners();

        final var results = handlerUnderTest.search(SearchUnmatchedLegacyOwnersUseCase.Input.builder()
                                                                                            .pageIndex(0)
                                                                                            .pageSize(5)
                                                                                            .build());

        assertThat(results)
                .hasSize(3)
                .map(LegacyOwner::getId)
                .containsExactlyInAnyOrder(savedLegacyOwners.getFirst().getId(), savedLegacyOwners.get(1).getId(), savedLegacyOwners.get(2).getId());
    }

    @Test
    void search_whenPageIsSet_thenReturnRightResults() {
        final var savedLegacyOwners = storeLegacyOwners();

        final var results = handlerUnderTest.search(SearchUnmatchedLegacyOwnersUseCase.Input.builder()
                                                                                            .pageIndex(1)
                                                                                            .pageSize(2)
                                                                                            .build());

        assertThat(results)
                .hasSize(1)
                .map(LegacyOwner::getId)
                .containsExactly(savedLegacyOwners.get(1).getId());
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
