package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.markframes;

import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.TranslatedDescription;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = {MarkFramePublicResponseMapperImpl.class})
class MarkFramePublicResponseMapperTest {

    @Autowired
    private MarkFramePublicResponseMapper mapperUnderTest;

    @Test
    void givenMarkFrame_whenToDto_thenReturnMappedDto() {
        final var id = UUID.randomUUID();
        final var markFrame = MarkFrameGenerator.generate(
                b -> b
                        .id(id)
                        .translatedDescription(TranslatedDescription.builder()
                                .descriptionDe("deText")
                                .descriptionEn("enText")
                                .descriptionFr("frText")
                                .descriptionIt("itText")
                                .build())
        );

        final var result = mapperUnderTest.toDto(markFrame);

        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getDe()).isEqualTo("deText");
        assertThat(result.getEn()).isEqualTo("enText");
        assertThat(result.getFr()).isEqualTo("frText");
        assertThat(result.getIt()).isEqualTo("itText");
    }

    @Test
    void givenMarkFrames_whenToDtoList_thenReturnMappedDtos() {
        final var first = MarkFrameGenerator.generate(
                b -> b.translatedDescription(TranslatedDescription.builder().descriptionDe("first").build()));
        final var second = MarkFrameGenerator.generate(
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
