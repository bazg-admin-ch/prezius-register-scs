package ch.admin.bazg.prezius.register.domain.persisted.markattributes;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Builder;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Embeddable
public class TranslatedDescription {

    private String descriptionDe;
    private String descriptionFr;
    private String descriptionIt;
    private String descriptionEn;

}
