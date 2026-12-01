package ch.admin.bazg.prezius.register.application.implementation.searchmarkimages;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationType;
import ch.admin.bazg.prezius.register.application.RegistrationImageProperties;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.SearchMarkRegistrationImagesUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.SearchRegistrationPort;
import ch.admin.bazg.prezius.register.application.services.RegistrationImageUrlService;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;

import java.net.URI;
import java.util.List;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class SearchMarkImagesHandler implements SearchMarkRegistrationImagesUseCase {

    private final SearchRegistrationPort searchRegistrationPort;
    private final RegistrationImageUrlService registrationImageUrlService;

    @Override
    public Output search(final Input input) {
        final Page<Registration> resultPage = searchRegistrationPort.search(inputBuilder -> inputBuilder.registrationType(RegistrationType.MARK)
                                                                                                        .registeredOnStartDate(input.registeredOnStartDate())
                                                                                                        .registeredOnEndDate(input.registeredOnEndDate())
                                                                                                        .registrationStatus(input.registrationStatus())
                                                                                                        .owner(input.owner())
                                                                                                        .charactersCombination(input.charactersCombination())
                                                                                                        .numbersCombination(input.numbersCombination())
                                                                                                        .markDescriptorIds(input.markDescriptorIds())
                                                                                                        .markFrameIds(input.markFrameIds())
                                                                                                        .businessId(input.businessId())
                                                                                                        .sortColumn(input.sortColumn())
                                                                                                        .markAndLicenceTypes(castMarkTypes(input.markTypes()))
                                                                                                        .sortAsc(input.sortAsc())
                                                                                                        .pageSize(input.limit()));

        final List<Output.MarkImage> markImages = resultPage.get()
                                                            .map(markRegistration -> new Output.MarkImage(markRegistration.getId(),
                                                                                                          URI.create(registrationImageUrlService.generateImageUrlUiDeeplink(
                                                                                                                  markRegistration.getShabSequenceNumber(),
                                                                                                                  ((MarkRegistration) markRegistration).getMarkType()))))
                                                            .toList();

        return new Output((int) resultPage.getTotalElements(), markImages);
    }

    private List<RegistrationDetailType> castMarkTypes(final List<MarkType> markTypes) {
        if (markTypes == null) {
            return null;
        }
        return markTypes.stream()
                   .map(RegistrationDetailType.class::cast)
                   .toList();
    }
}
