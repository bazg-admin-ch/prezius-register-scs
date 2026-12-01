package ch.admin.bazg.prezius.register.domain.persisted.businesspartner;

public interface BusinessPartner {

    String getTechnicalId();

    String getMatchedBusinessPartnerId();

    String getName();

    String getAddressStreetAndNumber();

    String getAddressZipCode();

    String getAddressCity();

    String getAddressCountry();

    String getBusinessType();
}
