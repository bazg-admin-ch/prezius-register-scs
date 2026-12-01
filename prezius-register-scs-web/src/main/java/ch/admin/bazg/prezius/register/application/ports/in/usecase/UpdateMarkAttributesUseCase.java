package ch.admin.bazg.prezius.register.application.ports.in.usecase;

import java.util.List;
import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.jetbrains.annotations.Nullable;

@Validated
public interface UpdateMarkAttributesUseCase {

    void update(@NotNull @Valid Input input);

    record Input(
            @NotNull UUID registrationId,
            @Nullable @Size(max = 255) String charactersCombination,
            @Nullable @Size(max = 255) String numbersCombination,
            @Nullable List<@NotNull UUID> markFrameIds,
            @Nullable List<@NotNull UUID> markDescriptorIds
    ) {}
}
