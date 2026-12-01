package ch.admin.bazg.prezius.register.adapter.in.rest.ui.markregistration;

import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.TranslatedDescription;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = {TranslatedItemResponseMapperImpl.class})
class TranslatedItemResponseMapperTest {

    @Autowired
    private TranslatedItemResponseMapper mapperUnderTest;

    @Test
    void whenCalledWithMarkFrame_thenReturnMappedDto() {
        final var id = UUID.randomUUID();
        final var deText = "deText";
        final var enText = "enText";
        final var frText = "frText";
        final var itText = "itText";
        final var markFrame = MarkFrameGenerator.generate(
                b -> b
                        .id(id)
                        .translatedDescription(TranslatedDescription.builder()
                                .descriptionDe(deText)
                                .descriptionEn(enText)
                                .descriptionFr(frText)
                                .descriptionIt(itText)
                                .build())
        );

        final var mappedList = mapperUnderTest.toDtoListFromMarkFrames(List.of(markFrame));

        assertThat(mappedList).hasSize(1);
        assertThat(mappedList.getFirst().getId()).isEqualTo(id);
        assertThat(mappedList.getFirst().getDe()).isEqualTo(deText);
        assertThat(mappedList.getFirst().getEn()).isEqualTo(enText);
        assertThat(mappedList.getFirst().getFr()).isEqualTo(frText);
        assertThat(mappedList.getFirst().getIt()).isEqualTo(itText);
    }

    @Test
    void whenCalledWithMarkDescriptor_thenReturnMappedDto() {
        final var id = UUID.randomUUID();
        final var deText = "deText";
        final var enText = "enText";
        final var frText = "frText";
        final var itText = "itText";
        final var markDescriptor = MarkDescriptorGenerator.generate(
                b -> b
                        .id(id)
                        .translatedDescription(TranslatedDescription.builder()
                                .descriptionDe(deText)
                                .descriptionEn(enText)
                                .descriptionFr(frText)
                                .descriptionIt(itText)
                                .build())
        );

        final var mappedList = mapperUnderTest.toDtoListFromMarkDescriptors(List.of(markDescriptor));

        assertThat(mappedList).hasSize(1);
        assertThat(mappedList.getFirst().getId()).isEqualTo(id);
        assertThat(mappedList.getFirst().getDe()).isEqualTo(deText);
        assertThat(mappedList.getFirst().getEn()).isEqualTo(enText);
        assertThat(mappedList.getFirst().getFr()).isEqualTo(frText);
        assertThat(mappedList.getFirst().getIt()).isEqualTo(itText);
    }

}