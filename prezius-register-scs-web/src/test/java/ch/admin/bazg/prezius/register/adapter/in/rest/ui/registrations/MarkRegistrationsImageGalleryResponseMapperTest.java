package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.register.api.ui.model.GetMarkImageGalleryResponseDto;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.SearchMarkRegistrationImagesUseCase;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.List;
import java.util.UUID;

class MarkRegistrationsImageGalleryResponseMapperTest {

    private final MarkRegistrationsImageGalleryResponseMapper mapperUnderTest = new MarkRegistrationsImageGalleryResponseMapperImpl();

    @Test
    void whenPassOutput_thenMapToGetMarkImageGalleryResponseDto() {
        final SearchMarkRegistrationImagesUseCase.Output.MarkImage markImage = new SearchMarkRegistrationImagesUseCase.Output.MarkImage(UUID.randomUUID(),
                                                                                                                                        URI.create("https://www.shab.ch/static/marken/pv345.png"));
        final SearchMarkRegistrationImagesUseCase.Output.MarkImage markImage2 = new SearchMarkRegistrationImagesUseCase.Output.MarkImage(UUID.randomUUID(),
                                                                                                                                        URI.create("https://www.shab.ch/static/marken/pv345.png"));
        final SearchMarkRegistrationImagesUseCase.Output output = new SearchMarkRegistrationImagesUseCase.Output(2, List.of(markImage, markImage2));

        final GetMarkImageGalleryResponseDto resultedImageGalleryDto = mapperUnderTest.toImageGalleryDto(output);
        assert (resultedImageGalleryDto.getTotalHits() == 2);
        assert (resultedImageGalleryDto.getItems().size() == 2);
        assert (resultedImageGalleryDto.getItems().get(0).getId().equals(markImage.id()));
        assert (resultedImageGalleryDto.getItems().get(0).getImageUrl().equals(markImage.imageUrl()));
        assert (resultedImageGalleryDto.getItems().get(1).getId().equals(markImage2.id()));
        assert (resultedImageGalleryDto.getItems().get(1).getImageUrl().equals(markImage2.imageUrl()));
    }
}