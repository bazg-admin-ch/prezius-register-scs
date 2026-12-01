package ch.admin.bazg.prezius.register.adapter.out.rest.application;

import ch.admin.bazg.prezius.application.publicapi.client.api.GetApplicationApi;
import ch.admin.bazg.prezius.register.application.ports.out.GetRegistrationApplicationPort;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationApplication;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
class ApplicationServicePublicRestApiAdapter implements GetRegistrationApplicationPort {

    private final GetApplicationApi getApplicationApi;
    private final RegistrationApplicationDtoMapper registrationApplicationDtoMapper;

    @Override
    public RegistrationApplication getById(final UUID applicationId) {
        final var applicationDto = getApplicationApi.getApplication(applicationId);
        return registrationApplicationDtoMapper.toModel(applicationDto, applicationId);
    }
}
