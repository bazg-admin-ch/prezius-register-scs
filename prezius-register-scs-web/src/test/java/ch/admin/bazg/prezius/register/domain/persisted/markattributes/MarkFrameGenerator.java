package ch.admin.bazg.prezius.register.domain.persisted.markattributes;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;

import java.util.function.Function;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MarkFrameGenerator {

    public static MarkFrame generate() {
        return generate(null);
    }

    public static MarkFrame generate(final Function<MarkFrame.MarkFrameBuilder, MarkFrame.MarkFrameBuilder> decorator) {

        final var markFrame = MarkFrame.createNew(
                "rund", "rond",
                "rotondo", "round",
                "Runde Logos");
        if (decorator != null) {
            return decorator.apply(markFrame.toBuilder()).build();
        }
        return markFrame;
    }
}
