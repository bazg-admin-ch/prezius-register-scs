package ch.admin.bazg.prezius.register.application.services;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.togglz.core.context.FeatureContext;

import static ch.admin.bazg.prezius.common.domain.register.MarkType.ASSAYERS_MARK;
import static ch.admin.bazg.prezius.common.domain.register.MarkType.COLLECTIVE_RESPONSIBILITY_MARK;
import static ch.admin.bazg.prezius.common.domain.register.MarkType.INDIVIDUAL_MELTERS_MARK;
import static ch.admin.bazg.prezius.common.domain.register.MarkType.MELTERS_MARK;
import static ch.admin.bazg.prezius.common.domain.register.MarkType.RESPONSIBILITY_MARK;
import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = {@Autowired})
class RegistrationImageUrlServiceIT extends ITBase {

    private final RegistrationImageUrlService registrationImageUrlService;

    @Test
    void whenCalledWithResponsibilityMark_thenReturnUrlWithMarkType() {
        assertThat(registrationImageUrlService.generateImageUrl(345, RESPONSIBILITY_MARK)).isEqualTo("/public-api/mark-images/RESPONSIBILITY_MARK/345");
    }

    @Test
    void whenCalledWithCollectiveResponsibility_thenReturnUrlWithMarkType() {
        assertThat(registrationImageUrlService.generateImageUrl(345, COLLECTIVE_RESPONSIBILITY_MARK)).isEqualTo("/public-api/mark-images/COLLECTIVE_RESPONSIBILITY_MARK/345");
    }

    @Test
    void whenCalledWithMeltersMark_thenReturnUrlWithMarkType() {
        assertThat(registrationImageUrlService.generateImageUrl(345, MELTERS_MARK)).isEqualTo("/public-api/mark-images/MELTERS_MARK/345");
    }

    @Test
    void whenCalledWithIndividualMeltersMark_thenReturnUrlWithMarkType() {
        assertThat(registrationImageUrlService.generateImageUrl(345, INDIVIDUAL_MELTERS_MARK)).isEqualTo("/public-api/mark-images/INDIVIDUAL_MELTERS_MARK/345");
    }

    @Test
    void whenCalledWithAssayersMark_thenReturnUrlWithMarkType() {
        assertThat(registrationImageUrlService.generateImageUrl(345, ASSAYERS_MARK)).isEqualTo("/public-api/mark-images/ASSAYERS_MARK/345");
    }

