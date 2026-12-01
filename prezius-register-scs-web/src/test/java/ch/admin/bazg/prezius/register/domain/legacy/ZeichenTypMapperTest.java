package ch.admin.bazg.prezius.register.domain.legacy;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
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
@SpringBootTest(classes = {ZeichenTypMapperImpl.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class ZeichenTypMapperTest {

    private final ZeichenTypMapper mapperUnderTest;

    @ParameterizedTest(name = "When zeichenTyp = {0} and km {1}, then return {2}")
    @MethodSource("toMarkTypeArguments")
    void toMarkType(final int zeichenTyp, final boolean km, final MarkType expectedMarkType) {
        final var result = mapperUnderTest.toMarkType(zeichenTyp, km);

        assertThat(result).isEqualTo(expectedMarkType);
    }

    private static Stream<Arguments> toMarkTypeArguments() {
        return Stream.of(
                Arguments.of(1, true, MarkType.COLLECTIVE_RESPONSIBILITY_MARK),
                Arguments.of(1, false, MarkType.RESPONSIBILITY_MARK),
                Arguments.of(2, true, MarkType.INDIVIDUAL_MELTERS_MARK),
                Arguments.of(2, false, MarkType.INDIVIDUAL_MELTERS_MARK),
                Arguments.of(3, true, MarkType.ASSAYERS_MARK),
                Arguments.of(3, false, MarkType.ASSAYERS_MARK),
                Arguments.of(4, true, MarkType.MELTERS_MARK),
                Arguments.of(4, false, MarkType.MELTERS_MARK));

    }

    @Test
    void toMarkType_whenUnknownZeichenTyp_thenThrowException() {
        assertThrows(RuntimeException.class, () -> mapperUnderTest.toMarkType(5, false));
    }

    @ParameterizedTest(name = "When markType = {0}, then return {1}")
    @MethodSource("toZeichenTypArguments")
    void toMarkType(final MarkType markType, final int expectedZeichenTyp) {
        final var result = mapperUnderTest.toZeichenTyp(markType);

        assertThat(result).isEqualTo(expectedZeichenTyp);
    }

    private static Stream<Arguments> toZeichenTypArguments() {
        return Stream.of(
                Arguments.of(MarkType.COLLECTIVE_RESPONSIBILITY_MARK, 1),
                Arguments.of(MarkType.RESPONSIBILITY_MARK, 1),
                Arguments.of(MarkType.INDIVIDUAL_MELTERS_MARK, 2),
                Arguments.of(MarkType.ASSAYERS_MARK, 3),
                Arguments.of(MarkType.MELTERS_MARK, 4));

    }
}
