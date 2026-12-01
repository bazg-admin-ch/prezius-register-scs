package ch.admin.bazg.prezius.register.domain.persisted.businesspartner;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;

import java.util.function.Function;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class OnboardedBusinessPartnerGenerator {

    public static OnboardedBusinessPartner generate() {
        return generate(null);
    }

    public static OnboardedBusinessPartner generate(final Function<OnboardedBusinessPartner.OnboardedBusinessPartnerBuilder, OnboardedBusinessPartner.OnboardedBusinessPartnerBuilder> decorator) {
        final var onboardedBusinessPartner = OnboardedBusinessPartner.createNew(
                "1234567890",
                "Rolex", "Rue Rue du soleil la Rochette", "1b",
                "1234", "Genève",
                "CH", "0123456789",
                "office@rolex.ch", "fr",
                null, null,
                "Rolex", null, null, "AA");
        if (decorator != null) {
            return decorator.apply(onboardedBusinessPartner.toBuilder()).build();
        }
        return onboardedBusinessPartner;
    }
}
