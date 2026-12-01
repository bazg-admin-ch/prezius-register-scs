package ch.admin.bazg.prezius.register.domain.persisted.registration;

import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.LegacyDataSynchronizationExecutionJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.LegacyOwnerJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.LicenceRegistrationJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.MarkDescriptorJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.MarkDescriptorToMarkRegistrationJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.MarkFrameJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.MarkFrameToMarkRegistrationJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.MarkRegistrationJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.OnboardedBusinessPartnerJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.RegistrationChangeLogJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.RegistrationCommentJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.RegistrationJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.BewilligungJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.InhaberJnJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.InhaberJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.MerkmalJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.RahmenJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.ShabJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.ZeichenJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.ZuMerkmalJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.ZuRahmenJpaRepository;
import ch.admin.bazg.prezius.register.domain.legacy.Bewilligung;
import ch.admin.bazg.prezius.register.domain.legacy.Inhaber;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJn;
import ch.admin.bazg.prezius.register.domain.legacy.Merkmal;
import ch.admin.bazg.prezius.register.domain.legacy.Rahmen;
import ch.admin.bazg.prezius.register.domain.legacy.Shab;
import ch.admin.bazg.prezius.register.domain.legacy.Zeichen;
import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmal;
import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmen;
import ch.admin.bazg.prezius.register.domain.persisted.LegacyDataSynchronizationExecution;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@RequiredArgsConstructor
@Component
@Transactional
public class StorageHelper {

    private final RegistrationJpaRepository registrationJpaRepository;
    private final MarkRegistrationJpaRepository markRegistrationJpaRepository;
    private final LicenceRegistrationJpaRepository licenceRegistrationJpaRepository;
    private final RegistrationChangeLogJpaRepository registrationChangeLogJpaRepository;
    private final LegacyOwnerJpaRepository legacyOwnerJpaRepository;
    private final OnboardedBusinessPartnerJpaRepository onboardedBusinessPartnerJpaRepository;
    private final LegacyDataSynchronizationExecutionJpaRepository legacyDataSynchronizationExecutionJpaRepository;
    private final MarkFrameJpaRepository markFrameJpaRepository;
    private final MarkDescriptorJpaRepository markDescriptorJpaRepository;
    private final RegistrationCommentJpaRepository registrationCommentJpaRepository;

    private final MarkDescriptorToMarkRegistrationJpaRepository markDescriptorToMarkRegistrationJpaRepository;
    private final MarkFrameToMarkRegistrationJpaRepository markFrameToMarkRegistrationJpaRepository;

    private final RahmenJpaRepository rahmenJpaRepository;
    private final MerkmalJpaRepository merkmalJpaRepository;
    private final InhaberJpaRepository inhaberJpaRepository;
    private final ZeichenJpaRepository zeichenJpaRepository;
    private final BewilligungJpaRepository bewilligungJpaRepository;
    private final ZuMerkmalJpaRepository zuMerkmalJpaRepository;
    private final ZuRahmenJpaRepository zuRahmenJpaRepository;
    private final ShabJpaRepository shabJpaRepository;
    private final InhaberJnJpaRepository inhaberJnJpaRepository;

    public MarkFrameToMarkRegistration store(final MarkFrameToMarkRegistration markFrameToMarkRegistration) {
        return markFrameToMarkRegistrationJpaRepository.save(markFrameToMarkRegistration);
    }

    public List<MarkFrameToMarkRegistration> storeAll(final MarkFrameToMarkRegistration ... markFrameToMarkRegistrations) {
        return markFrameToMarkRegistrationJpaRepository.saveAll(Arrays.stream(markFrameToMarkRegistrations).toList());
    }

    public MarkDescriptorToMarkRegistration store(final MarkDescriptorToMarkRegistration markDescriptorToMarkRegistration) {
        return markDescriptorToMarkRegistrationJpaRepository.save(markDescriptorToMarkRegistration);
    }

    public List<MarkDescriptorToMarkRegistration> storeAll(final MarkDescriptorToMarkRegistration ... markDescriptorToMarkRegistrations) {
        return markDescriptorToMarkRegistrationJpaRepository.saveAll(Arrays.stream(markDescriptorToMarkRegistrations).toList());
    }

