package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.markdescriptors;

import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.TranslatedDescription;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = {MarkDescriptorPublicResponseMapperImpl.class})
class MarkDescriptorPublicResponseMapperTest {

    @Autowired
    private MarkDescriptorPublicResponseMapper mapperUnderTest;

    @Test
    void givenMarkDescriptor_whenToDto_thenReturnMappedDto() {
        final var id = UUID.randomUUID();
        final var markDescriptor = MarkDescriptorGenerator.generate(
                b -> b
                        .id(id)
                        .translatedDescription(TranslatedDescription.builder()
                                .descriptionDe("deText")
                                .descriptionEn("enText")
                                .descriptionFr("frText")
                                .descriptionIt("itText")
                                .build())
        );

        final var result = mapperUnderTest.toDto(markDescriptor);

        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getDe()).isEqualTo("deText");
        assertThat(result.getEn()).isEqualTo("enText");
        assertThat(result.getFr()).isEqualTo("frText");
        assertThat(result.getIt()).isEqualTo("itText");
    }

    @Test
    void givenMarkDescriptors_whenToDtoList_thenReturnMappedDtos() {
        final var first = MarkDescriptorGenerator.generate(
                b -> b.translatedDescription(TranslatedDescription.builder().descriptionDe("first").build()));
        final var second = MarkDescriptorGenerator.generate(
                b -> b.translatedDescription(TranslatedDescription.builder().descriptionDe("second").build()));

        final var result = mapperUnderTest.toDtoList(List.of(first, second));

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(first.getId());
        assertThat(result.get(0).getDe()).isEqualTo("first");
        assertThat(result.get(1).getId()).isEqualTo(second.getId());
        assertThat(result.get(1).getDe()).isEqualTo("second");
    }

    @Test
    void givenEmptyList_whenToDtoList_thenReturnEmptyList() {
        final var result = mapperUnderTest.toDtoList(List.of());

        assertThat(result).isEmpty();
    }
}
