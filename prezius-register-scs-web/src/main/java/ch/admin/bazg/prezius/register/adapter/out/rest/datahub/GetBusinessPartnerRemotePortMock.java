package ch.admin.bazg.prezius.register.adapter.out.rest.datahub;

import ch.admin.bazg.prezius.register.application.ports.out.external.GetBusinessPartnersRemotePort;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.time.LocalDate;
import java.util.Optional;

@Profile("datahub-mock")
@Service
@Slf4j
class GetBusinessPartnerRemotePortMock implements GetBusinessPartnersRemotePort {

    private static final LocalDate UID_VALID_UNTIL = LocalDate.of(2066, 6, 30);

    private static final List<OnboardedBusinessPartner> sampleBps = List.of(
            OnboardedBusinessPartner.builder()
                                    .id("1000131412")
                                    .name("Altersheim Mels")
                                    .companyName("Altersheim Mels")
                                    .legalForm("AA")
                                    .addressStreet("Teststrasse")
                                    .addressNumber("69")
                                    .addressZipCode("3027")
                                    .addressCity("Zollywood")
                                    .addressCountry("Switzerland")
                                    .phoneNumber("+41 7891234567")
                                    .email("metallo.prezioso@bazg.admin.ch")
                                    .uid("CHE-123.456.789")
                                    .uidValidUntil(UID_VALID_UNTIL)
                                    .build(),
            OnboardedBusinessPartner.builder()
                                    .id("1000131417")
                                    .name("BAUMET AG")
                                    .companyName("BAUMET AG")
                                    .legalForm("AB")
                                    .addressStreet("Preziosostrasse")
                                    .addressNumber("75")
                                    .addressZipCode("3072")
                                    .addressCity("Testcity")
                                    .addressCountry("Switzerland")
                                    .phoneNumber("+41 7891234567")
                                    .email("metallo.prezioso@bazg.admin.ch")
                                    .uid("CHE-123.456.790")
                                    .uidValidUntil(UID_VALID_UNTIL)
                                    .build(),
            OnboardedBusinessPartner.builder()
                                    .id("1000131418")
                                    .name("MET Asset Management Holding AG")
                                    .companyName("MET Asset Management Holding AG")
                                    .legalForm("AB")
                                    .addressStreet("Preziosostrasse")
                                    .addressNumber("78")
                                    .addressZipCode("8051")
                                    .addressCity("Zurigo")
                                    .addressCountry("Switzerland")
                                    .phoneNumber("+41 7891234567")
                                    .email("metallo.prezioso@bazg.admin.ch")
                                    .correspondenceLanguage("de")
                                    .uid("CHE-123.456.791")
                                    .uidValidUntil(UID_VALID_UNTIL)
                                    .build(),
            OnboardedBusinessPartner.builder()
                                    .id("1000131419")
                                    .name("Bricona met GmbH")
                                    .companyName("Bricona met GmbH")
                                    .legalForm("BH")
                                    .addressStreet("Preziosostrasse")
                                    .addressNumber("75")
                                    .addressZipCode("3072")
                                    .addressCity("Testcity")
                                    .addressCountry("Switzerland")
                                    .phoneNumber("+41 7891234567")
                                    .email("metallo.prezioso@bazg.admin.ch")
                                    .correspondenceLanguage("de")
                                    .uid("CHE-123.456.792")
                                    .uidValidUntil(UID_VALID_UNTIL)
                                    .build(),
            OnboardedBusinessPartner.builder()
                                    .id("1000131423")
                                    .name("Verein Schlau")
                                    .companyName("Verein Schlau")
                                    .legalForm("AA")
                                    .addressStreet("Preziosostrasse")
                                    .addressNumber("75")
                                    .addressZipCode("3072")
                                    .addressCity("Testcity")
                                    .addressCountry("Switzerland")
                                    .phoneNumber("+41 7891234567")
                                    .email("metallo.prezioso@bazg.admin.ch")
                                    .correspondenceLanguage("de")
                                    .uid("CHE-123.456.793")
                                    .uidValidUntil(UID_VALID_UNTIL)
                                    .build(),
            OnboardedBusinessPartner.builder()
                                    .id("1000131422")
                                    .name("Benita Edel")
                                    .personFirstName("Benita")
                                    .personLastName("Edel")
                                    .addressStreet("Preziosostrasse")
                                    .addressNumber("75")
                                    .addressZipCode("3072")
                                    .addressCity("Testcity")
                                    .addressCountry("Switzerland")
                                    .phoneNumber("+41 7891234567")
                                    .email("metallo.prezioso@bazg.admin.ch")
                                    .correspondenceLanguage("de")
                                    .uid("CHE-123.456.794")
                                    .uidValidUntil(UID_VALID_UNTIL)
                                    .build(),
            OnboardedBusinessPartner.builder()
                                    .id("1000096366")
                                    .name("Pinguin Test 1 CS")
                                    .companyName("Pinguin Test 1 CS")
                                    .legalForm("AB")
                                    .addressStreet("Preziosostrasse")
                                    .addressNumber("75")
                                    .addressZipCode("3072")
                                    .addressCity("Testcity")
                                    .addressCountry("Switzerland")
                                    .phoneNumber("+41 7891234567")
                                    .email("metallo.prezioso@bazg.admin.ch")
                                    .correspondenceLanguage("de")
                                    .uid("CHE-123.456.795")
                                    .uidValidUntil(UID_VALID_UNTIL)
                                    .build(),
            OnboardedBusinessPartner.builder()
                                    .id("1000096367")
                                    .name("Pinguin Test 2 CS")
                                    .companyName("Pinguin Test 2 CS")
                                    .legalForm("AB")
                                    .addressStreet("Preziosostrasse")
                                    .addressNumber("75")
                                    .addressZipCode("3072")
                                    .addressCity("Testcity")
                                    .addressCountry("Switzerland")
                                    .phoneNumber("+41 7891234567")
                                    .email("metallo.prezioso@bazg.admin.ch")
                                    .correspondenceLanguage("de")
                                    .uid("CHE-123.456.796")
                                    .uidValidUntil(UID_VALID_UNTIL)
                                    .build(),
            OnboardedBusinessPartner.builder()
                                    .id("1000096368")
                                    .name("Pinguin Test 3 CS")
                                    .companyName("Pinguin Test 3 CS")
                                    .legalForm("BH")
                                    .addressStreet("Preziosostrasse")
                                    .addressNumber("75")
                                    .addressZipCode("3072")
                                    .addressCity("Testcity")
                                    .addressCountry("Switzerland")
                                    .phoneNumber("+41 7891234567")
                                    .email("metallo.prezioso@bazg.admin.ch")
                                    .correspondenceLanguage("fr")
                                    .uid("CHE-123.456.797")
                                    .uidValidUntil(UID_VALID_UNTIL)
                                    .build()
                                                                           );

    @PostConstruct
    void postConstruct() {
        log.info("Using {} implementation for {}", this.getClass().getSimpleName(), DataHubBusinessPartnerRestApiAdapter.class.getSimpleName());
    }

    @Override
    public List<OnboardedBusinessPartner> getAll() {
        return sampleBps;
    }

    @Override
    public Optional<OnboardedBusinessPartner> getById(final String id) {
        return sampleBps.stream()
                        .filter(bp -> bp.getId().equals(id))
                        .findFirst();
    }
}