    public Registration store(final Registration registration) {
        return registrationJpaRepository.save(registration);
    }

    public MarkRegistration store(final MarkRegistration registration) {
        return markRegistrationJpaRepository.save(registration);
    }

    public LicenceRegistration store(final LicenceRegistration registration) {
        return licenceRegistrationJpaRepository.save(registration);
    }

    public List<Registration> storeAll(final Registration ... registrations) {
        return registrationJpaRepository.saveAll(Arrays.stream(registrations).toList());
    }

    public RegistrationChangeLog store(final RegistrationChangeLog registrationChangeLog) {
        if (registrationChangeLog.getRegistration() != null) {
            final var storedRegistration = this.store(registrationChangeLog.getRegistration());
            registrationChangeLog.setRegistration(storedRegistration);
        }

        return registrationChangeLogJpaRepository.save(registrationChangeLog);
    }

    public LegacyOwner store(final LegacyOwner legacyOwner) {
        return this.legacyOwnerJpaRepository.save(legacyOwner);
    }

    public List<LegacyOwner> storeAll(final LegacyOwner ... legacyOwners) {
        return legacyOwnerJpaRepository.saveAll(Arrays.stream(legacyOwners).toList());
    }

    public OnboardedBusinessPartner store(final OnboardedBusinessPartner onboardedBusinessPartner) {
        return this.onboardedBusinessPartnerJpaRepository.save(onboardedBusinessPartner);
    }

    public List<OnboardedBusinessPartner> storeAll(final OnboardedBusinessPartner ... onboardedBusinessPartners) {
        return onboardedBusinessPartnerJpaRepository.saveAll(Arrays.stream(onboardedBusinessPartners).toList());
    }

    public MarkFrame store(final MarkFrame markFrame) {
        return this.markFrameJpaRepository.save(markFrame);
    }

    public List<MarkFrame> storeAll(final MarkFrame ... markFrames) {
        return markFrameJpaRepository.saveAll(Arrays.stream(markFrames).toList());
    }

    public MarkDescriptor store(final MarkDescriptor markDescriptor) {
        return this.markDescriptorJpaRepository.save(markDescriptor);
    }

    public List<MarkDescriptor> storeAll(final MarkDescriptor ... markDescriptors) {
        return markDescriptorJpaRepository.saveAll(Arrays.stream(markDescriptors).toList());
    }

    public RegistrationComment store(final RegistrationComment registrationComment) {
        return registrationCommentJpaRepository.save(registrationComment);
    }

    public List<RegistrationComment> storeAll(final RegistrationComment ... registrationComments) {
        return registrationCommentJpaRepository.saveAll(Arrays.stream(registrationComments).toList());
    }

    public LegacyDataSynchronizationExecution store(final LegacyDataSynchronizationExecution legacyDataSynchronizationExecution) {
        return legacyDataSynchronizationExecutionJpaRepository.save(legacyDataSynchronizationExecution);
    }

    public Rahmen store(final Rahmen rahmen) {
        return rahmenJpaRepository.save(rahmen);
    }

    public Merkmal store(final Merkmal merkmal) {
        return merkmalJpaRepository.save(merkmal);
    }

    public Inhaber store(final Inhaber inhaber) {
        return inhaberJpaRepository.save(inhaber);
    }

    public Zeichen store(final Zeichen zeichen) {
        return zeichenJpaRepository.save(zeichen);
    }

    public Bewilligung store(final Bewilligung bewilligung) {
        return bewilligungJpaRepository.save(bewilligung);
    }

    public ZuMerkmal store(final ZuMerkmal zuMerkmal) {
        return zuMerkmalJpaRepository.save(zuMerkmal);
    }

    public ZuRahmen store(final ZuRahmen zuRahmen) {
        return zuRahmenJpaRepository.save(zuRahmen);
    }

    public Shab store(final Shab shab) {
        return shabJpaRepository.save(shab);
    }

    public InhaberJn store(final InhaberJn inhaberJn) {
        return inhaberJnJpaRepository.save(inhaberJn);
    }
}
