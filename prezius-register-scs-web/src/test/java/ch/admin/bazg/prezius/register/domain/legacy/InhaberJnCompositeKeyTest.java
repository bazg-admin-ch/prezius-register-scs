package ch.admin.bazg.prezius.register.domain.legacy;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class InhaberJnCompositeKeyTest {

    @Test
    void asString_whenCalled_thenReturnRightValue() {
        final String jnNotes = "NOTES";
        final LocalDateTime jnDateTime = LocalDateTime.of(2025, 6, 5, 12, 34);
        final Long seqNr = 123L;

        final var compositeKey = new InhaberJnCompositeKey(jnNotes, jnDateTime, seqNr);

        assertThat(compositeKey.asString()).isEqualTo("NOTES/2025-06-05T12:34/123");
    }
}
