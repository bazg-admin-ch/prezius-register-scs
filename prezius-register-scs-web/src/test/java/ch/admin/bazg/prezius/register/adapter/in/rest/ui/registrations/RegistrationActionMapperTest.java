package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationAction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mapstruct.factory.Mappers;

import java.util.UUID;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RegistrationActionMapperTest {
    private final RegistrationActionMapper mapperUnderTest = Mappers.getMapper(RegistrationActionMapper.class);

    @ParameterizedTest
    @EnumSource(RegistrationAction.Kind.class)
    void toDto_whenActionIsProvided_thenPreserveExactWireKindAndTarget(final RegistrationAction.Kind kind) {
        final UUID target = UUID.randomUUID();
        final var dto = mapperUnderTest.toDto(new RegistrationAction(kind, "label", target, null, 12));
        assertThat(dto.getKind().getValue()).isEqualTo(kind.name());
        assertThat(dto.getLabelKey()).isEqualTo("label");
        assertThat(dto.getTargetRegistrationId()).isEqualTo(target);
        assertThat(dto.getDialog()).isNull();
        assertThat(dto.getExpiryWarningDays()).isEqualTo(12);
    }

    @Test
    void toDto_whenLicenceSwitchHasDialog_thenPreservePresentationKeys() {
        final var dto = mapperUnderTest.toDto(new RegistrationAction(RegistrationAction.Kind.SWITCH_TO_LICENCE, "label", UUID.randomUUID(),
                new RegistrationAction.Dialog("title", "text", "second", "confirm")));
        assertThat(dto.getDialog().getTitleKey()).isEqualTo("title");
        assertThat(dto.getDialog().getTextKey()).isEqualTo("text");
        assertThat(dto.getDialog().getSecondTextKey()).isEqualTo("second");
        assertThat(dto.getDialog().getConfirmLabelKey()).isEqualTo("confirm");
    }

    @Test
    void toDtos_whenActionsHaveDifferentTargets_thenPreserveTheirOrderAndTargets() {
        final UUID markId = UUID.randomUUID();
        final UUID licenceId = UUID.randomUUID();

        final var result = mapperUnderTest.toDtos(List.of(
                new RegistrationAction(RegistrationAction.Kind.RETRIEVE_DOCUMENTS, "documents", markId, null),
                new RegistrationAction(RegistrationAction.Kind.SWITCH_TO_LICENCE, "renewal", licenceId, null)));

        assertThat(result).extracting(dto -> dto.getKind().getValue()).containsExactly("RETRIEVE_DOCUMENTS", "SWITCH_TO_LICENCE");
        assertThat(result).extracting(dto -> dto.getTargetRegistrationId()).containsExactly(markId, licenceId);
    }
}
