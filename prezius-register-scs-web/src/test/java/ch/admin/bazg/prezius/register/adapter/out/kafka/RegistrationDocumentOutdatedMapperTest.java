package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.RegistrationSubtype;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertWith;

class RegistrationDocumentOutdatedMapperTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private final RegistrationDocumentOutdatedMapper mapper = new RegistrationDocumentOutdatedMapperImpl();

    @ParameterizedTest
    @MethodSource("provideRegistrations")
    void givenRegistration_whenMappingToAvroReferences_thenAllReferenceFieldsAreMapped(
            final Registration registration,
            final RegistrationSubtype expectedSubtype) {
        final var references = mapper.toAvroReferences(registration);

        assertWith(references.getRegistrationReference(), reference -> {
            assertThat(reference.getRegistrationId()).isEqualTo(registration.getId().toString());
            assertThat(reference.getSubtype()).isEqualTo(expectedSubtype);
            assertThat(reference.getType()).isEqualTo(registration.getType().name());
            assertThat(reference.getBusinessId()).isEqualTo(registration.getBusinessId());
        });
    }

    private static Stream<Arguments> provideRegistrations() {
        return Stream.of(
                Arguments.of(
                        RegistrationGenerator.generateAsMark(builder -> builder
                                .markType(MarkType.RESPONSIBILITY_MARK)
                                .businessId("mark-business-id")),
                        RegistrationSubtype.RESPONSIBILITY_MARK),
                Arguments.of(
                        RegistrationGenerator.generateAsLicence(builder -> builder
                                .licenceType(LicenceType.PURCHASE_REGISTRATION)
                                .businessId("licence-business-id")),
                        RegistrationSubtype.PURCHASE_REGISTRATION)
        );
    }
}
