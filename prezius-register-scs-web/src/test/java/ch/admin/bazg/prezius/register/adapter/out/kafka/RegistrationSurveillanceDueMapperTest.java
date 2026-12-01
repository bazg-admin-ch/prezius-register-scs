package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.RegistrationSubtype;
import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertWith;

class RegistrationSurveillanceDueMapperTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private final RegistrationSurveillanceDueMapper mapper = new RegistrationSurveillanceDueMapperImpl();

    @Test
    void toAvroReferences_whenPurchaseRegistrationGiven_thenReferencesAreMapped() {
        final var businessPartner = OnboardedBusinessPartnerGenerator.generate(bp -> bp.id("BP_TEST_001"));
        final var registration = RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.PURCHASE_REGISTRATION)
                .businessPartner(businessPartner));

        assertWith(mapper.toAvroReferences(registration), references -> {
            assertThat(references.getRegistrationReference().getRegistrationId()).isEqualTo(registration.getId().toString());
            assertThat(references.getRegistrationReference().getRegistrationBusinessId()).isEqualTo(registration.getBusinessId());
            assertThat(references.getRegistrationReference().getSubtype()).isEqualTo(RegistrationSubtype.PURCHASE_REGISTRATION);
            assertThat(references.getRegistrationReference().getType()).isEqualTo(registration.getType().name());
            assertThat(references.getBusinessPartnerReference().getType()).isEqualTo("BusinessPartner");
            assertThat(references.getBusinessPartnerReference().getBusinessPartnerId()).isEqualTo(businessPartner.getBusinessPartnerId());
        });
    }

    @Test
    void toAvroPayload_whenRegistrationsGiven_thenPayloadListsAllOfThem() {
        final var licence = RegistrationGenerator.generateAsLicence();
        final var mark = RegistrationGenerator.generateAsMark();

        final var payload = mapper.toAvroPayload(List.of(licence, mark));

        assertThat(payload.getBusinessPartnerRegistrations()).hasSize(2);
        assertThat(payload.getBusinessPartnerRegistrations().getFirst().getRegistrationId()).isEqualTo(licence.getId().toString());
        assertThat(payload.getBusinessPartnerRegistrations().getFirst().getDetailType()).isEqualTo(RegistrationSubtype.MELTERS_LICENCE);
        assertThat(payload.getBusinessPartnerRegistrations().get(1).getRegistrationId()).isEqualTo(mark.getId().toString());
        assertThat(payload.getBusinessPartnerRegistrations().get(1).getDetailType()).isEqualTo(RegistrationSubtype.RESPONSIBILITY_MARK);
    }

    @Test
    void mapToAvroSubType_whenMarkTypeGiven_thenMapped() {
        assertThat(mapper.mapToAvroSubType(MarkType.RESPONSIBILITY_MARK)).isEqualTo(RegistrationSubtype.RESPONSIBILITY_MARK);
    }

    @Test
    void mapToAvroSubType_whenLicenceTypeGiven_thenMapped() {
        assertThat(mapper.mapToAvroSubType(LicenceType.PURCHASE_REGISTRATION)).isEqualTo(RegistrationSubtype.PURCHASE_REGISTRATION);
    }

    @ParameterizedTest
    @EnumSource(MarkType.class)
    void mapToAvroSubType_whenAnyMarkTypeGiven_thenMappedToMatchingSubtype(final MarkType markType) {
        assertThat(mapper.mapToAvroSubType(markType)).isEqualTo(RegistrationSubtype.valueOf(markType.name()));
    }

    @ParameterizedTest
    @EnumSource(LicenceType.class)
    void mapToAvroSubType_whenAnyLicenceTypeGiven_thenMappedToMatchingSubtype(final LicenceType licenceType) {
        assertThat(mapper.mapToAvroSubType(licenceType)).isEqualTo(RegistrationSubtype.valueOf(licenceType.name()));
    }

}
