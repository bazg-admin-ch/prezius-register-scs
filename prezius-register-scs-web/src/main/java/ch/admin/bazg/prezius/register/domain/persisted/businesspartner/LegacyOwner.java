package ch.admin.bazg.prezius.register.domain.persisted.businesspartner;

import ch.admin.bazg.prezius.register.domain.persisted.HasTimestamps;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Legacy owner entity which is synchronized from the legacy EMK Oracle Database. As soon as all LegacyOwners are mapped to a BusinessPartner, we can remove this class
 */
@Entity
@AllArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@Getter
@Builder(toBuilder = true)
public class LegacyOwner implements BusinessPartner, HasTimestamps {

    @Id
    protected final UUID id = UUID.randomUUID();

    private long legacySequenceNumber;
    @ManyToOne(fetch = FetchType.LAZY)
    private OnboardedBusinessPartner matchedBusinessPartner;
    private String name;

    private String addressStreet1;
    private String addressStreet2;
    private String addressStreet3;
    private String addressZipCode;
    private String addressCity;
    private String addressCountry;
    private String phoneNumber1;
    private String phoneNumber2;
    private String phoneNumberInternational;
    private String email;
    private String correspondenceLanguage;
    private String contactPerson;
    private String businessType;
    private String remark;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    @OneToMany(mappedBy = "legacyOwner", fetch = FetchType.EAGER)
    protected List<Registration> registrations;

    public static LegacyOwner createFromLegacyData(
            final long legacySequenceNumber,
            final String name, final String addressStreet1,
            final String addressStreet2, final String addressStreet3,
            final String addressZipCode, final String addressCity,
            final String addressCountry, final String phoneNumber1,
            final String phoneNumber2, final String phoneInternational,
            final String email, final String correspondenceLanguage,
            final String contactPerson, final String businessType,
            final String remark,
            final LocalDate createdAt, final LocalDate modifiedAt) {
        return new LegacyOwner(
                legacySequenceNumber, null,
                name, addressStreet1,
                addressStreet2, addressStreet3,
                addressZipCode, addressCity,
                addressCountry, phoneNumber1,
                phoneNumber2, phoneInternational,
                email, correspondenceLanguage,
                contactPerson, businessType,
                remark,
                createdAt.atStartOfDay(), modifiedAt.atStartOfDay(),
                new ArrayList<>()
        );
    }

    public void synchronizeWithLegacyData(final String name, final String addressStreet1,
                                          final String addressStreet2, final String addressStreet3,
                                          final String addressZipCode, final String addressCity,
                                          final String addressCountry, final String phoneNumber1,
                                          final String phoneNumber2, final String phoneInternational,
                                          final String email, final String correspondenceLanguage,
                                          final String contactPerson, final String businessType,
                                          final String remark, final LocalDate modifiedAt) {
        this.name = name;
        this.addressStreet1 = addressStreet1;
        this.addressStreet2 = addressStreet2;
        this.addressStreet3 = addressStreet3;
        this.addressZipCode = addressZipCode;
        this.addressCity = addressCity;
        this.addressCountry = addressCountry;
        this.phoneNumber1 = phoneNumber1;
        this.phoneNumber2 = phoneNumber2;
        phoneNumberInternational = phoneInternational;
        this.email = email;
        this.correspondenceLanguage = correspondenceLanguage;
        this.contactPerson = contactPerson;
        this.businessType = businessType;
        this.remark = remark;
        this.modifiedAt = modifiedAt.atStartOfDay();
    }

    public boolean isMatched() {
        return matchedBusinessPartner != null;
    }

    @Override
    public String getTechnicalId() {
        return Optional.of(id)
                .map(UUID::toString)
                .orElse(null);
    }

    @Override
    public String getMatchedBusinessPartnerId() {
        return Optional.ofNullable(matchedBusinessPartner)
                .map(OnboardedBusinessPartner::getMatchedBusinessPartnerId)
                .orElse(null);
    }

    @Override
    public String getAddressStreetAndNumber() {
        return Stream.of(addressStreet1, addressStreet2, addressStreet3)
                .filter(StringUtils::hasText)
                .collect(Collectors.joining(" "));
    }

    public void updateMatchedBusinessPartner(final OnboardedBusinessPartner matchedBusinessPartner) {
        this.matchedBusinessPartner = matchedBusinessPartner;
    }
}