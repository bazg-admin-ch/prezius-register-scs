package ch.admin.bazg.prezius.register.application.ports.in.query;

import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;

import java.util.List;

public interface GetEligibleBusinessPartnerIdsQuery {

    List<String> get(List<RegistrationDetailType> registrationDetailTypes);
}
