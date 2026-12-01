package ch.admin.bazg.prezius.register.application.services;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.BlockReason;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationAction;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.ServletSemanticAuthorization;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.togglz.core.context.FeatureContext;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationAction.Kind.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RegistrationActionsServiceTest {
    private final ServletSemanticAuthorization authorization = mock(ServletSemanticAuthorization.class);
    private final RegistrationActionsService serviceUnderTest = new RegistrationActionsService(authorization);
    private final RegistrationActionsGuard.ActionAvailability allowed = new RegistrationActionsGuard.ActionAvailability(true, null, null);

    @BeforeEach
    void setUp() {
        resetContextAndFeatures();
    }

    @AfterEach
    void tearDown() {
        resetContextAndFeatures();
    }

    private void resetContextAndFeatures() {
        SecurityContextHolder.clearContext();
        FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
        FeatureContext.getFeatureManager().enable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void whenPublicAccessHasNoToken_thenOnlyPdfExportRegardlessOfFlags(final boolean prezius, final boolean documents) {
        setFeatures(prezius, documents);
        assertThat(serviceUnderTest.determine(RegistrationGenerator.generateAsMark(), allowed, allowed))
                .extracting(RegistrationAction::kind).containsExactly(EXPORT_PDF);
    }

    @Test
    void whenSpringAnonymousUserLoadsDetail_thenOnlyPdfExport() {
        SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken("test", "anonymousUser",
                List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))));

        assertThat(serviceUnderTest.determine(RegistrationGenerator.generateAsMark(), allowed, allowed))
                .extracting(RegistrationAction::kind).containsExactly(EXPORT_PDF);
    }

    @Test
    void whenSystemContextTokenHasNoEffectiveUser_thenPublicPdfRemainsAvailable() {
        when(authorization.getAuthenticationToken()).thenReturn(JeapAuthenticationTestTokenBuilder.create()
                .withContext(JeapAuthenticationContext.SYS).build());

        assertThat(serviceUnderTest.determine(RegistrationGenerator.generateAsMark(), allowed, allowed))
                .extracting(RegistrationAction::kind).containsExactly(EXPORT_PDF);
    }

    @ParameterizedTest
    @CsvSource({"true,true,true", "true,false,true", "false,true,false", "false,false,false"})
    void whenOwnerLoadsDetail_thenOwnerActionsDependOnlyOnPreziusFlag(final boolean prezius, final boolean documents, final boolean visible) {
        final var registration = RegistrationGenerator.generateAsLicence();
        authenticateOwner(registration);
        setFeatures(prezius, documents);

        final var result = serviceUnderTest.determine(registration, allowed, allowed);

        assertThat(result).extracting(RegistrationAction::kind)
                .containsExactlyElementsOf(visible ? List.of(RETRIEVE_DOCUMENTS, REQUEST_RENEWAL, REQUEST_DELETION) : List.of());
    }

    @ParameterizedTest
    @CsvSource({
            "true,true,true,MANAGE_DOCUMENTS|EDIT_MARK_ATTRIBUTES|DEACTIVATE",
            "true,true,false,EDIT_MARK_ATTRIBUTES|DEACTIVATE",
            "true,false,true,MANAGE_DOCUMENTS", "true,false,false,-",
            "false,true,true,MANAGE_DOCUMENTS|DEACTIVATE", "false,true,false,DEACTIVATE",
            "false,false,true,MANAGE_DOCUMENTS", "false,false,false,-"
    })
    void whenEmployeeLoadsDetail_thenFlagsRemainIndependent(final boolean mark, final boolean prezius,
                                                            final boolean documents, final String expectedKinds) {
        final var registration = mark ? RegistrationGenerator.generateAsMark() : RegistrationGenerator.generateAsLicence();
        authenticateEmployee();
        setFeatures(prezius, documents);

        final var result = serviceUnderTest.determine(registration, allowed, allowed);

        assertThat(result).extracting(action -> action.kind().name())
                .containsExactlyElementsOf(expectedKinds.equals("-") ? List.of() : List.of(expectedKinds.split("\\|")));
    }

    @ParameterizedTest
    @EnumSource(value = MarkType.class, names = {"MELTERS_MARK", "INDIVIDUAL_MELTERS_MARK", "ASSAYERS_MARK"})
    void whenEmployeeIsBlockedByMinimumMarks_thenSwitchToLicenceInsteadOfDeactivate(final MarkType type) {
        final var registration = RegistrationGenerator.generateAsMark(builder -> builder.markType(type));
        final UUID licenceId = UUID.randomUUID();
        authenticateEmployee();
        final var blocked = new RegistrationActionsGuard.ActionAvailability(false, BlockReason.MIN_MARKS_GUARD, licenceId);

        final var result = serviceUnderTest.determine(registration, blocked, allowed);

        assertThat(result).extracting(RegistrationAction::kind).containsExactly(MANAGE_DOCUMENTS, EDIT_MARK_ATTRIBUTES, SWITCH_TO_LICENCE);
        assertThat(result.getLast().targetRegistrationId()).isEqualTo(licenceId);
        assertThat(result.getLast().dialog()).isNotNull();
    }

    @ParameterizedTest
    @EnumSource(value = MarkType.class, names = {"MELTERS_MARK", "INDIVIDUAL_MELTERS_MARK", "ASSAYERS_MARK"})
    void whenOwnerRenewsLinkedMark_thenSwitchToItsLicence(final MarkType type) {
        final var registration = RegistrationGenerator.generateAsMark(builder -> builder.markType(type));
        final UUID licenceId = UUID.randomUUID();
        authenticateOwner(registration);
        final var renewal = new RegistrationActionsGuard.ActionAvailability(false, BlockReason.RENEWAL_VIA_LICENCE, licenceId);

        final var result = serviceUnderTest.determine(registration, allowed, renewal);

        assertThat(result).extracting(RegistrationAction::kind).containsExactly(RETRIEVE_DOCUMENTS, SWITCH_TO_LICENCE, REQUEST_DELETION);
        assertThat(result.get(1).targetRegistrationId()).isEqualTo(licenceId);
        assertThat(result.get(1).dialog()).isNotNull();
    }

    @ParameterizedTest
    @EnumSource(value = MarkType.class, names = {"RESPONSIBILITY_MARK", "COLLECTIVE_RESPONSIBILITY_MARK", "INDIVIDUAL_MELTERS_MARK"})
    void whenOwnerCanDeleteDirectly_thenRequestDeletionWithoutLicenceDialog(final MarkType type) {
        final var registration = RegistrationGenerator.generateAsMark(builder -> builder.markType(type));
        final UUID registrationId = UUID.randomUUID();
        ReflectionTestUtils.setField(registration, "id", registrationId);
        authenticateOwner(registration);

        final var deletion = serviceUnderTest.determine(registration, allowed, allowed).getLast();

        assertThat(deletion.kind()).isEqualTo(REQUEST_DELETION);
        assertThat(deletion.targetRegistrationId()).isEqualTo(registrationId);
        assertThat(deletion.dialog()).isNull();
    }

    @ParameterizedTest
    @CsvSource({"MELTERS_MARK,meltersMark", "ASSAYERS_MARK,assayersMark"})
    void whenOwnerDeletesEstablishedLinkedMark_thenSelectItsConfirmationDialog(final MarkType type, final String dialogType) {
        final var registration = RegistrationGenerator.generateAsMark(builder -> builder.markType(type));
        authenticateOwner(registration);

        final var deletion = serviceUnderTest.determine(registration, allowed, allowed).getLast();

        assertThat(deletion.kind()).isEqualTo(REQUEST_DELETION);
        assertThat(deletion.dialog().textKey()).isEqualTo("i18n.detailview.deletion.modal.requestDeletion." + dialogType + ".infoText");
    }

    @ParameterizedTest
    @EnumSource(value = BlockReason.class, names = {"TYPE_NOT_ALLOWED", "REGISTRATION_INACTIVE"})
    void whenOwnerRegistrationIsBlocked_thenHideMutationActions(final BlockReason reason) {
        final var registration = RegistrationGenerator.generateAsMark();
        authenticateOwner(registration);
        final var blocked = new RegistrationActionsGuard.ActionAvailability(false, reason, null);

        assertThat(serviceUnderTest.determine(registration, blocked, blocked))
                .extracting(RegistrationAction::kind).containsExactly(RETRIEVE_DOCUMENTS);
    }

    @ParameterizedTest
    @EnumSource(value = BlockReason.class, names = {"TYPE_NOT_ALLOWED", "REGISTRATION_INACTIVE"})
    void whenEmployeeRegistrationIsBlocked_thenHideDeactivation(final BlockReason reason) {
        authenticateEmployee();
        final var blocked = new RegistrationActionsGuard.ActionAvailability(false, reason, null);

        assertThat(serviceUnderTest.determine(RegistrationGenerator.generateAsMark(), blocked, blocked))
                .extracting(RegistrationAction::kind).containsExactly(MANAGE_DOCUMENTS, EDIT_MARK_ATTRIBUTES);
    }

    @Test
    void whenLoggedInUserDoesNotOwnRegistration_thenNoActionsIncludingPdf() {
        when(authorization.getAuthenticationToken()).thenReturn(JeapAuthenticationTestTokenBuilder.create().build());

        assertThat(serviceUnderTest.determine(RegistrationGenerator.generateAsMark(), allowed, allowed)).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({"-1,false", "0,false", "1,true", "90,true", "91,false"})
    void whenOwnerResponsibilityMarkExpires_thenWarnOnlyWithinNextNinetyDays(final int days, final boolean warning) {
        final var registration = RegistrationGenerator.generateAsMark(b -> b.expiresOn(LocalDate.now().plusDays(days)));
        authenticateOwner(registration);

        final var renewal = serviceUnderTest.determine(registration, allowed, allowed).stream()
                .filter(action -> action.kind() == REQUEST_RENEWAL).findFirst().orElseThrow();

        assertThat(renewal.expiryWarningDays()).isEqualTo(warning ? days : null);
    }

    @Test
    void whenOwnerResponsibilityMarkHasNoExpiry_thenNoExpiryWarning() {
        final var registration = RegistrationGenerator.generateAsMark(b -> b.expiresOn(null));
        authenticateOwner(registration);

        assertThat(serviceUnderTest.determine(registration, allowed, allowed))
                .allSatisfy(action -> assertThat(action.expiryWarningDays()).isNull());
    }

    @Test
    void whenOwnerCollectiveMarkExpiresSoon_thenNoResponsibilityMarkWarning() {
        final var registration = RegistrationGenerator.generateAsMark(b -> b.markType(MarkType.COLLECTIVE_RESPONSIBILITY_MARK).expiresOn(LocalDate.now().plusDays(1)));
        authenticateOwner(registration);

        assertThat(serviceUnderTest.determine(registration, allowed, allowed))
                .allSatisfy(action -> assertThat(action.expiryWarningDays()).isNull());
    }

    @Test
    void whenLoggedInUserLoadsLegacyMarkWithoutOnboardedPartner_thenNoOwnerActions() {
        final var registration = RegistrationGenerator.generateAsMark(b -> b.businessPartner(null));
        when(authorization.getAuthenticationToken()).thenReturn(JeapAuthenticationTestTokenBuilder.create().build());

        assertThat(serviceUnderTest.determine(registration, allowed, allowed)).isEmpty();
    }

    private void authenticateOwner(final Registration registration) {
        when(authorization.getAuthenticationToken()).thenReturn(JeapAuthenticationTestTokenBuilder.create().build());
        when(authorization.getPartnersForRole("registration", "read")).thenReturn(List.of(registration.getBusinessPartner().getTechnicalId()));
    }

    private void authenticateEmployee() {
        when(authorization.getAuthenticationToken()).thenReturn(JeapAuthenticationTestTokenBuilder.create().build());
        when(authorization.hasRoleForAllPartners("marklicence-registration", "update")).thenReturn(true);
    }

    private void setFeatures(final boolean prezius, final boolean documents) {
        FeatureContext.getFeatureManager().setFeatureState(new org.togglz.core.repository.FeatureState(FeatureFlags.PREZIUS_3_0, prezius));
        FeatureContext.getFeatureManager().setFeatureState(new org.togglz.core.repository.FeatureState(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE, documents));
    }
}
