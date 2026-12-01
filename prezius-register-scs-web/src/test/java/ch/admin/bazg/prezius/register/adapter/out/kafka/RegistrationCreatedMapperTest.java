package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.common.domain.register.AgreementType;
import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationSubtype;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertWith;

class RegistrationCreatedMapperTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    RegistrationCreatedMapper mapperUnderTest = new RegistrationCreatedMapperImpl();

    @ParameterizedTest
    @MethodSource("provideTestData")
    void whenRegistrationProvided_thenAvroEventIsGenerated(final Registration registration, final RegistrationSubtype subType, final boolean expectedIsPrimaryRegistration, final UUID expectedCreatedByApplicationId) {
        assertWith(mapperUnderTest.toAvroReferences(registration, expectedIsPrimaryRegistration, expectedCreatedByApplicationId), eventReferences -> {
            assertThat(eventReferences.getRegistrationReference()).isNotNull();
            assertThat(eventReferences.getRegistrationReference().getType()).isEqualTo(registration.getType().name());
            assertThat(eventReferences.getRegistrationReference().getRegistrationId()).isEqualTo(registration.getId().toString());
            assertThat(eventReferences.getRegistrationReference().getBusinessId()).isEqualTo(registration.getBusinessId());
            assertThat(eventReferences.getRegistrationReference().getBusinessPartnerId()).isEqualTo("partner-12345");
            assertThat(eventReferences.getRegistrationReference().getSubtype()).isEqualTo(subType);
            assertThat(eventReferences.getRegistrationReference().getIsPrimaryRegistration()).isEqualTo(expectedIsPrimaryRegistration);
            assertThat(eventReferences.getRegistrationReference().getCreatedByApplicationId()).isEqualTo(expectedCreatedByApplicationId != null ? expectedCreatedByApplicationId.toString() : null);
        });
    }

    @ParameterizedTest
    @EnumSource(MarkType.class)
    @EnumSource(LicenceType.class)
    void whenAbstractRegistrationTypeGiven_thenMappingToAvroTypeIsCorrect(final RegistrationDetailType subType) {
        Assertions.assertThatCode(() -> mapperUnderTest.mapToAvroSubType(subType))
                  .doesNotThrowAnyException();
    }

    @Test
    void whenNoMarkTypeOrLicenceTypeProvided_thenExceptionIsThrown() {
        Assertions.assertThatThrownBy(() -> mapperUnderTest.mapToAvroSubType(AgreementType.AGREEMENT_TYPE_ONE))
                  .isInstanceOf(IllegalArgumentException.class);
    }

    public static Stream<Arguments> provideTestData() {
        return Stream.of(
                Arguments.of(LicenceRegistration
                                     .builder()
                                      .businessId("my-licence-registration-business-id")
                                      .businessPartner(OnboardedBusinessPartner.builder().id("partner-12345").build())
                                     .licenceType(LicenceType.MELTERS_LICENCE)
                                     .build(),
                             RegistrationSubtype.MELTERS_LICENCE,
                             true,
                             UUID.randomUUID()),
                Arguments.of(MarkRegistration
                                     .builder()
                                      .businessId("my-mark-registration-business-id")
                                      .businessPartner(OnboardedBusinessPartner.builder().id("partner-12345").build())
                                     .markType(MarkType.COLLECTIVE_RESPONSIBILITY_MARK)
                                     .build(),
                             RegistrationSubtype.COLLECTIVE_RESPONSIBILITY_MARK,
                             false,
                             null));
    }

}
