import { QdDialogAuthSessionEndService, QdDialogService } from '@quadrel-enterprise-ui/framework';
import { DialogRef } from '@angular/cdk/dialog';
import { EMPTY, Observable, of } from 'rxjs';
import { Router } from '@angular/router';
import { QdAuthConfigState, QdAuthenticationService, QdAuthorizationService, QdClaims, QdConfigService } from '@quadrel-enterprise-ui/auth';
import { ServiceUrlsResponseDto } from '../modules/openapi';
import { ServiceUrlsService } from '../services/service-urls.service';

export const mockDialogRef: Partial<DialogRef<string>> = {
  closed: of('some-result'),
};

export const mockDialogService: Partial<QdDialogService> = {
  open: jest.fn().mockResolvedValue(mockDialogRef),
};

export const mockRouter: Partial<Router> = {
  navigate: jest.fn(),
  url: '/registrations',
  events: EMPTY,
};

export const fakeAuthenticationService: Partial<QdAuthenticationService> = {
  registerBeforeSessionLogoutHandler: (): void => {},
  login: jest.fn(),
  autoLogin$: jest.fn().mockReturnValue(of(true)),
  getClaims(): Observable<QdClaims> {
    return of({ userroles: [], bproles: {} } as unknown as QdClaims);
  },
  get isAuthenticatedInHeaderWidget$(): Observable<boolean> {
    return of(false);
  },
  get isAuthenticatedInOidcLib$(): Observable<boolean> {
    return of(false);
  },
};

export const fakeAuthorizationService: Partial<QdAuthorizationService> = {
  hasRole: jest.fn().mockReturnValue(of(false)),
  getPartnersMatchingRole: jest.fn().mockReturnValue(of([])),
};

export const fakeLogoutHandler = () => of();

export const fakeAuthSupportService: Partial<QdDialogAuthSessionEndService> = {
  getLogoutHandler: () => fakeLogoutHandler,
};

export const fakeConfigService: Partial<QdConfigService> = {
  get config$(): Observable<QdAuthConfigState> {
    return of({ pamsEnvironment: 'DEV', useAutoLogin: false } as QdAuthConfigState);
  },
};

export const fakeServiceUrlService: Partial<ServiceUrlsService> = {
  getServiceUrls(): Observable<ServiceUrlsResponseDto> {
    return of({
      preziusAnalysisServiceBaseUrl: 'http://localhost:4269/prezius-analysis/',
      preziusBillingServiceBaseUrl: 'http://localhost:4203/prezius-billing/',
      preziusReportingServiceBaseUrl: 'http://localhost:4206/prezius-reporting/',
      preziusApplicationBaseUrl: 'http://localhost:4297/prezius-application/',
      preziusBusinessPartnerMatchingBaseUrl: 'http://localhost:4221/prezius-matchmaking/',
      preziusOrderServiceBaseUrl: 'http://localhost:4200/prezius-order/',
      preziusAuditServiceBaseUrl: 'http://localhost:4265/prezius-audit/',
      preziusInputServiceBaseUrl: 'http://localhost:4205/prezius-input/',
    });
  },
};
