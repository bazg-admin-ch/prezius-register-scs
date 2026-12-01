package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "prezius.batch-processing")
@Getter
@Setter
class BatchProcessingProperties {
    
    /**
     * Default batch size for processing legacy data
     */
    private int batchSize = 500;

    private int maxRetries = 3;
}
