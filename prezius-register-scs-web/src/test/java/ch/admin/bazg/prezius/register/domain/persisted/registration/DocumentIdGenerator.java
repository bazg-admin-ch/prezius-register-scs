package ch.admin.bazg.prezius.register.domain.persisted.registration;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;

import java.util.function.Function;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class DocumentIdGenerator {

    public static DocumentId generate() {
        return generate(null);
    }

    public static DocumentId generate(final Function<DocumentId.DocumentIdBuilder, DocumentId.DocumentIdBuilder> decorator) {

        var documentId = DocumentId.createNew();

        if (decorator != null) {
            documentId = decorator.apply(documentId.toBuilder()).build();
        }

        return documentId;
    }
}
