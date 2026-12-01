package ch.admin.bazg.prezius.register.application.implementation.importmarkimages;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.ImportMarkImagesUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.CheckStoredMarkImagePort;
import ch.admin.bazg.prezius.register.application.ports.out.FetchMarkImageFromShabPort;
import ch.admin.bazg.prezius.register.application.ports.out.StoreMarkImagePort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkRegistrationPort;
import ch.admin.bazg.prezius.register.application.services.RegistrationImageUrlService;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
class ImportMarkImagesHandler implements ImportMarkImagesUseCase {

    private final GetMarkRegistrationPort getMarkRegistrationPort;
    private final CheckStoredMarkImagePort checkStoredMarkImagePort;
    private final FetchMarkImageFromShabPort fetchMarkImageFromShabPort;
    private final StoreMarkImagePort storeMarkImagePort;
    private final RegistrationImageUrlService registrationImageUrlService;

    @Override
    public void importMarkImages() {
        log.info("Start importing mark images");
        final List<MarkRegistration> registrations = getMarkRegistrationPort.getAll();
        log.info("Found {} mark registrations to process", registrations.size());

        int importedCount = 0;
        int skippedCount = 0;
        int failedCount = 0;

        for (final MarkRegistration registration : registrations) {
            final ImportResult result = importSingle(registration);
            switch (result) {
                case IMPORTED -> importedCount++;
                case SKIPPED -> skippedCount++;
                case FAILED -> failedCount++;
            }
        }

        log.info("Finished importing mark images. Imported: {}, Already existed: {}, Failed: {}",
                 importedCount, skippedCount, failedCount);
    }

    private ImportResult importSingle(final MarkRegistration registration) {
        final MarkType markType = registration.getMarkType();
        final long sequenceNumber = registration.getShabSequenceNumber();
        try {
            if (checkStoredMarkImagePort.imageExists(markType, sequenceNumber)) {
                return ImportResult.SKIPPED;
            }
            final String imageUrl = registrationImageUrlService.generateImageUrl(sequenceNumber, markType);
            final MarkImageFile image = fetchMarkImageFromShabPort.fetchImage(imageUrl);
            storeMarkImagePort.store(image, markType, sequenceNumber);
            return ImportResult.IMPORTED;
        } catch (final Exception e) {
            log.error("Failed to import mark image for {}/{}: {}", markType, sequenceNumber, e.getMessage(), e);
            return ImportResult.FAILED;
        }
    }

    enum ImportResult {
        IMPORTED, SKIPPED, FAILED
    }
}
