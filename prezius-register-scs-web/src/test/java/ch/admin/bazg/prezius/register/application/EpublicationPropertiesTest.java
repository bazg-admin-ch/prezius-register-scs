package ch.admin.bazg.prezius.register.application;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import org.springframework.web.util.UriTemplate;

import static org.assertj.core.api.Assertions.assertThat;

class EpublicationPropertiesTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validate_whenTemplateIsAbsoluteHttpsWithPublicationId_thenValid() {
        assertThat(validator.validate(properties("https://preview.epublication.ch/announcements/{publicationId}"))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "https://preview.epublication.ch/announcements/",
            "https://preview.epublication.ch/{other}/{publicationId}",
            "https://preview.epublication.ch/announcements/{id}",
            "http://preview.epublication.ch/announcements/{publicationId}",
            "/announcements/{publicationId}",
            "https:///announcements/{publicationId}"
    })
    void validate_whenTemplateInvalid_thenViolation(final String template) {
        assertThat(validator.validate(properties(template))).isNotEmpty();
    }

    @Test
    void validate_whenTemplateNull_thenViolation() {
        assertThat(validator.validate(new EpublicationProperties(null))).hasSize(1);
    }

    private static EpublicationProperties properties(final String template) {
        return new EpublicationProperties(new UriTemplate(template));
    }
}
