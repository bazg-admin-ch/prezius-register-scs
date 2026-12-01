package ch.admin.bazg.prezius.register.common;

import ch.admin.bazg.prezius.register.common.mocks.ITMockConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_DATAHUB;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_JEAPRESTCLIENT;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_MESSAGESENDER;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.TEST;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.TESTCONTAINERS;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_NOTIFICATION;

@SpringBootTest(classes = ITMockConfiguration.class, properties = {"kafka.enabled=false"})
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles({TEST, MOCK_MESSAGESENDER, MOCK_JEAPRESTCLIENT, MOCK_DATAHUB, TESTCONTAINERS, MOCK_NOTIFICATION})
public abstract class TestContainerITBase {
    private static final DockerImageName POSTGRES_IMAGE =
            DockerImageName.parse("repo.example.com:8444/postgres:15.6")
                           .asCompatibleSubstituteFor("postgres");

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(POSTGRES_IMAGE)
            .withDatabaseName("inspecziun_db");
}
