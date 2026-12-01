package ch.admin.bazg.prezius.register.application.ports.out.persistence;

/*
* Port to manage the sequenceNumber for the licence registration of type INDIVIDUAL_MELTERS_LICENCE.
* This port is just used for licence registration that were created from legacy database by a
* mark registration of type INDIVIDUAL_MELTERS_MARK. Because those were not existing in the legacy database.
* For new registrations by a prezius service a new port will be needed with a sequence starting with 100'001
 */
public interface GetLegacyLicenceRegistrationSequenceNumberPort {

    long incrementAndGetSequenceNumber();

}
