package ch.admin.bazg.prezius.register.application.implementation.query;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.BlockReason;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationAction;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.togglz.core.context.FeatureContext;

import java.util.List;

import static ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationAction.Kind.*;
import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class GetRegistrationActionsIT extends ITBase {
    private final GetMarkRegistrationHandler markHandlerUnderTest;
    private final GetLicenceRegistrationHandler licenceHandlerUnderTest;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
        FeatureContext.getFeatureManager().enable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void whenOwnerLoadsLastIndividualMark_thenActionsSwitchToItsPersistedLicence() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_ACTION_OWNER")));
        final var licence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b.businessPartner(bp).licenceType(LicenceType.INDIVIDUAL_MELTERS_LICENCE)));
        final var mark = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b.businessPartner(bp).markType(MarkType.INDIVIDUAL_MELTERS_MARK).licenceRegistration(licence)));
        SecurityContextHolder.getContext().setAuthentication(JeapAuthenticationTestTokenBuilder.create()
                .withBusinessPartnerRoles(bp.getTechnicalId(), "prezius_@registration_#read").build());

        final var result = markHandlerUnderTest.get(mark.getId());

        assertThat(result.deletable()).isFalse();
        assertThat(result.deleteBlockReason()).isEqualTo(BlockReason.MIN_MARKS_GUARD);
        assertThat(result.renewBlockReason()).isEqualTo(BlockReason.RENEWAL_VIA_LICENCE);
        assertThat(result.actions()).extracting(RegistrationAction::kind).containsExactly(RETRIEVE_DOCUMENTS, SWITCH_TO_LICENCE, SWITCH_TO_LICENCE);
        assertThat(result.actions().subList(1, 3)).allSatisfy(action -> {
            assertThat(action.targetRegistrationId()).isEqualTo(licence.getId());
            assertThat(action.dialog()).isNotNull();
        });
        assertThat(result.licenceRegistrationPair().getFirst().getLicenceType()).isEqualTo(LicenceType.INDIVIDUAL_MELTERS_LICENCE);
        assertThat(result.licenceRegistrationPair().getSecond()).isEqualTo(bp.getName());
    }

    @Test
    void whenOwnerLoadsIndividualMarkWithAnotherActiveMark_thenDeletionTargetsTheMark() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_ACTION_OWNER")));
        final var licence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b.businessPartner(bp).licenceType(LicenceType.INDIVIDUAL_MELTERS_LICENCE)));
        final var mark = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b.businessPartner(bp).markType(MarkType.INDIVIDUAL_MELTERS_MARK).licenceRegistration(licence)));
        storageHelper.store(RegistrationGenerator.generateAsMark(b -> b.businessPartner(bp).markType(MarkType.INDIVIDUAL_MELTERS_MARK)
                .licenceRegistration(licence).shabSequenceNumber(100124)));
        SecurityContextHolder.getContext().setAuthentication(JeapAuthenticationTestTokenBuilder.create()
                .withBusinessPartnerRoles(bp.getTechnicalId(), "prezius_@registration_#read").build());

        final var result = markHandlerUnderTest.get(mark.getId());

        assertThat(result.deletable()).isTrue();
        assertThat(result.actions()).extracting(RegistrationAction::kind).containsExactly(RETRIEVE_DOCUMENTS, SWITCH_TO_LICENCE, REQUEST_DELETION);
        assertThat(result.actions().getLast().targetRegistrationId()).isEqualTo(mark.getId());
        assertThat(result.actions().getLast().dialog()).isNull();
    }

    @ParameterizedTest
    @CsvSource({"PUBLIC,EXPORT_PDF", "SYSTEM_PUBLIC,EXPORT_PDF", "EMPLOYEE,MANAGE_DOCUMENTS|DEACTIVATE", "NON_OWNER,-"})
    void whenActorLoadsIndividualLicence_thenReturnOnlyTheirActions(final Actor actor, final String expectedKinds) {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate());
        final var licence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b.businessPartner(bp).licenceType(LicenceType.INDIVIDUAL_MELTERS_LICENCE)));
        if (actor != Actor.PUBLIC) {
            final var token = JeapAuthenticationTestTokenBuilder.create();
            if (actor == Actor.EMPLOYEE) token.withUserRoles("prezius_@marklicence-registration_#update");
            if (actor == Actor.SYSTEM_PUBLIC) token.withContext(JeapAuthenticationContext.SYS);
            SecurityContextHolder.getContext().setAuthentication(token.build());
        }

        final var result = licenceHandlerUnderTest.get(licence.getId());

        assertThat(result.actions()).extracting(action -> action.kind().name())
                .containsExactlyElementsOf(expectedKinds.equals("-") ? List.of() : List.of(expectedKinds.split("\\|")));
        assertThat(result.licenceRegistration().getLicenceType()).isEqualTo(LicenceType.INDIVIDUAL_MELTERS_LICENCE);
        assertThat(result.businessPartner().getName()).isEqualTo(bp.getName());
    }

    private enum Actor { PUBLIC, SYSTEM_PUBLIC, EMPLOYEE, NON_OWNER }
}
