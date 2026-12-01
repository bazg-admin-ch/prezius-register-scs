package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.markimage;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetMarkImageQuery;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.exception.MarkImageNotFoundException;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class GetMarkImagePublicRestControllerIT extends ITBase {

    private static final String API_URL = "/public-api/mark-images/%s/%d";
    private static final MarkType MARK_TYPE = MarkType.RESPONSIBILITY_MARK;
    private static final long SEQUENCE_NUMBER = 42L;

    private final MockMvc mockMvc;

    @MockitoBean
    private GetMarkImageQuery getMarkImageQuery;

    @Test
    void given_imageExists_when_getMarkImage_then_returnImage() throws Exception {
        final byte[] imageBytes = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47}; // PNG header
        when(getMarkImageQuery.getImage(MARK_TYPE, SEQUENCE_NUMBER))
                .thenReturn(new MarkImageFile(imageBytes, MediaType.IMAGE_PNG_VALUE));

        mockMvc.perform(get(API_URL.formatted(MARK_TYPE.name(), SEQUENCE_NUMBER))
                                .with(authentication(validToken())))
               .andExpect(status().isOk())
               .andExpect(content().contentTypeCompatibleWith(MediaType.IMAGE_PNG))
               .andExpect(content().bytes(imageBytes));
    }

    @Test
    void given_imageNotFound_when_getMarkImage_then_return404() throws Exception {
        when(getMarkImageQuery.getImage(MARK_TYPE, SEQUENCE_NUMBER))
                .thenThrow(new MarkImageNotFoundException(MARK_TYPE, SEQUENCE_NUMBER));

        mockMvc.perform(get(API_URL.formatted(MARK_TYPE.name(), SEQUENCE_NUMBER))
                                .with(authentication(validToken())))
               .andExpect(status().isNotFound());
    }

    private JeapAuthenticationToken validToken() {
        return JeapAuthenticationTestTokenBuilder.create().build();
    }
}
