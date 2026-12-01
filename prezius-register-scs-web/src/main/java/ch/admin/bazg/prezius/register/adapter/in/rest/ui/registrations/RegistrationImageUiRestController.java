package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.adapter.in.rest.ui.qdfilterv2.QdFilterV2;
import ch.admin.bazg.prezius.register.adapter.in.rest.ui.qdfilterv2.StringToQdFilterV2Converter;
import ch.admin.bazg.prezius.register.api.ui.api.RegistrationImageApi;
import ch.admin.bazg.prezius.register.api.ui.model.GetMarkImageGalleryResponseDto;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.SearchMarkRegistrationImagesUseCase;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.util.Pair;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@RestController
@RequiredArgsConstructor
class RegistrationImageUiRestController implements RegistrationImageApi {

    private final SearchMarkRegistrationImagesUseCase searchMarkRegistrationImagesUseCase;
    private final MarkRegistrationsImageGalleryResponseMapper markRegistrationsImageGalleryResponseMapper;
    private final StringToQdFilterV2Converter stringToQdFilterV2Converter;

    @Override
    public ResponseEntity<GetMarkImageGalleryResponseDto> searchMarkRegistrationImages(final String filter, final Integer limit, final String sort) {
        final QdFilterV2 qdFilter = stringToQdFilterV2Converter.convert(filter);
        final SearchMarkRegistrationImagesUseCase.Output output = searchMarkRegistrationImagesUseCase.search(buildInput(qdFilter, sort, limit));
        return ResponseEntity.ok(markRegistrationsImageGalleryResponseMapper.toImageGalleryDto(output));
    }

    private SearchMarkRegistrationImagesUseCase.Input buildInput(final QdFilterV2 qdFilter, final String sort, final int limit) {
        final var inputBuilder = SearchMarkRegistrationImagesUseCase.Input.builder();

        if (qdFilter != null && qdFilter.getCategories() != null) {
            this.addParamsToInputBuilder(inputBuilder, qdFilter);
        }

        final var sortParameters = this.buildSortParameters(sort);
        if (sortParameters != null) {
            inputBuilder
                    .sortColumn(sortParameters.getFirst())
                    .sortAsc(sortParameters.getSecond());
        }

        return inputBuilder
                .limit(limit)
                .build();
    }

    private void addParamsToInputBuilder(final SearchMarkRegistrationImagesUseCase.Input.InputBuilder inputBuilder, final QdFilterV2 qdFilter) {
        final ZoneId zoneId = ZoneId.of("Europe/Zurich");
        qdFilter.getCategories().forEach(filterCategory -> {
            final String category = filterCategory.getCategory();
            final List<String> items = filterCategory.getItems();

            if (items == null || items.isEmpty()) {
                return; // Skip categories with no items
            }

            switch (category) {
                case "status" -> {
                    final var status = RegistrationStatus.valueOf(items.getFirst());
                    inputBuilder.registrationStatus(status);
                }
                case "registeredOn" -> {
                    if (items.size() >= 2) {
                        final String startDateString = items.get(0);
                        final String endDateString = items.get(1);

                        if (StringUtils.isNotEmpty(startDateString)) {
                            final Instant instant = Instant.parse(startDateString);
                            final ZonedDateTime zonedStartDateTime = instant.atZone(zoneId);
                            final var startDate = zonedStartDateTime.toLocalDate();
                            inputBuilder.registeredOnStartDate(startDate);
                        }

                        if (StringUtils.isNotEmpty(endDateString)) {
                            final Instant instant = Instant.parse(endDateString);
                            final ZonedDateTime zonedEndDateTime = instant.atZone(zoneId);
                            final var endDate = zonedEndDateTime.toLocalDate();
                            inputBuilder.registeredOnEndDate(endDate);
                        }
                    }
                }
                case "ownerId" -> inputBuilder.owner(items.getFirst());
                case "charactersCombination" -> inputBuilder.charactersCombination(items.getFirst());
                case "numbersCombination" -> inputBuilder.numbersCombination(items.getFirst());
                case "descriptorId" -> {
                    final List<UUID> descriptorIds = items.stream().map(UUID::fromString).toList();
                    inputBuilder.markDescriptorIds(descriptorIds);
                }
                case "frameId" -> {
                    final List<UUID> frameIds = items.stream().map(UUID::fromString).toList();
                    inputBuilder.markFrameIds(frameIds);
                }
                case "registrationNumber" -> inputBuilder.businessId(items.getFirst());
                case "markTypes" -> {
                    final List<MarkType> markTypes = Stream.of(MarkType.values())
                                                      .filter(markType -> items.contains(markType.getName()))
                                                      .toList();
                    inputBuilder.markTypes(markTypes);
                }
                default -> throw new IllegalArgumentException("Unexpected filter category: " + category);
            }
        });
    }

    private Pair<String, Boolean> buildSortParameters(final String sortInput) {
        if (sortInput == null || !sortInput.startsWith("sort=")) {
            return null;
        }

        final int index = sortInput.indexOf(",");

        if (index == -1) {
            return null;
        }

        return Pair.of(sortInput.substring(5, index), sortInput.substring(index + 1).equalsIgnoreCase("asc"));
    }
}
