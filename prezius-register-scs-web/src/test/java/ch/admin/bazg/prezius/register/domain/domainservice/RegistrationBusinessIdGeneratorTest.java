package ch.admin.bazg.prezius.register.domain.domainservice;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class RegistrationBusinessIdGeneratorTest {

    @ParameterizedTest(name = """
            When testMethod {0} and sequenceNumber {1}, then return {2}
            """)
    @MethodSource("toMarkTypeArguments")
    void generate(final RegistrationDetailType registrationDetailType, final int sequenceNo, final String expectedBusinessId) {
        final String result = RegistrationBusinessIdGenerator.generate(registrationDetailType, sequenceNo);

        assertThat(result).isEqualTo(expectedBusinessId);
    }

    private static Stream<Arguments> toMarkTypeArguments() {
        return Stream.of(
                Arguments.of(MarkType.COLLECTIVE_RESPONSIBILITY_MARK, 1, "PMCM-000001"),
                Arguments.of(MarkType.RESPONSIBILITY_MARK, 47, "PMRM-000047"),
                Arguments.of(MarkType.INDIVIDUAL_MELTERS_MARK, 264, "PMIM-000264"),
                Arguments.of(MarkType.ASSAYERS_MARK, 9463, "PMAM-009463"),
                Arguments.of(MarkType.MELTERS_MARK, 73876, "PMMM-073876"),
                Arguments.of(LicenceType.MELTERS_LICENCE, 579360, "PMML-579360"),
                Arguments.of(LicenceType.INDIVIDUAL_MELTERS_LICENCE, 20, "PMIL-000020"),
                Arguments.of(LicenceType.ASSAYER_LICENCE, 300, "PMAL-000300"),
                Arguments.of(LicenceType.PURCHASE_LICENCE, 4000, "PMPL-004000"),
                Arguments.of(LicenceType.PURCHASE_REGISTRATION, 50000, "PMPR-050000"),
                Arguments.of(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING, 600000, "PMTL-600000"));

    }

}