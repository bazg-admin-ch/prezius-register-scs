import { QdAppSetup, QdAuthConfigServerSide, QdLogLevel } from '@quadrel-enterprise-ui/auth';
import { QdAppEnvironment } from '@quadrel-enterprise-ui/framework';

export const backendServiceEndpointWithoutTrailingSlash: string = 'http://localhost:8690/prezius-register';

export const appSetup: QdAppSetup = {
  production: false,
  serviceEndpoint: backendServiceEndpointWithoutTrailingSlash + '/',
};

export const authConfig: QdAuthConfigServerSide = {
  configPathSegment: 'ui-api/configuration/auth',
  clientId: 'prezius-register-ui',
  systemName: 'prezius',
  logLevel: QdLogLevel.Debug,
  renewUserInfoAfterTokenRenew: true,
  silentRenew: true,
  silentRenewUrl: `${window.location.origin}/assets/auth/silent-renew.html`,
  useAutoLogin: true,
  tokenEnforcedPatterns: [
    `${appSetup.serviceEndpoint}ui-api/registrations`,
    `${appSetup.serviceEndpoint}ui-api/features`,
    `${appSetup.serviceEndpoint}ui-api/mark-frames`,
    `${appSetup.serviceEndpoint}ui-api/mark-descriptors`,
  ],
};

export const appEnvironment: QdAppEnvironment = {
  production: appSetup.production,
  BACKEND_SERVICE_API: appSetup.serviceEndpoint,
  CONFIGURATION_PATH: 'ui-api/configuration/auth',
};
