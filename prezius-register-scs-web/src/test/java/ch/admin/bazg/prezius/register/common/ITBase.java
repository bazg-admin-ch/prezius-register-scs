package ch.admin.bazg.prezius.register.common;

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
import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.entities.ShabGenerator;
import ch.admin.bazg.prezius.register.common.mocks.ITMockConfiguration;
import ch.admin.bazg.prezius.register.domain.legacy.BewilligungGenerator;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberGenerator;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJnGenerator;
import ch.admin.bazg.prezius.register.domain.legacy.MerkmalGenerator;
import ch.admin.bazg.prezius.register.domain.legacy.RahmenGenerator;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenGenerator;
import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmalGenerator;
import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmenGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.StorageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_DATAHUB;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_JEAPRESTCLIENT;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_MESSAGESENDER;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.TEST;


@SpringBootTest(classes = ITMockConfiguration.class, properties = {"kafka.enabled=false"})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE) // required to have 2 data sources (normal and legacy Oracle)
@ActiveProfiles({TEST, MOCK_MESSAGESENDER, MOCK_JEAPRESTCLIENT, MOCK_DATAHUB})
@Sql(scripts = {"/cleanup.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = {"/legacyoracle/cleanup.sql"}, config = @SqlConfig(dataSource = "legacyOracleDataSource"),
     executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@EnableTransactionManagement(proxyTargetClass = true)
public abstract class ITBase {

    @Autowired
    protected StorageHelper storageHelper;

    @Autowired
    protected LegacyOwnerJpaRepository legacyOwnerJpaRepository;
    @Autowired
    protected MarkFrameJpaRepository markFrameJpaRepository;
    @Autowired
    protected MarkDescriptorJpaRepository markDescriptorJpaRepository;
    @Autowired
    protected MarkRegistrationJpaRepository markRegistrationJpaRepository;
    @Autowired
    protected LicenceRegistrationJpaRepository licenceRegistrationJpaRepository;
    @Autowired
    protected MarkFrameToMarkRegistrationJpaRepository markFrameToMarkRegistrationJpaRepository;
    @Autowired
    protected MarkDescriptorToMarkRegistrationJpaRepository markDescriptorToMarkRegistrationJpaRepository;
    @Autowired
    protected RegistrationChangeLogJpaRepository registrationChangeLogJpaRepository;
    @Autowired
    protected LegacyDataSynchronizationExecutionJpaRepository legacyDataSynchronizationExecutionJpaRepository;
    @Autowired
    protected OnboardedBusinessPartnerJpaRepository onboardedBusinessPartnerJpaRepository;
    @Autowired
    protected RegistrationJpaRepository registrationJpaRepository;
    @Autowired
    protected RegistrationCommentJpaRepository registrationCommentJpaRepository;


    // LegacyEntity generators
    protected final RahmenGenerator rahmenGenerator = new RahmenGenerator();
    protected final MerkmalGenerator merkmalGenerator = new MerkmalGenerator();
    protected final InhaberGenerator inhaberGenerator = new InhaberGenerator();
    protected final ZeichenGenerator zeichenGenerator = new ZeichenGenerator();
    protected final BewilligungGenerator bewilligungGenerator = new BewilligungGenerator();
    protected final ZuMerkmalGenerator zuMerkmalGenerator = new ZuMerkmalGenerator();
    protected final ZuRahmenGenerator zuRahmenGenerator = new ZuRahmenGenerator();
    protected final ShabGenerator shabGenerator = new ShabGenerator();
    protected final InhaberJnGenerator inhaberJnGenerator = new InhaberJnGenerator();

}
