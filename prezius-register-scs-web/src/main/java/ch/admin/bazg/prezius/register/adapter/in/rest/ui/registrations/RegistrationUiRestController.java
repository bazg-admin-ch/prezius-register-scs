package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.common.domain.register.AgreementType;
import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.register.adapter.in.rest.ui.qdfilterv2.QdFilterV2;
import ch.admin.bazg.prezius.register.adapter.in.rest.ui.qdfilterv2.StringToQdFilterV2Converter;
import ch.admin.bazg.prezius.register.api.ui.api.RegistrationApi;
import ch.admin.bazg.prezius.register.api.ui.model.GetLicenceRegistrationResponseDto;
import ch.admin.bazg.prezius.register.api.ui.model.GetMarkRegistrationResponseDto;
import ch.admin.bazg.prezius.register.api.ui.model.GetRegistrationsPageResponseDto;
import ch.admin.bazg.prezius.register.api.ui.model.RegistrationsListItemDto;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetLicenceRegistrationQuery;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetMarkRegistrationQuery;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.DeleteRegistrationsUseCase;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.RegenerateRegistrationPdfDocumentUseCase;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.SearchRegistrationsUseCase;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@RestController
@RequiredArgsConstructor
@Slf4j
class RegistrationUiRestController implements RegistrationApi {

    private final SearchRegistrationsUseCase searchRegistrationsUseCase;
    private final StringToQdFilterV2Converter stringToQdFilterV2Converter;
    private final RegistrationResponseMapper registrationResponseMapper;
    private final GetMarkRegistrationQuery getMarkRegistrationQuery;
    private final GetMarkRegistrationResponseMapper getMarkRegistrationResponseMapper;
    private final GetLicenceRegistrationQuery getLicenceRegistrationQuery;
    private final GetLicenceRegistrationResponseMapper getLicenceRegistrationResponseMapper;
    private final DeleteRegistrationsUseCase deleteRegistrationsUseCase;
    private final RegenerateRegistrationPdfDocumentUseCase regenerateRegistrationPdfDocumentUseCase;

    @Override
    public ResponseEntity<GetRegistrationsPageResponseDto> searchRegistrations(
            final String filter,
            final String sort,
            final Integer pageIndex,
            final Integer pageSize) {
        final QdFilterV2 qdFilter = stringToQdFilterV2Converter.convert(filter);
        final Page<SearchRegistrationsUseCase.Output> results = searchRegistrationsUseCase.search(buildInput(qdFilter, sort, pageIndex, pageSize));
        return ResponseEntity.ok(mapToDtoPage(results));
    }

    @Override
    @PreAuthorize("hasRoleForAllPartners('marklicence-registration', 'update')")
    public ResponseEntity<Void> deleteRegistration(final UUID registrationId) {
        if (!FeatureFlags.PREZIUS_3_0.isActive()) {
            log.info("Feature flag PREZIUS_3_0 is disabled, skipping deletion of registration {}", registrationId);
            return ResponseEntity.notFound().build();
        }

        deleteRegistrationsUseCase.delete(registrationId, RegistrationChangeTrigger.EMPLOYEE_ACTION);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @Override
    public ResponseEntity<Void> regenerateRegistrationPdfDocument(final UUID registrationId) {
        regenerateRegistrationPdfDocumentUseCase.process(registrationId);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<GetMarkRegistrationResponseDto> getMarkRegistration(final UUID registrationId) {
        final GetMarkRegistrationQuery.Output output = getMarkRegistrationQuery.get(registrationId);
        return ResponseEntity.ok(getMarkRegistrationResponseMapper.toDto(output));
    }

    @Override
    public ResponseEntity<GetLicenceRegistrationResponseDto> getLicenceRegistration(final UUID registrationId) {
        final GetLicenceRegistrationQuery.Output output = getLicenceRegistrationQuery.get(registrationId);
        return ResponseEntity.ok(getLicenceRegistrationResponseMapper.toDto(output));
    }

    private SearchRegistrationsUseCase.Input buildInput(final QdFilterV2 qdFilter, final String sort, final int pageIndex, final int pageSize) {
        final var inputBuilder = SearchRegistrationsUseCase.Input.builder();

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
                .pageIndex(pageIndex)
                .pageSize(pageSize)
                .build();
    }

    private void addParamsToInputBuilder(final SearchRegistrationsUseCase.Input.InputBuilder inputBuilder, final QdFilterV2 qdFilter) {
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
                case "markAndLicenceTypes" -> {
                    final List<RegistrationDetailType> list = Stream.of(MarkType.values(), LicenceType.values(), AgreementType.values())
                                                                    .flatMap(Arrays::stream)
                                                                    .map(RegistrationDetailType.class::cast)
                                                                    .filter(registrationDetailType -> items.contains(registrationDetailType.getName())).toList();
                    inputBuilder.markAndLicenceTypes(list);
                }
                case "businessPartnerId" -> inputBuilder.businessPartnerId(items.getFirst());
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

    private GetRegistrationsPageResponseDto mapToDtoPage(final Page<SearchRegistrationsUseCase.Output> registrationsPage) {
        final List<RegistrationsListItemDto> mappedGetRegistrationResponseDtoList = this.registrationResponseMapper.toDtoList(registrationsPage);

        return GetRegistrationsPageResponseDto.builder()
                                              .content(mappedGetRegistrationResponseDtoList)
                                              .pageNumber(registrationsPage.getNumber())
                                              .pageSize(registrationsPage.getSize())
                                              .totalElements((int) registrationsPage.getTotalElements())
                                              .totalPages(registrationsPage.getTotalPages())
                                              .build();
    }
}
