package ch.admin.bazg.prezius.register.application.implementation.query;

import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetEligibleBusinessPartnerIdsQuery;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetEligibleBusinessPartnerIdsPort;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class GetEligibleBusinessPartnerIdsHandler implements GetEligibleBusinessPartnerIdsQuery {

    private final GetEligibleBusinessPartnerIdsPort getEligibleBusinessPartnerIdsPort;

    @Override
    public List<String> get(final List<RegistrationDetailType> registrationDetailTypes) {
        return getEligibleBusinessPartnerIdsPort.getEligibleBusinessPartnerIds(registrationDetailTypes);
    }
}
