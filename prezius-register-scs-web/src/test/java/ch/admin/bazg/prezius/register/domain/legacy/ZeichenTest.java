package ch.admin.bazg.prezius.register.domain.legacy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;

class ZeichenTest {

    private final ZeichenGenerator zeichenGenerator = new ZeichenGenerator();
    
    @ParameterizedTest(name = "When km = {0}, then return {1}")
    @CsvSource({
        "0, false",
        "1, true"
    })
    void isKm_shouldReturnExpectedValue(final int kmValue, final boolean expected) {
        // Given
        final Zeichen zeichen = zeichenGenerator.generate(z -> z.kM(kmValue));
        
        // When/Then
        assertThat(zeichen.isKm()).isEqualTo(expected);
    }

}