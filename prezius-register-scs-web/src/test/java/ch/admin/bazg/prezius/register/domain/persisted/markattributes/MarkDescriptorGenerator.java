package ch.admin.bazg.prezius.register.domain.persisted.markattributes;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;

import java.util.function.Function;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MarkDescriptorGenerator {

    public static MarkDescriptor generate() {
        return generate(null);
    }

    public static MarkDescriptor generate(final Function<MarkDescriptor.MarkDescriptorBuilder, MarkDescriptor.MarkDescriptorBuilder> decorator) {

        final var markDescriptor = MarkDescriptor.createNew(
                "Baum", "arbre",
                "albero", "tree",
                "Logos mit Baum");
        if (decorator != null) {
            return decorator.apply(markDescriptor.toBuilder()).build();
        }
        return markDescriptor;
    }
}
