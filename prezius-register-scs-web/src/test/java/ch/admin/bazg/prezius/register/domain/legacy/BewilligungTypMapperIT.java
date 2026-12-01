package ch.admin.bazg.prezius.register.domain.legacy;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ActiveProfiles("test")
@SpringBootTest(classes = {BewilligungTypMapperImpl.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class BewilligungTypMapperIT {

    private final BewilligungTypMapper mapperUnderTest;

    @ParameterizedTest(name = "When bewilligungTyp = {0}, then return {2}")
    @MethodSource("toLicenceTypeArguments")
    void toLicenceType(final int bewilligungTyp, final LicenceType expectedLicenceType, final boolean expectException) {
        if (expectException) {
            assertThrows(RuntimeException.class, () -> mapperUnderTest.toLicenceType(bewilligungTyp));
        } else {
            final var result = mapperUnderTest.toLicenceType(bewilligungTyp);
            assertThat(result).isEqualTo(expectedLicenceType);
        }
    }

    private static Stream<Arguments> toLicenceTypeArguments() {
        return Stream.of(
                Arguments.of(1, null, true),
                Arguments.of(2, LicenceType.ASSAYER_LICENCE, false),
                Arguments.of(3, LicenceType.MELTERS_LICENCE, false),
                Arguments.of(4, null, true),
                Arguments.of(5, LicenceType.PURCHASE_REGISTRATION, false),
                Arguments.of(6, LicenceType.PURCHASE_LICENCE, false),
                Arguments.of(7, LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING, false));
    }

    @ParameterizedTest(name = "When licenceType = {0}, then return {1}")
    @MethodSource("toBewilligungTypArguments")
    void toBewilligungTyp(final LicenceType licenceType, final int expectedBewilligungTyp, final boolean expectException) {
        if (expectException) {
            assertThrows(RuntimeException.class, () -> mapperUnderTest.toBewilligungTyp(licenceType));
        } else {
            assertThat(mapperUnderTest.toBewilligungTyp(licenceType)).isEqualTo(expectedBewilligungTyp);
        }
    }

    private static Stream<Arguments> toBewilligungTypArguments() {
        return Stream.of(
                Arguments.of(LicenceType.ASSAYER_LICENCE, 2, false),
                Arguments.of(LicenceType.MELTERS_LICENCE, 3, false),
                Arguments.of(LicenceType.PURCHASE_REGISTRATION, 5, false),
                Arguments.of(LicenceType.PURCHASE_LICENCE, 6, false),
                Arguments.of(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING, 7, false),
                Arguments.of(LicenceType.INDIVIDUAL_MELTERS_LICENCE, 99, true));
    }

    @Test
    void toLicenceTypeOutdated_whenUnknownBewilligungTyp_thenThrowException() {
        assertThrows(RuntimeException.class, () -> mapperUnderTest.toLicenceType(99));
    }
}
