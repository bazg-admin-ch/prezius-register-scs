package ch.admin.bazg.prezius.register.domain.legacy;

import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(classes = {ShabPublArtMapperImpl.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class ShabPublArtMapperTest {

    private final ShabPublArtMapper mapperUnderTest;

    @Test
    void toRegistrationChangeType() {
        assertThat(this.mapperUnderTest.toRegistrationChangeType("1")).isEqualTo(RegistrationChangeType.REGISTRATION);
        assertThat(this.mapperUnderTest.toRegistrationChangeType("2")).isEqualTo(RegistrationChangeType.RENEWAL);
        assertThat(this.mapperUnderTest.toRegistrationChangeType("3")).isEqualTo(RegistrationChangeType.DELETION);
        assertThat(this.mapperUnderTest.toRegistrationChangeType("5")).isEqualTo(RegistrationChangeType.TRANSFER_OF_MARK);

        assertThrows(IllegalArgumentException.class, () -> this.mapperUnderTest.toRegistrationChangeType("4"));
    }
}