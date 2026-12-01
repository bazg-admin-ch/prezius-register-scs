package ch.admin.bazg.prezius.register.application.services;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.RegistrationImageProperties;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.properties.ApplicationUrlProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RegistrationImageUrlService {

    private final ApplicationUrlProperties applicationUrlProperties;
    private final RegistrationImageProperties registrationImageProperties;

    public String generateImageUrlUiDeeplink(final long shabNumber, final MarkType markType) {
        if (!FeatureFlags.PREZIUS_3_0.isActive()) {
            return registrationImageProperties.shabImageUrl().formatted(imageCode(markType) + shabNumber);
        }

        return applicationUrlProperties.rootUrl() + registrationImageProperties.imageUrl().formatted(markType.getName(), shabNumber);
    }

    public String generateImageUrl(final long shabNumber, final MarkType markType) {
        if (!FeatureFlags.PREZIUS_3_0.isActive()) {
            return registrationImageProperties.shabImageUrl().formatted(imageCode(markType) + shabNumber);
        }

        return registrationImageProperties.imageUrl().formatted(markType.getName(), shabNumber);
    }

    private String imageCode(final MarkType markType) {
        return switch (markType) {
            case RESPONSIBILITY_MARK, COLLECTIVE_RESPONSIBILITY_MARK -> "pv";
            case MELTERS_MARK -> "ps";
            case INDIVIDUAL_MELTERS_MARK -> "pm";
            case ASSAYERS_MARK -> "pp";
        };
    }
}
