package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.PreziusRegistrationSurveillanceDueEventPayload;
import ch.admin.bazg.prezius.PreziusRegistrationSurveillanceDueEventReferences;
import ch.admin.bazg.prezius.RegistrationReference;
import ch.admin.bazg.prezius.RegistrationSubtype;
import ch.admin.bazg.prezius.SurveillanceDueBusinessPartnerReference;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PreziusRegistrationSurveillanceDueEventBuilderTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Test
    void build_whenInputValid_thenBuildEvent() {
        final var registrationReference = RegistrationReference.newBuilder()
                                                                 .setRegistrationId("registration-id")
                                                                 .setRegistrationBusinessId("business-id")
                                                                 .setSubtype(RegistrationSubtype.PURCHASE_REGISTRATION)
                                                                 .build();
        final var businessPartnerReference = SurveillanceDueBusinessPartnerReference.newBuilder()
                                                                                      .setBusinessPartnerId("bp-id")
                                                                                      .build();
        final var references = PreziusRegistrationSurveillanceDueEventReferences.newBuilder()
                                                                                  .setRegistrationReference(registrationReference)
                                                                                  .setBusinessPartnerReference(businessPartnerReference)
                                                                                  .build();
        final var payload = PreziusRegistrationSurveillanceDueEventPayload.newBuilder()
                                                                            .setBusinessPartnerRegistrations(List.of())
                                                                            .build();

        final var event = PreziusRegistrationSurveillanceDueEventBuilder.create()
                                                                        .registrationSurveillanceDueReferences(references)
                                                                        .registrationSurveillanceDuePayload(payload)
                                                                        .idempotenceId("idempotence-id")
                                                                        .build();

        assertThat(event.getReferences().getRegistrationReference().getRegistrationId()).isEqualTo("registration-id");
        assertThat(event.getReferences().getRegistrationReference().getSubtype()).isEqualTo(RegistrationSubtype.PURCHASE_REGISTRATION);
        assertThat(event.getReferences().getBusinessPartnerReference().getBusinessPartnerId()).isEqualTo("bp-id");
        assertThat(event.getPayload()).isEqualTo(payload);
        assertThat(event.getIdentity().getIdempotenceId()).isEqualTo("idempotence-id");
    }

    @Test
    void build_whenRegistrationReferenceMissingRequiredField_thenThrow() {
        final var builder = RegistrationReference.newBuilder()
                                                  .setRegistrationBusinessId("business-id")
                                                  .setSubtype(RegistrationSubtype.PURCHASE_REGISTRATION);

        assertThatThrownBy(builder::build).isInstanceOf(RuntimeException.class);
    }

}
