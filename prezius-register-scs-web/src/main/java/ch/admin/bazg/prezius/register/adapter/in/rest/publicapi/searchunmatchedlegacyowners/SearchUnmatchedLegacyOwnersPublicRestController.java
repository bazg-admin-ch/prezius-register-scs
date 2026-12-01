package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.searchunmatchedlegacyowners;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.SearchUnmatchedLegacyOwnersUseCase;
import ch.admin.bazg.prezius.register.publicapi.api.SearchUnmatchedLegacyOwnersPublicApiApi;
import ch.admin.bazg.prezius.register.publicapi.model.GetUnmatchedLegacyOwnersResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class SearchUnmatchedLegacyOwnersPublicRestController implements SearchUnmatchedLegacyOwnersPublicApiApi {

    private final SearchUnmatchedLegacyOwnersUseCase searchUnmatchedLegacyOwnersUseCase;
    private final GetUnmatchedLegacyOwnersResponseMapper getUnmatchedLegacyOwnersResponseMapper;

    @Override
    @PreAuthorize("hasRoleForAllPartners('', 'registration', 'read')")
    public ResponseEntity<GetUnmatchedLegacyOwnersResponseDto> searchUnmatchedLegacyOwners(final String name,
                                                                                           final String addressStreet,
                                                                                           final String city, final String country,
                                                                                           final String number,
                                                                                           final Integer pageIndex,
                                                                                           final Integer pageSize) {
        final var input = SearchUnmatchedLegacyOwnersUseCase.Input.builder()
                                                                  .name(name)
                                                                  .addressStreet(addressStreet)
                                                                  .city(city)
                                                                  .country(country)
                                                                  .number(number)
                                                                  .pageIndex(pageIndex)
                                                                  .pageSize(pageSize)
                                                                  .build();

        final var legacyOwners = searchUnmatchedLegacyOwnersUseCase.search(input);

        return ResponseEntity.ok(getUnmatchedLegacyOwnersResponseMapper.toResponseDto((int) legacyOwners.getTotalElements(), pageIndex, pageSize, legacyOwners.toList()));
    }

}
