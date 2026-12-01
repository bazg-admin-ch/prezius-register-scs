package ch.admin.bazg.prezius.register.common.mocks;

import ch.admin.bazg.prezius.register.PreziusRegisterApplication;
import ch.admin.bit.jeap.messaging.mockkafka.KafkaMockTestConfig;
import ch.admin.bit.jeap.messaging.transactionaloutbox.messaging.OutboxMessagingConfig;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.OutboxConfig;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import ch.admin.bit.jeap.messaging.transactionaloutbox.scheduling.OutboxSchedulingConfig;
import ch.admin.bit.jeap.messaging.transactionaloutbox.transaction.OutboxTransactionConfig;
import ch.admin.bit.jeap.security.restclient.JeapOAuth2RestClientBuilderFactory;
import org.apache.kafka.clients.NetworkClient;
import org.mockito.Mockito;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import software.amazon.awssdk.services.s3.S3Client;

import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_JEAPRESTCLIENT;


@Configuration
@EnableAutoConfiguration(exclude = {
        OutboxSchedulingConfig.class,
        OutboxTransactionConfig.class,
        OutboxMessagingConfig.class,
        OutboxConfig.class
})
@Import({KafkaMockTestConfig.class, PreziusRegisterApplication.class})
public class ITMockConfiguration {

    @Bean
    @Primary
    @Profile(MockProfiles.MOCK_MESSAGESENDER)
    public TransactionalOutbox transactionalOutbox() {
        return Mockito.mock();
    }

    @Bean
    @Primary
    @Profile(MOCK_JEAPRESTCLIENT)
    public JeapOAuth2RestClientBuilderFactory jeapOAuth2RestClientBuilderFactory() {
        return new JeapOAuth2RestClientBuilderFactoryMock();
    }

    @Bean
    @Primary
    public S3Client s3Client() {
        return Mockito.mock();
    }

}
