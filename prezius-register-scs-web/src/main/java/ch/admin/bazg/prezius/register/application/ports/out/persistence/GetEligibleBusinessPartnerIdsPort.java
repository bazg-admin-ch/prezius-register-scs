package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;

import java.util.List;

public interface GetEligibleBusinessPartnerIdsPort {

    List<String> getEligibleBusinessPartnerIds(List<RegistrationDetailType> registrationDetailTypes);
}
