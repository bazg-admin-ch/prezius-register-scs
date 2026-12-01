package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.legacyowner.SynchronizeLegacyOwnerBatchProcessor;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.licenceregistration.SynchronizeLicenceRegistrationBatchProcessor;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markdescriptor.SynchronizeMarkDescriptorBatchProcessor;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markdescriptorconnection.SynchronizeMarkDescriptorConnectionBatchProcessor;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markframe.SynchronizeMarkFrameBatchProcessor;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markframeconnection.SynchronizeMarkFrameConnectionBatchProcessor;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markregistration.SynchronizeMarkRegistrationBatchProcessor;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.registrationchangelog.SynchronizeRegistrationChangeLogInhaberJnBatchProcessor;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.registrationchangelog.SynchronizeRegistrationChangeLogShabBatchProcessor;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.togglz.core.context.FeatureContext;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@RequiredArgsConstructor
class SynchronizeLegacyDataHandlerTest {

    @Mock
    private BatchProcessingProperties batchProcessingProperties;
    @Mock
    private SynchronizeLegacyOwnerBatchProcessor synchronizeLegacyOwnerBatchProcessor;
    @Mock
    private SynchronizeMarkFrameBatchProcessor synchronizeMarkFrameBatchProcessor;
    @Mock
    private SynchronizeMarkDescriptorBatchProcessor synchronizeMarkDescriptorBatchProcessor;
    @Mock
    private SynchronizeLicenceRegistrationBatchProcessor synchronizeLicenceRegistrationBatchProcessor;
    @Mock
    private SynchronizeMarkRegistrationBatchProcessor synchronizeMarkRegistrationBatchProcessor;
    @Mock
    private SynchronizeMarkDescriptorConnectionBatchProcessor synchronizeMarkDescriptorConnectionBatchProcessor;
    @Mock
    private SynchronizeMarkFrameConnectionBatchProcessor synchronizeMarkFrameConnectionBatchProcessor;
    @Mock
    private SynchronizeRegistrationChangeLogShabBatchProcessor synchronizeRegistrationChangeLogShabBatchProcessor;
    @Mock
    private SynchronizeRegistrationChangeLogInhaberJnBatchProcessor synchronizeRegistrationChangeLogInhaberJnBatchProcessor;

    @InjectMocks
    private SynchronizeLegacyDataHandler synchronizeLegacyDataHandler;

    @Test
    void whenCalled_thenDoNothing() {
        synchronizeLegacyDataHandler.process();

        verify(synchronizeLegacyOwnerBatchProcessor, never()).process(anyInt(), anyInt());
        verify(synchronizeMarkFrameBatchProcessor, never()).process(anyInt(), anyInt());
        verify(synchronizeMarkDescriptorBatchProcessor, never()).process(anyInt(), anyInt());
        verify(synchronizeLicenceRegistrationBatchProcessor, never()).process(anyInt(), anyInt());
        verify(synchronizeMarkRegistrationBatchProcessor, never()).process(anyInt(), anyInt());
        verify(synchronizeMarkDescriptorConnectionBatchProcessor, never()).process(anyInt(), anyInt());
        verify(synchronizeMarkFrameConnectionBatchProcessor, never()).process(anyInt(), anyInt());
        verify(synchronizeRegistrationChangeLogShabBatchProcessor, never()).process(anyInt(), anyInt());
        verify(synchronizeRegistrationChangeLogInhaberJnBatchProcessor, never()).process(anyInt(), anyInt());
    }

    @Test
    void whenCalledAndPrezius3_0Disabled_thenSynchronize() {
        FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);
        try {
            when(batchProcessingProperties.getBatchSize()).thenReturn(500);
            when(batchProcessingProperties.getMaxRetries()).thenReturn(3);

            synchronizeLegacyDataHandler.process();

            verify(synchronizeLegacyOwnerBatchProcessor).process(anyInt(), anyInt());
            verify(synchronizeMarkFrameBatchProcessor).process(anyInt(), anyInt());
            verify(synchronizeMarkDescriptorBatchProcessor).process(anyInt(), anyInt());
            verify(synchronizeLicenceRegistrationBatchProcessor).process(anyInt(), anyInt());
            verify(synchronizeMarkRegistrationBatchProcessor).process(anyInt(), anyInt());
            verify(synchronizeMarkDescriptorConnectionBatchProcessor).process(anyInt(), anyInt());
            verify(synchronizeMarkFrameConnectionBatchProcessor).process(anyInt(), anyInt());
            verify(synchronizeRegistrationChangeLogShabBatchProcessor).process(anyInt(), anyInt());
            verify(synchronizeRegistrationChangeLogInhaberJnBatchProcessor).process(anyInt(), anyInt());
        } finally {
            FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
        }
    }
}