package ch.admin.bazg.prezius.register.domain.valueobjects;

import jakarta.validation.constraints.NotNull;

import java.util.Arrays;
import java.util.Objects;

public record MarkImageFile(
        @NotNull byte[] content,
        @NotNull String contentType
) {

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MarkImageFile other)) {
            return false;
        }
        return Arrays.equals(content, other.content)
                && Objects.equals(contentType, other.contentType);
    }

    @Override
    public int hashCode() {
        int result = Arrays.hashCode(content);
        result = 31 * result + Objects.hashCode(contentType);
        return result;
    }

    @Override
    public String toString() {
        return "MarkImageFile[content=" + Arrays.toString(content) + ", contentType=" + contentType + "]";
    }
}
