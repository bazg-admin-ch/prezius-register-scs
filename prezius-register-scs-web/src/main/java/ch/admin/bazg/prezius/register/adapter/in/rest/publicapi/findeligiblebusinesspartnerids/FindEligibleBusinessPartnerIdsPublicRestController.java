package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.findeligiblebusinesspartnerids;

import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetEligibleBusinessPartnerIdsQuery;
import ch.admin.bazg.prezius.register.publicapi.api.ActiveRegistrationsPublicApiApi;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
class FindEligibleBusinessPartnerIdsPublicRestController implements ActiveRegistrationsPublicApiApi {

    private final GetEligibleBusinessPartnerIdsQuery getEligibleBusinessPartnerIdsQuery;

    @Override
    @PreAuthorize("hasRoleForAllPartners('', 'registration', 'read')")
    public ResponseEntity<List<String>> findEligibleBusinessPartnerIds(
            final List<ch.admin.bazg.prezius.register.publicapi.model.RegistrationDetailType> registrationDetailTypes) {
        final List<RegistrationDetailType> detailTypes = registrationDetailTypes.stream()
                                                                                .map(type -> RegistrationDetailType.fromName(type.getValue()))
                                                                                .toList();
        return ResponseEntity.ok(getEligibleBusinessPartnerIdsQuery.get(detailTypes));
    }
}