    @Test
    void whenFFDisabledAndCalledWithResponsibilityMark_thenReturnUrlWithPv() {
        FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);
        try {
            assertThat(registrationImageUrlService.generateImageUrl(345, RESPONSIBILITY_MARK)).isEqualTo("https://www.shab.ch/static/marken/pv345.png");
        } finally {
            FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
        }
    }

    @Test
    void whenPrezius3_0DisabledAndCalledWithCollectiveResponsibility_thenReturnUrlWithPv() {
        FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);
        try {
            assertThat(registrationImageUrlService.generateImageUrl(345, COLLECTIVE_RESPONSIBILITY_MARK)).isEqualTo("https://www.shab.ch/static/marken/pv345.png");
        } finally {
            FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
        }
    }

    @Test
    void whenPrezius3_0DisabledAndCalledWithMeltersMark_thenReturnUrlWithPv() {
        FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);
        try {
            assertThat(registrationImageUrlService.generateImageUrl(345, MELTERS_MARK)).isEqualTo("https://www.shab.ch/static/marken/ps345.png");
        } finally {
            FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
        }
    }

    @Test
    void whenPrezius3_0DisabledAndCalledWithIndividualMeltersMark_thenReturnUrlWithPv() {
        FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);
        try {
            assertThat(registrationImageUrlService.generateImageUrl(345, INDIVIDUAL_MELTERS_MARK)).isEqualTo("https://www.shab.ch/static/marken/pm345.png");
        } finally {
            FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
        }
    }

     @Test
     void whenPrezius3_0DisabledAndCalledWithAssayersMark_thenReturnUrlWithPv() {
         FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);
         try {
             assertThat(registrationImageUrlService.generateImageUrl(345, ASSAYERS_MARK)).isEqualTo("https://www.shab.ch/static/marken/pp345.png");
         } finally {
             FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
         }
     }

     @Test
     void given_generateImageUrlUiDeeplink_whenCalledWithResponsibilityMark_thenReturnUrlWithRootUrlAndMarkType() {
         assertThat(registrationImageUrlService.generateImageUrlUiDeeplink(345, RESPONSIBILITY_MARK)).isEqualTo("http://localhost:4290/public-api/mark-images/RESPONSIBILITY_MARK/345");
     }

     @Test
     void given_generateImageUrlUiDeeplink_whenCalledWithCollectiveResponsibility_thenReturnUrlWithRootUrlAndMarkType() {
         assertThat(registrationImageUrlService.generateImageUrlUiDeeplink(345, COLLECTIVE_RESPONSIBILITY_MARK)).isEqualTo("http://localhost:4290/public-api/mark-images/COLLECTIVE_RESPONSIBILITY_MARK/345");
     }

     @Test
     void given_generateImageUrlUiDeeplink_whenCalledWithMeltersMark_thenReturnUrlWithRootUrlAndMarkType() {
         assertThat(registrationImageUrlService.generateImageUrlUiDeeplink(345, MELTERS_MARK)).isEqualTo("http://localhost:4290/public-api/mark-images/MELTERS_MARK/345");
     }

     @Test
     void given_generateImageUrlUiDeeplink_whenCalledWithIndividualMeltersMark_thenReturnUrlWithRootUrlAndMarkType() {
         assertThat(registrationImageUrlService.generateImageUrlUiDeeplink(345, INDIVIDUAL_MELTERS_MARK)).isEqualTo("http://localhost:4290/public-api/mark-images/INDIVIDUAL_MELTERS_MARK/345");
     }

     @Test
     void given_generateImageUrlUiDeeplink_whenCalledWithAssayersMark_thenReturnUrlWithRootUrlAndMarkType() {
         assertThat(registrationImageUrlService.generateImageUrlUiDeeplink(345, ASSAYERS_MARK)).isEqualTo("http://localhost:4290/public-api/mark-images/ASSAYERS_MARK/345");
     }

     @Test
     void given_generateImageUrlUiDeeplink_whenPrezius3_0DisabledAndCalledWithResponsibilityMark_thenReturnShabUrl() {
         FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);
         try {
             assertThat(registrationImageUrlService.generateImageUrlUiDeeplink(345, RESPONSIBILITY_MARK)).isEqualTo("https://www.shab.ch/static/marken/pv345.png");
         } finally {
             FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
         }
     }

     @Test
     void given_generateImageUrlUiDeeplink_whenPrezius3_0DisabledAndCalledWithCollectiveResponsibility_thenReturnShabUrl() {
         FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);
         try {
             assertThat(registrationImageUrlService.generateImageUrlUiDeeplink(345, COLLECTIVE_RESPONSIBILITY_MARK)).isEqualTo("https://www.shab.ch/static/marken/pv345.png");
         } finally {
             FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
         }
     }

     @Test
     void given_generateImageUrlUiDeeplink_whenPrezius3_0DisabledAndCalledWithMeltersMark_thenReturnShabUrl() {
         FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);
         try {
             assertThat(registrationImageUrlService.generateImageUrlUiDeeplink(345, MELTERS_MARK)).isEqualTo("https://www.shab.ch/static/marken/ps345.png");
         } finally {
             FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
         }
     }

     @Test
     void given_generateImageUrlUiDeeplink_whenPrezius3_0DisabledAndCalledWithIndividualMeltersMark_thenReturnShabUrl() {
         FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);
         try {
             assertThat(registrationImageUrlService.generateImageUrlUiDeeplink(345, INDIVIDUAL_MELTERS_MARK)).isEqualTo("https://www.shab.ch/static/marken/pm345.png");
         } finally {
             FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
         }
     }

     @Test
     void given_generateImageUrlUiDeeplink_whenPrezius3_0DisabledAndCalledWithAssayersMark_thenReturnShabUrl() {
         FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);
         try {
             assertThat(registrationImageUrlService.generateImageUrlUiDeeplink(345, ASSAYERS_MARK)).isEqualTo("https://www.shab.ch/static/marken/pp345.png");
         } finally {
             FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
         }
     }
 }
