package ch.admin.bazg.prezius.register.domain.valueobjects;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MarkImageFileTest {

    @Test
    void equalsSameInstance() {
        final var markImageFile = new MarkImageFile(new byte[]{1, 2, 3}, "image/png");

        assertThat(markImageFile.equals(markImageFile)).isTrue();
    }

    @Test
    void equalsNullReturnsFalse() {
        final var markImageFile = new MarkImageFile(new byte[]{1, 2, 3}, "image/png");

        assertThat(markImageFile.equals(null)).isFalse();
    }

    @Test
    void equalsDifferentTypeReturnsFalse() {
        final var markImageFile = new MarkImageFile(new byte[]{1, 2, 3}, "image/png");

        assertThat(markImageFile.equals("not a MarkImageFile")).isFalse();
    }

    @Test
    void shouldUseArrayContentForEqualityAndHashCode() {
        final var left = new MarkImageFile(new byte[]{1, 2, 3}, "image/png");
        final var right = new MarkImageFile(new byte[]{1, 2, 3}, "image/png");

        assertThat(left).isEqualTo(right);
        assertThat(left.hashCode()).isEqualTo(right.hashCode());
    }

    @Test
    void shouldDetectDifferentArrayContent() {
        final var left = new MarkImageFile(new byte[]{1, 2, 3}, "image/png");
        final var right = new MarkImageFile(new byte[]{1, 2, 4}, "image/png");

        assertThat(left).isNotEqualTo(right);
    }

    @Test
    void equalsDifferentContentTypeReturnsFalse() {
        final var left = new MarkImageFile(new byte[]{1, 2, 3}, "image/png");
        final var right = new MarkImageFile(new byte[]{1, 2, 3}, "image/jpeg");

        assertThat(left).isNotEqualTo(right);
    }

    @Test
    void shouldIncludeArrayContentInToString() {
        final var markImageFile = new MarkImageFile(new byte[]{1, 2, 3}, "image/png");

        assertThat(markImageFile)
                .hasToString("MarkImageFile[content=[1, 2, 3], contentType=image/png]");
    }
}
