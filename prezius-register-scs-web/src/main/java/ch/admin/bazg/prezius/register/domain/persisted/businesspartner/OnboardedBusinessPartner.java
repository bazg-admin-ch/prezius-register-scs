package ch.admin.bazg.prezius.register.domain.persisted.businesspartner;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Entity
@Table(name = "business_partner")
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@Getter
@Builder(toBuilder = true)
public class OnboardedBusinessPartner implements BusinessPartner {

    @Id
    private String id;
    @Transient
    private String name;
    private String addressStreet;
    private String addressNumber;
    private String addressZipCode;
    private String addressCity;
    private String addressCountry;
    private String phoneNumber;
    private String email;
    private String correspondenceLanguage;
    private String uid;
    private LocalDate uidValidUntil;
    private String companyName;
    private String personFirstName;
    private String personLastName;
    private String legalForm;

    public static OnboardedBusinessPartner createNew(
            final String id,
            final String addressStreet, final String addressNumber,
            final String addressZipCode, final String addressCity,
            final String addressCountry, final String phoneNumber,
            final String email, final String correspondenceLanguage,
            final String uid, final LocalDate uidValidUntil,
            final String companyName, final String personFirstName,
            final String personLastName, final String legalForm) {
        return new OnboardedBusinessPartner(
                id,
                null, addressStreet, addressNumber,
                addressZipCode, addressCity,
                addressCountry, phoneNumber,
                email, correspondenceLanguage,
                uid, uidValidUntil,
                companyName, personFirstName,
                personLastName, legalForm
        );
    }

    @Override
    public String getTechnicalId() {
        return id;
    }

    @Override
    public String getMatchedBusinessPartnerId() {
        return getTechnicalId();
    }

    @Override
    public String getName() {
        if (StringUtils.hasText(companyName)) {
            return companyName;
        }
        return StringUtils.hasText(personFirstName) && StringUtils.hasText(personLastName)
                ? personFirstName + " " + personLastName
                : "";
    }

    @Override
    public String getAddressStreetAndNumber() {
        return Stream.of(addressStreet, addressNumber)
                     .filter(StringUtils::hasText)
                     .collect(Collectors.joining(" "));
    }

    @Override
    public String getBusinessType() {
        return "";
    }

    public String getBusinessPartnerId() {
        return id;
    }

}