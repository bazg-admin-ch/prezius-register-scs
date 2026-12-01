package ch.admin.bazg.prezius.register.application.ports.out.persistence;

/*
 * Port to manage the sequenceNumber for the new registrations (not from legacy).
 */
public interface GetRegistrationSequenceNumberPort {

    long incrementAndGetSequenceNumber();

}
