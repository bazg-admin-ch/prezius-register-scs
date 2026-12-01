package ch.admin.bazg.prezius.register.application.implementation.importmarkimages;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.out.CheckStoredMarkImagePort;
import ch.admin.bazg.prezius.register.application.ports.out.FetchMarkImageFromShabPort;
import ch.admin.bazg.prezius.register.application.ports.out.FetchStoredMarkImagePort;
import ch.admin.bazg.prezius.register.application.ports.out.StoreMarkImagePort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class ImportMarkImagesHandlerIT extends ITBase {

    private static final String BUSINESS_PARTNER_ID = "BP_TEST_001";
    private static final MarkType MARK_TYPE = MarkType.RESPONSIBILITY_MARK;
    private static final long SEQUENCE_NUMBER = 100123L;

    private final ImportMarkImagesHandler handlerUnderTest;

    @MockitoBean
    private CheckStoredMarkImagePort checkStoredMarkImagePort;

    @MockitoBean
    private FetchStoredMarkImagePort fetchStoredMarkImagePort;

    @MockitoBean
    private FetchMarkImageFromShabPort fetchMarkImageFromShabPort;

    @MockitoBean
    private StoreMarkImagePort storeMarkImagePort;

    @BeforeEach
    void setUp() {
        storageHelper.storeAll(OnboardedBusinessPartnerGenerator.generate(bp -> bp.id(BUSINESS_PARTNER_ID)));
    }

     @Test
     void given_imageNotInS3_when_importMarkImages_then_fetchFromShabAndStore() {
         storageHelper.storeAll(RegistrationGenerator.generateAsMark(r -> r
                 .businessPartner(onboardedBusinessPartnerJpaRepository.findById(BUSINESS_PARTNER_ID).orElseThrow())
                 .shabSequenceNumber(SEQUENCE_NUMBER)));
         final MarkImageFile image = new MarkImageFile(new byte[]{1, 2, 3}, "image/png");
         when(checkStoredMarkImagePort.imageExists(MARK_TYPE, SEQUENCE_NUMBER)).thenReturn(false);
         when(fetchMarkImageFromShabPort.fetchImage(anyString())).thenReturn(image);

         handlerUnderTest.importMarkImages();

         verify(storeMarkImagePort).store(image, MARK_TYPE, SEQUENCE_NUMBER);
     }

     @Test
     void given_imageAlreadyInS3_when_importMarkImages_then_skip() {
         storageHelper.storeAll(RegistrationGenerator.generateAsMark(r -> r
                 .businessPartner(onboardedBusinessPartnerJpaRepository.findById(BUSINESS_PARTNER_ID).orElseThrow())
                 .shabSequenceNumber(SEQUENCE_NUMBER)));
         when(checkStoredMarkImagePort.imageExists(MARK_TYPE, SEQUENCE_NUMBER)).thenReturn(true);

         handlerUnderTest.importMarkImages();

         verifyNoInteractions(fetchMarkImageFromShabPort);
         verifyNoInteractions(storeMarkImagePort);
     }

     @Test
     void given_shabFetchFails_when_importMarkImages_then_continueWithoutThrowing() {
         storageHelper.storeAll(RegistrationGenerator.generateAsMark(r -> r
                 .businessPartner(onboardedBusinessPartnerJpaRepository.findById(BUSINESS_PARTNER_ID).orElseThrow())
                 .shabSequenceNumber(SEQUENCE_NUMBER)));
         when(checkStoredMarkImagePort.imageExists(MARK_TYPE, SEQUENCE_NUMBER)).thenReturn(false);
         when(fetchMarkImageFromShabPort.fetchImage(anyString())).thenThrow(new RuntimeException("SHAB unavailable"));

         assertDoesNotThrow(handlerUnderTest::importMarkImages);

         verifyNoInteractions(storeMarkImagePort);
     }

}
