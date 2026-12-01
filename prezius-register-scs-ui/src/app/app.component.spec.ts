import { TranslateModule } from '@ngx-translate/core';
import { QdAuthenticationService, QdAuthorizationService, QdClaims, QdConfigService } from '@quadrel-enterprise-ui/auth';
import { QdDialogAuthSessionEndService, QdShellConfig, QdShellNavigationConfig } from '@quadrel-enterprise-ui/framework';
import { AppComponent } from './app.component';
import { ComponentFixture, fakeAsync, TestBed, tick } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { By } from '@angular/platform-browser';
import { BehaviorSubject, firstValueFrom, of, skip, Subject } from 'rxjs';
import { ServiceUrlsService } from './services/service-urls.service';
import { EXTERNAL_NAVIGATOR } from './services/external-navigator';
import { ActivatedRoute, NavigationEnd, Router } from '@angular/router';
import { AsyncPipe } from '@angular/common';
import { fakeAuthenticationService, fakeAuthorizationService, fakeAuthSupportService, fakeConfigService, fakeServiceUrlService, mockRouter } from './test/service-mocks';
import { provideMockStore } from '@ngrx/store/testing';
import { StoreModule } from '@ngrx/store';
import { RegistrationCommentStore, ViewModel } from './store/registration-comment.component.store';
import { RegistrationCommentDto } from './modules/openapi';

describe('AppComponent', (): void => {
  let component: AppComponent;
  let fixture: ComponentFixture<AppComponent>;
  let authenticationService: QdAuthenticationService;
  let authorizationService: QdAuthorizationService;
  let serviceUrlsService: ServiceUrlsService;

  beforeEach(async (): Promise<void> => {
    await TestBed.configureTestingModule({
      imports: [AppComponent, StoreModule.forRoot({}), HttpClientTestingModule, TranslateModule.forRoot()],
      providers: [
        { provide: QdDialogAuthSessionEndService, useValue: fakeAuthSupportService },
        { provide: QdAuthenticationService, useValue: fakeAuthenticationService },
        { provide: QdAuthorizationService, useValue: fakeAuthorizationService },
        { provide: ServiceUrlsService, useValue: fakeServiceUrlService },
        { provide: EXTERNAL_NAVIGATOR, useValue: jest.fn() },
        { provide: QdConfigService, useValue: fakeConfigService },
        { provide: Router, useValue: mockRouter },
        { provide: ActivatedRoute, useValue: { params: of({}), queryParams: of({}), url: of([]), snapshot: { paramMap: { get: () => null } } } },
        provideMockStore({
          initialState: {
            featureFlags: {
              PREZIUS_3_0: true,
            },
          },
        }),
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();
    TestBed.inject(HttpTestingController);
    authenticationService = TestBed.inject(QdAuthenticationService);
    authorizationService = TestBed.inject(QdAuthorizationService);
    serviceUrlsService = TestBed.inject(ServiceUrlsService);
  });

  beforeEach((): void => {
    // Add login button before component initialization so MutationObserver can detect it
    const mockLoginButton = document.createElement('a');
    mockLoginButton.id = 'ob-service-navigation-authentication-link-to-login';
    mockLoginButton.href = 'https://eportal-r.example.com/login';
    document.body.appendChild(mockLoginButton);

    fixture = TestBed.createComponent(AppComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach((): void => {
    // Clean up login button
    const loginButton = document.getElementById('ob-service-navigation-authentication-link-to-login');
    if (loginButton) {
      loginButton.remove();
    }
  });

  it('should create', (): void => {
    expect(component).toBeTruthy();
  });

  it('should test if the registerLogoutHandler is called in ngOnInit', (): void => {
    const registerLogoutHandler = jest.spyOn(authenticationService, 'registerBeforeSessionLogoutHandler');
    component.ngOnInit();
    expect(registerLogoutHandler).toHaveBeenCalled();
  });

  it('should generate the shellConfig when ngOnInit is called', async (): Promise<void> => {
    const hasRoleFunction = jest.spyOn(authorizationService, 'hasRole').mockClear();
    component.ngOnInit();
    expect(hasRoleFunction).toHaveBeenCalledTimes(2);
    const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
    expect(config).toBeTruthy();
    expect(config.title).toStrictEqual({ i18n: 'i18n.application.title' });
    expect(config.serviceNavigation.isInfoActive).toBeFalsy();
    expect(config.serviceNavigation.showLanguages).toBeTruthy();
    expect(config.serviceNavigation.showNotifications).toBeTruthy();
    expect(config.serviceNavigation.showEportalServices).toBeTruthy();
    expect(config.serviceNavigation.showProfile).toBeTruthy();
    expect(config.serviceNavigation.languageList).toStrictEqual(['de', 'fr', 'it', 'en']);
    expect(config.serviceNavigation.pamsEnvironment).toBe('DEV');
    expect(config.isInternal).toBeTruthy();
    expect(config.isFooterSticky).toBeTruthy();
  });

  describe('navigation links', (): void => {
    it('should show always preziusInfo', async (): Promise<void> => {
      jest.spyOn(authenticationService, 'getClaims').mockReturnValue(of({ userroles: [], bproles: {} } as unknown as QdClaims));
      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      expect(config.navigation).toHaveLength(1);
      expect(config.navigation[0].i18n).toBe('i18n.navigation.preziusInfo');
      expect(config.navigation[0].icon).toBe('circleInfo');
    });

    it('should show Reporting for EMK with prezius_@reporting_#read role', async (): Promise<void> => {
      jest.spyOn(authenticationService, 'getClaims').mockReturnValue(of({ userroles: ['prezius_@reporting_#read'], bproles: {} } as unknown as QdClaims));
      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      const reportingItem = config.navigation.find((n) => n.i18n === 'i18n.navigation.reporting');
      expect(reportingItem).toBeTruthy();
      expect(reportingItem?.icon).toBe('analytics');
    });

    it('should show Order for GP with prezius_@order_#read role in bproles', async (): Promise<void> => {
      jest.spyOn(authenticationService, 'getClaims').mockReturnValue(of({ userroles: [], bproles: { bp1: ['prezius_@order_#read'] } } as unknown as QdClaims));
      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      const orderItem = config.navigation.find((n) => n.i18n === 'i18n.navigation.orders');
      expect(orderItem).toBeTruthy();
      expect(orderItem?.icon).toBe('cube');
    });

    it('should show Order for EMK with prezius_@order_#read role', async (): Promise<void> => {
      jest.spyOn(authenticationService, 'getClaims').mockReturnValue(of({ userroles: ['prezius_@order_#read'], bproles: {} } as unknown as QdClaims));
      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      const orderItem = config.navigation.find((n) => n.i18n === 'i18n.navigation.orders');
      expect(orderItem).toBeTruthy();
      expect(orderItem?.icon).toBe('cube');
    });

    it('should show Application for EMK with prezius_@marklicence-application_#read role', async (): Promise<void> => {
      jest.spyOn(authenticationService, 'getClaims').mockReturnValue(of({ userroles: ['prezius_@marklicence-application_#read'], bproles: {} } as unknown as QdClaims));
      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      const appItem = config.navigation.find((n) => n.i18n === 'i18n.navigation.application');
      expect(appItem).toBeTruthy();
      expect(appItem?.icon).toBe('licenseDraft');
    });

    it('should show Application for EMK with prezius_@agreement-application_#read role (OR condition)', async (): Promise<void> => {
      jest.spyOn(authenticationService, 'getClaims').mockReturnValue(of({ userroles: ['prezius_@agreement-application_#read'], bproles: {} } as unknown as QdClaims));
      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      expect(config.navigation.some((n) => n.i18n === 'i18n.navigation.application')).toBeTruthy();
    });

    it('should show Application for GP with prezius_@application_#read role', async (): Promise<void> => {
      jest.spyOn(authenticationService, 'getClaims').mockReturnValue(of({ userroles: [], bproles: { bp1: ['prezius_@application_#read'] } } as unknown as QdClaims));
      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      const appItem = config.navigation.find((n) => n.i18n === 'i18n.navigation.application');
      expect(appItem).toBeTruthy();
      expect(appItem?.icon).toBe('licenseDraft');
    });

    it('should show Billing for GP with prezius_@billing_#read role', async (): Promise<void> => {
      jest.spyOn(authenticationService, 'getClaims').mockReturnValue(of({ userroles: [], bproles: { bp1: ['prezius_@billing_#read'] } } as unknown as QdClaims));
      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      const appItem = config.navigation.find((n) => n.i18n === 'i18n.navigation.invoices');
      expect(appItem).toBeTruthy();
      expect(appItem?.icon).toBe('fileText');
    });

    it('should show Billing for EMK with prezius_@billing_#read role', async (): Promise<void> => {
      jest.spyOn(authenticationService, 'getClaims').mockReturnValue(of({ userroles: ['prezius_@billing_#read'], bproles: {} } as unknown as QdClaims));
      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      const appItem = config.navigation.find((n) => n.i18n === 'i18n.navigation.invoices');
      expect(appItem).toBeTruthy();
      expect(appItem?.icon).toBe('fileText');
    });

    it('should show Matchmaking only for EMK with prezius_@bpmatching_#read role', async (): Promise<void> => {
      jest.spyOn(authenticationService, 'getClaims').mockReturnValue(of({ userroles: ['prezius_@bpmatching_#read'], bproles: {} } as unknown as QdClaims));
      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      const matchItem = config.navigation.find((n) => n.i18n === 'i18n.navigation.matchmaking');
      expect(matchItem).toBeTruthy();
      expect(matchItem?.icon).toBe('circleArrow');
    });

    it('should not show Matchmaking for GP-only (prezius_@bpmatching_#read only in bproles)', async () => {
      jest.spyOn(authenticationService, 'getClaims').mockReturnValue(of({ userroles: [], bproles: { bp1: ['prezius_@bpmatching_#read'] } } as unknown as QdClaims));
      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      expect(config.navigation.some((n) => n.i18n === 'i18n.navigation.matchmaking')).toBeFalsy();
    });

    it('should show Analysis only for EMK with prezius_@analysis_#read role', async (): Promise<void> => {
      jest.spyOn(authenticationService, 'getClaims').mockReturnValue(of({ userroles: ['prezius_@analysis_#read'], bproles: {} } as unknown as QdClaims));
      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      const analysisItem = config.navigation.find((n) => n.i18n === 'i18n.navigation.protocols');
      expect(analysisItem).toBeTruthy();
      expect(analysisItem?.icon).toBe('task');
    });

    it('should not show Reporting and Analysis for GP-only', async () => {
      jest
        .spyOn(authenticationService, 'getClaims')
        .mockReturnValue(of({ userroles: [], bproles: { bp1: ['prezius_@reporting_#read', 'prezius_@analysis_#read'] } } as unknown as QdClaims));
      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      expect(config.navigation.some((n) => n.i18n === 'i18n.navigation.reporting')).toBeFalsy();
      expect(config.navigation.some((n) => n.i18n === 'i18n.navigation.protocols')).toBeFalsy();
    });

    it('should show Audit for EMK with prezius_@auditcase_#read role', async (): Promise<void> => {
      jest.spyOn(authenticationService, 'getClaims').mockReturnValue(of({ userroles: ['prezius_@auditcase_#read'], bproles: {} } as unknown as QdClaims));
      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      const auditItem: QdShellNavigationConfig = config.navigation.find((n: QdShellNavigationConfig): boolean => n.i18n === 'i18n.navigation.audit');
      expect(auditItem).toBeTruthy();
      expect(auditItem?.icon).toBe('eye');
    });

    it('should show Audit for GP with prezius_@auditcase_#read role in bproles', async (): Promise<void> => {
      jest.spyOn(authenticationService, 'getClaims').mockReturnValue(of({ userroles: [], bproles: { bp1: ['prezius_@auditcase_#read'] } } as unknown as QdClaims));
      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      const auditItem: QdShellNavigationConfig = config.navigation.find((n: QdShellNavigationConfig): boolean => n.i18n === 'i18n.navigation.audit');
      expect(auditItem).toBeTruthy();
      expect(auditItem?.icon).toBe('eye');
    });

    it('should not show Audit without the auditcase role', async (): Promise<void> => {
      jest.spyOn(authenticationService, 'getClaims').mockReturnValue(of({ userroles: [], bproles: {} } as unknown as QdClaims));
      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      expect(config.navigation.some((n: QdShellNavigationConfig): boolean => n.i18n === 'i18n.navigation.audit')).toBeFalsy();
    });

    it('should navigate to the audit service url when the Audit navigation handler is invoked', async (): Promise<void> => {
      jest.spyOn(authenticationService, 'getClaims').mockReturnValue(of({ userroles: ['prezius_@auditcase_#read'], bproles: {} } as unknown as QdClaims));
      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      const auditItem: QdShellNavigationConfig = config.navigation.find((n: QdShellNavigationConfig): boolean => n.i18n === 'i18n.navigation.audit');

      auditItem?.handler();
      expect(TestBed.inject(EXTERNAL_NAVIGATOR)).toHaveBeenCalledWith('http://localhost:4265/prezius-audit/');
    });

    it('should show all 8 items for EMK with all roles present', async (): Promise<void> => {
      jest.spyOn(authenticationService, 'getClaims').mockReturnValue(
        of({
          userroles: [
            'prezius_@marklicence-application_#read',
            'prezius_@bpmatching_#read',
            'prezius_@billing_#read',
            'prezius_@reporting_#read',
            'prezius_@order_#read',
            'prezius_@analysis_#read',
            'prezius_@auditcase_#read',
          ],
          bproles: {},
        } as unknown as QdClaims),
      );

      component.ngOnInit();
      const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
      expect(config.navigation).toHaveLength(8);

      const externalNavigator = TestBed.inject(EXTERNAL_NAVIGATOR);
      const expectedNavigation = [
        { i18n: 'i18n.navigation.preziusInfo', icon: 'circleInfo', url: null, isCurrent: true },
        { i18n: 'i18n.navigation.application', icon: 'licenseDraft', url: 'http://localhost:4297/prezius-application/' },
        { i18n: 'i18n.navigation.matchmaking', icon: 'circleArrow', url: 'http://localhost:4221/prezius-matchmaking/' },
        { i18n: 'i18n.navigation.invoices', icon: 'fileText', url: 'http://localhost:4203/prezius-billing/' },
        { i18n: 'i18n.navigation.reporting', icon: 'analytics', url: 'http://localhost:4206/prezius-reporting/' },
        { i18n: 'i18n.navigation.orders', icon: 'cube', url: 'http://localhost:4200/prezius-order/' },
        { i18n: 'i18n.navigation.protocols', icon: 'task', url: 'http://localhost:4269/prezius-analysis/' },
        { i18n: 'i18n.navigation.audit', icon: 'eye', url: 'http://localhost:4265/prezius-audit/' },
      ];

      expectedNavigation.forEach((expected, index): void => {
        const actual = config.navigation[index];
        expect(actual.i18n).toBe(expected.i18n);
        expect(actual.icon).toBe(expected.icon);
        expect(actual.isCurrent).toBe(expected.isCurrent);
        actual.handler();
        if (expected.url !== null) {
          expect(externalNavigator).toHaveBeenCalledWith(expected.url);
        } else {
          expect(mockRouter.navigate).toHaveBeenCalledWith(['registrations']);
        }
      });
    });
  });

  describe('Login Button Interceptor', () => {
    it('should set up login click handler on initialization', () => {
      expect(component['loginButtonClickHandler']).toBeDefined();
    });

    it('should attach document-level event listener in capture phase', () => {
      const addEventListenerSpy = jest.spyOn(document, 'addEventListener');

      // Create new component to test setup
      const newFixture = TestBed.createComponent(AppComponent);
      const newComponent = newFixture.componentInstance;
      newFixture.detectChanges();

      expect(addEventListenerSpy).toHaveBeenCalledWith('click', expect.any(Function), true);

      addEventListenerSpy.mockRestore();
      newComponent.ngOnDestroy();
    });

    it('should intercept clicks on the login button', () => {
      const autoLoginSpy = jest.spyOn(authenticationService, 'autoLogin$').mockReturnValue(of(true));
      const loginButton = document.getElementById('ob-service-navigation-authentication-link-to-login')!;

      // Simulate a click on the login button
      const clickEvent = new MouseEvent('click', { bubbles: true, cancelable: true });
      loginButton.dispatchEvent(clickEvent);

      expect(autoLoginSpy).toHaveBeenCalledWith({ data: {} }, { url: '/registrations' });
      autoLoginSpy.mockRestore();
    });

    it('should prevent default behavior when login button is clicked', () => {
      const loginButton = document.getElementById('ob-service-navigation-authentication-link-to-login')!;

      const clickEvent = new MouseEvent('click', { bubbles: true, cancelable: true });
      const preventDefaultSpy = jest.spyOn(clickEvent, 'preventDefault');

      loginButton.dispatchEvent(clickEvent);

      expect(preventDefaultSpy).toHaveBeenCalled();
    });

    it('should intercept clicks on child elements of the login button', () => {
      const autoLoginSpy = jest.spyOn(authenticationService, 'autoLogin$').mockReturnValue(of(true));
      const loginButton = document.getElementById('ob-service-navigation-authentication-link-to-login')!;

      // Add a child element (like an icon or span)
      const childElement = document.createElement('span');
      childElement.textContent = 'Login';
      loginButton.appendChild(childElement);

      // Click on the child element
      const clickEvent = new MouseEvent('click', { bubbles: true, cancelable: true });
      childElement.dispatchEvent(clickEvent);

      expect(autoLoginSpy).toHaveBeenCalledWith({ data: {} }, { url: '/registrations' });
      autoLoginSpy.mockRestore();
    });

    it('should not intercept clicks on other elements', () => {
      const autoLoginSpy = jest.spyOn(authenticationService, 'autoLogin$').mockReturnValue(of(true));

      // Create a different button
      const otherButton = document.createElement('button');
      otherButton.id = 'some-other-button';
      document.body.appendChild(otherButton);

      // Click on the other button
      const clickEvent = new MouseEvent('click', { bubbles: true, cancelable: true });
      otherButton.dispatchEvent(clickEvent);

      expect(autoLoginSpy).not.toHaveBeenCalled();

      otherButton.remove();
      autoLoginSpy.mockRestore();
    });

    it('should clean up document event listener on destroy', () => {
      const removeEventListenerSpy = jest.spyOn(document, 'removeEventListener');

      component.ngOnDestroy();

      expect(removeEventListenerSpy).toHaveBeenCalledWith('click', expect.any(Function), true);
      expect(component['loginButtonClickHandler']).toBeUndefined();

      removeEventListenerSpy.mockRestore();
    });

    it('should handle destroy gracefully when handler is already undefined', () => {
      component['loginButtonClickHandler'] = undefined;

      expect(() => {
        component.ngOnDestroy();
      }).not.toThrow();
    });

    it('should intercept login button even when created after component initialization', () => {
      // Remove existing button
      const existingButton = document.getElementById('ob-service-navigation-authentication-link-to-login');
      existingButton?.remove();

      const autoLoginSpy = jest.spyOn(authenticationService, 'autoLogin$').mockReturnValue(of(true));

      // Create button after component is initialized
      const newLoginButton = document.createElement('a');
      newLoginButton.id = 'ob-service-navigation-authentication-link-to-login';
      newLoginButton.href = 'https://eportal-r.example.com/login';
      document.body.appendChild(newLoginButton);

      // Click on the newly created button
      const clickEvent = new MouseEvent('click', { bubbles: true, cancelable: true });
      newLoginButton.dispatchEvent(clickEvent);

      expect(autoLoginSpy).toHaveBeenCalledWith({ data: {} }, { url: '/registrations' });

      newLoginButton.remove();
      autoLoginSpy.mockRestore();
    });
  });

  describe('SSO Session OAuth Flow Trigger', () => {
    let configSubject: BehaviorSubject<any>;
    let isAuthenticatedInHeaderWidgetSubject: BehaviorSubject<boolean>;
    let isAuthenticatedInOidcLibSubject: BehaviorSubject<boolean>;
    let testConfigService: any;
    let testAuthenticationService: any;

    const setupTestBed = (authService: any, configService: any) => {
      TestBed.resetTestingModule();
      TestBed.configureTestingModule({
        imports: [AppComponent, StoreModule.forRoot({}), HttpClientTestingModule, TranslateModule.forRoot()],
        providers: [
          { provide: QdDialogAuthSessionEndService, useValue: fakeAuthSupportService },
          { provide: QdAuthenticationService, useValue: authService },
          { provide: QdAuthorizationService, useValue: fakeAuthorizationService },
          { provide: ServiceUrlsService, useValue: fakeServiceUrlService },
          { provide: QdConfigService, useValue: configService },
          { provide: Router, useValue: mockRouter },
          { provide: ActivatedRoute, useValue: { params: of({}), queryParams: of({}), url: of([]), snapshot: { paramMap: { get: () => null } } } },
          provideMockStore({
            initialState: {
              featureFlags: {
                PREZIUS_3_0: true,
              },
            },
          }),
        ],
        schemas: [NO_ERRORS_SCHEMA],
      }).compileComponents();
    };

    beforeEach(() => {
      sessionStorage.removeItem(AppComponent.SSO_LOGIN_ATTEMPTED_KEY);

      configSubject = new BehaviorSubject({ useAutoLogin: false, pamsEnvironment: 'DEV' });
      isAuthenticatedInHeaderWidgetSubject = new BehaviorSubject(false);
      isAuthenticatedInOidcLibSubject = new BehaviorSubject(false);

      testConfigService = {
        get config$() {
          return configSubject.asObservable();
        },
      };

      testAuthenticationService = {
        registerBeforeSessionLogoutHandler: jest.fn(),
        autoLogin$: jest.fn().mockReturnValue(of(true)),
        getClaims: () => of(),
        get isAuthenticatedInHeaderWidget$() {
          return isAuthenticatedInHeaderWidgetSubject.asObservable();
        },
        get isAuthenticatedInOidcLib$() {
          return isAuthenticatedInOidcLibSubject.asObservable();
        },
      };
    });

    afterEach(() => {
      sessionStorage.removeItem(AppComponent.SSO_LOGIN_ATTEMPTED_KEY);
    });

    it('should trigger OAuth flow when auto-login is disabled and SSO session exists but OAuth session does not', fakeAsync(() => {
      setupTestBed(testAuthenticationService, testConfigService);

      const testFixture = TestBed.createComponent(AppComponent);
      const testComponent = testFixture.componentInstance;

      const autoLoginSpy = jest.spyOn(testAuthenticationService, 'autoLogin$');

      testFixture.detectChanges();

      // Simulate SSO session active but OAuth session not active
      isAuthenticatedInHeaderWidgetSubject.next(true);
      isAuthenticatedInOidcLibSubject.next(false);

      tick();

      expect(autoLoginSpy).toHaveBeenCalled();
      testComponent.ngOnDestroy();
    }));

    it('should not trigger OAuth flow when auto-login is enabled', fakeAsync(() => {
      setupTestBed(testAuthenticationService, testConfigService);

      const testFixture = TestBed.createComponent(AppComponent);
      const testComponent = testFixture.componentInstance;

      const autoLoginSpy = jest.spyOn(testAuthenticationService, 'autoLogin$');

      // Set auto-login to true before detectChanges
      configSubject.next({ useAutoLogin: true, pamsEnvironment: 'DEV' });

      testFixture.detectChanges();

      isAuthenticatedInHeaderWidgetSubject.next(true);
      isAuthenticatedInOidcLibSubject.next(false);

      tick();

      expect(autoLoginSpy).not.toHaveBeenCalled();
      testComponent.ngOnDestroy();
    }));

    it('should not trigger OAuth flow when SSO session does not exist', fakeAsync(() => {
      setupTestBed(testAuthenticationService, testConfigService);

      const testFixture = TestBed.createComponent(AppComponent);
      const testComponent = testFixture.componentInstance;

      const autoLoginSpy = jest.spyOn(testAuthenticationService, 'autoLogin$');

      testFixture.detectChanges();

      // No SSO session
      isAuthenticatedInHeaderWidgetSubject.next(false);
      isAuthenticatedInOidcLibSubject.next(false);

      tick();

      expect(autoLoginSpy).not.toHaveBeenCalled();
      testComponent.ngOnDestroy();
    }));

    it('should not trigger OAuth flow when both SSO and OAuth sessions exist', fakeAsync(() => {
      // Initialize observables with both sessions active
      const bothSessionsConfigSubject = new BehaviorSubject({ useAutoLogin: false, pamsEnvironment: 'DEV' });
      const bothSessionsHeaderWidgetSubject = new BehaviorSubject(true);
      const bothSessionsOidcLibSubject = new BehaviorSubject(true);

      const bothSessionsConfigService = {
        get config$() {
          return bothSessionsConfigSubject.asObservable();
        },
      };

      const bothSessionsAuthService = {
        registerBeforeSessionLogoutHandler: jest.fn(),
        autoLogin$: jest.fn().mockReturnValue(of(true)),
        getClaims: () => of(),
        get isAuthenticatedInHeaderWidget$() {
          return bothSessionsHeaderWidgetSubject.asObservable();
        },
        get isAuthenticatedInOidcLib$() {
          return bothSessionsOidcLibSubject.asObservable();
        },
      };

      setupTestBed(bothSessionsAuthService, bothSessionsConfigService);

      const testFixture = TestBed.createComponent(AppComponent);
      const testComponent = testFixture.componentInstance;

      const loginSpy = jest.spyOn(bothSessionsAuthService, 'autoLogin$');

      testFixture.detectChanges();

      tick();

      expect(loginSpy).not.toHaveBeenCalled();
      testComponent.ngOnDestroy();
    }));

    it('should trigger OAuth flow only once even if observables emit multiple values', fakeAsync(() => {
      setupTestBed(testAuthenticationService, testConfigService);

      const testFixture = TestBed.createComponent(AppComponent);
      const testComponent = testFixture.componentInstance;

      const autoLoginSpy = jest.spyOn(testAuthenticationService, 'autoLogin$');

      testFixture.detectChanges();

      // Trigger the condition multiple times
      isAuthenticatedInHeaderWidgetSubject.next(true);
      isAuthenticatedInOidcLibSubject.next(false);

      tick();

      isAuthenticatedInHeaderWidgetSubject.next(true);
      isAuthenticatedInOidcLibSubject.next(false);

      tick();

      // Should be called only once due to take(1)
      expect(autoLoginSpy).toHaveBeenCalledTimes(1);
      testComponent.ngOnDestroy();
    }));

    it('should clean up subscription on component destroy', () => {
      setupTestBed(testAuthenticationService, testConfigService);

      const testFixture = TestBed.createComponent(AppComponent);
      const testComponent = testFixture.componentInstance;

      testFixture.detectChanges();

      expect(testComponent['ssoSessionSubscription']).toBeDefined();

      testComponent.ngOnDestroy();

      expect(testComponent['ssoSessionSubscription']).toBeUndefined();
    });

    it('should handle destroy gracefully when subscription is already undefined', () => {
      setupTestBed(testAuthenticationService, testConfigService);

      const testFixture = TestBed.createComponent(AppComponent);
      const testComponent = testFixture.componentInstance;

      testFixture.detectChanges();

      testComponent['ssoSessionSubscription'] = undefined;
      testComponent['authSuccessSubscription'] = undefined;

      expect(() => {
        testComponent.ngOnDestroy();
      }).not.toThrow();
    });

    it('should set sessionStorage flag before calling login', fakeAsync(() => {
      setupTestBed(testAuthenticationService, testConfigService);

      const testFixture = TestBed.createComponent(AppComponent);
      const testComponent = testFixture.componentInstance;

      testFixture.detectChanges();

      isAuthenticatedInHeaderWidgetSubject.next(true);
      isAuthenticatedInOidcLibSubject.next(false);

      tick();

      expect(sessionStorage.getItem(AppComponent.SSO_LOGIN_ATTEMPTED_KEY)).toBe('true');
      testComponent.ngOnDestroy();
    }));

    it('should not trigger OAuth flow when sessionStorage flag is already set', fakeAsync(() => {
      sessionStorage.setItem(AppComponent.SSO_LOGIN_ATTEMPTED_KEY, 'true');

      setupTestBed(testAuthenticationService, testConfigService);

      const testFixture = TestBed.createComponent(AppComponent);
      const testComponent = testFixture.componentInstance;

      const autoLoginSpy = jest.spyOn(testAuthenticationService, 'autoLogin$');
      const consoleErrorSpy = jest.spyOn(console, 'error').mockImplementation();

      testFixture.detectChanges();

      isAuthenticatedInHeaderWidgetSubject.next(true);
      isAuthenticatedInOidcLibSubject.next(false);

      tick();

      expect(autoLoginSpy).not.toHaveBeenCalled();
      expect(consoleErrorSpy).toHaveBeenCalledWith(expect.stringContaining('SSO login was already attempted'));
      consoleErrorSpy.mockRestore();
      testComponent.ngOnDestroy();
    }));

    it('should clear sessionStorage flag when OIDC authentication succeeds', fakeAsync(() => {
      sessionStorage.setItem(AppComponent.SSO_LOGIN_ATTEMPTED_KEY, 'true');

      setupTestBed(testAuthenticationService, testConfigService);

      const testFixture = TestBed.createComponent(AppComponent);
      const testComponent = testFixture.componentInstance;

      testFixture.detectChanges();

      isAuthenticatedInOidcLibSubject.next(true);

      tick();

      expect(sessionStorage.getItem(AppComponent.SSO_LOGIN_ATTEMPTED_KEY)).toBeNull();
      testComponent.ngOnDestroy();
    }));

    it('should allow SSO login again after a successful authentication clears the flag', fakeAsync(() => {
      setupTestBed(testAuthenticationService, testConfigService);

      const testFixture = TestBed.createComponent(AppComponent);
      const testComponent = testFixture.componentInstance;

      const autoLoginSpy = jest.spyOn(testAuthenticationService, 'autoLogin$');

      testFixture.detectChanges();

      // First: trigger SSO login
      isAuthenticatedInHeaderWidgetSubject.next(true);
      isAuthenticatedInOidcLibSubject.next(false);
      tick();
      expect(autoLoginSpy).toHaveBeenCalledTimes(1);
      expect(sessionStorage.getItem(AppComponent.SSO_LOGIN_ATTEMPTED_KEY)).toBe('true');

      // Then: auth succeeds → flag should be cleared
      isAuthenticatedInOidcLibSubject.next(true);
      tick();
      expect(sessionStorage.getItem(AppComponent.SSO_LOGIN_ATTEMPTED_KEY)).toBeNull();

      testComponent.ngOnDestroy();
    }));

    it('should clean up auth success subscription on destroy', () => {
      setupTestBed(testAuthenticationService, testConfigService);

      const testFixture = TestBed.createComponent(AppComponent);
      const testComponent = testFixture.componentInstance;

      testFixture.detectChanges();

      expect(testComponent['authSuccessSubscription']).toBeDefined();

      testComponent.ngOnDestroy();

      expect(testComponent['authSuccessSubscription']).toBeUndefined();
    });
  });
});

describe('old navigation behavior', (): void => {
  let component: AppComponent;
  let fixture: ComponentFixture<AppComponent>;
  let authenticationService: QdAuthenticationService;
  let authorizationService: QdAuthorizationService;
  let serviceUrlsService: ServiceUrlsService;

  beforeEach(async (): Promise<void> => {
    await TestBed.configureTestingModule({
      imports: [AppComponent, StoreModule.forRoot({}), HttpClientTestingModule, TranslateModule.forRoot()],
      providers: [
        { provide: QdDialogAuthSessionEndService, useValue: fakeAuthSupportService },
        { provide: QdAuthenticationService, useValue: fakeAuthenticationService },
        { provide: QdAuthorizationService, useValue: fakeAuthorizationService },
        { provide: ServiceUrlsService, useValue: fakeServiceUrlService },
        { provide: EXTERNAL_NAVIGATOR, useValue: jest.fn() },
        { provide: QdConfigService, useValue: fakeConfigService },
        { provide: Router, useValue: mockRouter },
        { provide: ActivatedRoute, useValue: { params: of({}), queryParams: of({}), url: of([]), snapshot: { paramMap: { get: () => null } } } },
        provideMockStore({
          initialState: {
            featureFlags: {
              PREZIUS_3_0: false,
            },
          },
        }),
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();
    TestBed.inject(HttpTestingController);
    authenticationService = TestBed.inject(QdAuthenticationService);
    authorizationService = TestBed.inject(QdAuthorizationService);
    serviceUrlsService = TestBed.inject(ServiceUrlsService);
  });

  beforeEach((): void => {
    // Add login button before component initialization so MutationObserver can detect it
    const mockLoginButton = document.createElement('a');
    mockLoginButton.id = 'ob-service-navigation-authentication-link-to-login';
    mockLoginButton.href = 'https://eportal-r.example.com/login';
    document.body.appendChild(mockLoginButton);

    fixture = TestBed.createComponent(AppComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach((): void => {
    // Clean up login button
    const loginButton = document.getElementById('ob-service-navigation-authentication-link-to-login');
    if (loginButton) {
      loginButton.remove();
    }
  });

  it('should generate the shellConfig when the user has the correct role then show all links in the navigation', async (): Promise<void> => {
    jest.spyOn(authorizationService, 'hasRole').mockReturnValue(of(true));
    component.ngOnInit();
    const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
    expect(config).toBeTruthy();
    expect(config.navigation.length).toBe(1);
  });

  it("should generate the shellConfig when the user doesn't have the correct role then show only public links in the navigation", async (): Promise<void> => {
    jest.spyOn(authorizationService, 'hasRole').mockReturnValue(of(false));
    component.ngOnInit();
    const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
    expect(config).toBeTruthy();
    expect(config.navigation).toHaveLength(0);
  });

  it('should call the router when the navigation handler of the first entry is called', async (): Promise<void> => {
    jest.spyOn(authorizationService, 'hasRole').mockReturnValue(of(true));
    const getServiceUrlsFunction = jest.spyOn(serviceUrlsService, 'getServiceUrls');
    component.ngOnInit();
    const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
    expect(config).toBeTruthy();
    expect(config.navigation).toHaveLength(1);
    config.navigation[0].handler();
    expect(getServiceUrlsFunction).toHaveBeenCalled();
  });

  it('should set the correct icons and translations for the deeplinks', async (): Promise<void> => {
    jest.spyOn(authorizationService, 'hasRole').mockReturnValue(of(false));
    component.ngOnInit();
    const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
    expect(config).toBeTruthy();
    expect(config.navigation).toHaveLength(0);
  });

  it('should set the correct icons and translations for the deeplinks that are only available when the user has the correct role', async (): Promise<void> => {
    jest.spyOn(authorizationService, 'hasRole').mockReturnValue(of(true));
    component.ngOnInit();
    const config: QdShellConfig = await firstValueFrom(component.shellConfig$.pipe(skip(1)));
    expect(config).toBeTruthy();
    expect(config.navigation).toHaveLength(1);
    expect(config.navigation[0].icon).toBe('circleArrow');
    expect(config.navigation[0].i18n).toBe('i18n.navigation.matchmaking');
  });
});

describe('AppComponent comments', (): void => {
  let component: AppComponent;
  let fixture: ComponentFixture<AppComponent>;
  let routerEventsSubject: Subject<any>;
  let mockRegistrationCommentStore: Partial<jest.Mocked<RegistrationCommentStore>>;

  const createActivatedRouteWithRegistrationId = (registrationId: string | null): any => ({
    params: of({}),
    queryParams: of({}),
    url: of([]),
    snapshot: {
      paramMap: { get: (key: string): string | null => (key === 'registrationId' ? registrationId : null) },
    },
    firstChild: null,
  });

  const createActivatedRouteWithChild = (registrationId: string | null): any => ({
    params: of({}),
    queryParams: of({}),
    url: of([]),
    snapshot: {
      paramMap: { get: (): null => null },
    },
    firstChild: {
      snapshot: {
        paramMap: { get: (key: string): string | null => (key === 'registrationId' ? registrationId : null) },
      },
      firstChild: null,
    },
  });

  const setupCommentsTestBed = (activatedRoute: any, featureFlagEnabled: boolean = true, hasRole: boolean = true, hasUpdateRole: boolean = hasRole): void => {
    routerEventsSubject = new Subject();
    const viewModelSubject = new BehaviorSubject<ViewModel>({ comments: [] });
    mockRegistrationCommentStore = {
      loadComments: jest.fn(),
      createComment: jest.fn(),
      viewModel$: viewModelSubject.asObservable(),
    };

    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      imports: [AppComponent, StoreModule.forRoot({}), HttpClientTestingModule, TranslateModule.forRoot()],
      providers: [
        { provide: QdDialogAuthSessionEndService, useValue: fakeAuthSupportService },
        { provide: QdAuthenticationService, useValue: fakeAuthenticationService },
        {
          provide: QdAuthorizationService,
          useValue: {
            hasRole: jest.fn().mockImplementation((params: { operation: string }) => {
              if (params.operation === 'update') {
                return of(hasUpdateRole);
              }
              return of(hasRole);
            }),
            getPartnersMatchingRole: jest.fn().mockReturnValue(of([])),
          },
        },
        { provide: ServiceUrlsService, useValue: fakeServiceUrlService },
        { provide: QdConfigService, useValue: fakeConfigService },
        { provide: Router, useValue: { ...mockRouter, events: routerEventsSubject.asObservable() } },
        { provide: ActivatedRoute, useValue: activatedRoute },
        provideMockStore({
          initialState: {
            featureFlags: {
              PREZIUS_3_0: featureFlagEnabled,
            },
          },
        }),
      ],
      schemas: [NO_ERRORS_SCHEMA],
    })
      .overrideComponent(AppComponent, {
        set: {
          providers: [{ provide: RegistrationCommentStore, useValue: mockRegistrationCommentStore }],
        },
      })
      .compileComponents();
  };

  describe('setupCommentsSubscriptions', (): void => {
    it('should_setup_registration_id_tracking_when_feature_flag_and_role_are_enabled', (): void => {
      const activatedRoute = createActivatedRouteWithRegistrationId('test-id');
      setupCommentsTestBed(activatedRoute, true, true);

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();

      routerEventsSubject.next(new NavigationEnd(1, '/test', '/test'));

      expect(mockRegistrationCommentStore.loadComments).toHaveBeenCalledWith('test-id');
    });

    it('should_process_current_route_immediately_on_setup', (): void => {
      const activatedRoute = createActivatedRouteWithRegistrationId('refresh-id');
      setupCommentsTestBed(activatedRoute, true, true);

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();

      expect(mockRegistrationCommentStore.loadComments).toHaveBeenCalledWith('refresh-id');
      expect(component.registrationId()).toBe('refresh-id');
    });

    it('should_not_setup_tracking_when_feature_flag_PREZIUS_3_0_is_disabled', (): void => {
      const activatedRoute = createActivatedRouteWithRegistrationId('test-id');
      setupCommentsTestBed(activatedRoute, false, true);

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();

      routerEventsSubject.next(new NavigationEnd(1, '/test', '/test'));

      expect(mockRegistrationCommentStore.loadComments).not.toHaveBeenCalled();
    });

    it('should_not_setup_tracking_when_user_has_no_role', (): void => {
      const activatedRoute = createActivatedRouteWithRegistrationId('test-id');
      setupCommentsTestBed(activatedRoute, true, false);

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();

      routerEventsSubject.next(new NavigationEnd(1, '/test', '/test'));

      expect(mockRegistrationCommentStore.loadComments).not.toHaveBeenCalled();
    });
  });

  describe('extractRegistrationId', (): void => {
    it('should_extract_registration_id_from_route_params', (): void => {
      const activatedRoute = createActivatedRouteWithRegistrationId('my-registration-id');
      setupCommentsTestBed(activatedRoute);

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();

      routerEventsSubject.next(new NavigationEnd(1, '/registrations/my-registration-id', '/registrations/my-registration-id'));

      expect(component.registrationId()).toBe('my-registration-id');
    });

    it('should_extract_registration_id_from_child_route', (): void => {
      const activatedRoute = createActivatedRouteWithChild('child-registration-id');
      setupCommentsTestBed(activatedRoute);

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();

      routerEventsSubject.next(new NavigationEnd(1, '/registrations/child-registration-id', '/registrations/child-registration-id'));

      expect(component.registrationId()).toBe('child-registration-id');
    });

    it('should_return_null_when_no_registration_id_in_route', (): void => {
      const activatedRoute = createActivatedRouteWithRegistrationId(null);
      setupCommentsTestBed(activatedRoute);

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();

      routerEventsSubject.next(new NavigationEnd(1, '/other-page', '/other-page'));

      expect(component.registrationId()).toBeNull();
    });

    it('should_clear_comments_when_no_registration_id', (): void => {
      const activatedRoute = createActivatedRouteWithRegistrationId(null);
      setupCommentsTestBed(activatedRoute);

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();

      routerEventsSubject.next(new NavigationEnd(1, '/other-page', '/other-page'));

      expect(component.comments).toEqual([]);
      expect(mockRegistrationCommentStore.loadComments).not.toHaveBeenCalled();
    });
  });

  describe('setupViewModelSubscription', (): void => {
    const setupViewModelTestBed = (activatedRoute: any): BehaviorSubject<ViewModel> => {
      const viewModelSubject = new BehaviorSubject<ViewModel>({ comments: [] });
      routerEventsSubject = new Subject();
      mockRegistrationCommentStore = {
        loadComments: jest.fn(),
        createComment: jest.fn(),
        viewModel$: viewModelSubject.asObservable(),
      };

      TestBed.resetTestingModule();
      TestBed.configureTestingModule({
        imports: [AppComponent, StoreModule.forRoot({}), HttpClientTestingModule, TranslateModule.forRoot()],
        providers: [
          { provide: QdDialogAuthSessionEndService, useValue: fakeAuthSupportService },
          { provide: QdAuthenticationService, useValue: fakeAuthenticationService },
          {
            provide: QdAuthorizationService,
            useValue: {
              hasRole: jest.fn().mockReturnValue(of(true)),
              getPartnersMatchingRole: jest.fn().mockReturnValue(of([])),
            },
          },
          { provide: ServiceUrlsService, useValue: fakeServiceUrlService },
          { provide: QdConfigService, useValue: fakeConfigService },
          { provide: Router, useValue: { ...mockRouter, events: routerEventsSubject.asObservable() } },
          { provide: ActivatedRoute, useValue: activatedRoute },
          provideMockStore({
            initialState: {
              featureFlags: {
                PREZIUS_3_0: true,
              },
            },
          }),
        ],
        schemas: [NO_ERRORS_SCHEMA],
      })
        .overrideComponent(AppComponent, {
          set: {
            providers: [{ provide: RegistrationCommentStore, useValue: mockRegistrationCommentStore }],
          },
        })
        .compileComponents();

      return viewModelSubject;
    };

    it('should_map_registration_comment_dto_to_qd_comment_with_full_name', (): void => {
      const activatedRoute = createActivatedRouteWithRegistrationId('test-id');
      const viewModelSubject = setupViewModelTestBed(activatedRoute);

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();

      const comments: RegistrationCommentDto[] = [
        {
          id: 'comment-1',
          comment: 'Test comment',
          commentBy: { fullName: 'John Doe', preferredUsername: 'johndoe' },
          createdAt: '2026-07-01T10:00:00Z',
        },
      ];
      viewModelSubject.next({ comments });

      expect(component.comments).toHaveLength(1);
      expect(component.comments[0].author).toBe('John Doe');
      expect(component.comments[0].comment).toBe('Test comment');
      expect(component.comments[0].date).toEqual(new Date('2026-07-01T10:00:00Z'));
    });

    it('should_fallback_to_preferred_username_when_full_name_is_missing', (): void => {
      const activatedRoute = createActivatedRouteWithRegistrationId('test-id');
      const viewModelSubject = setupViewModelTestBed(activatedRoute);

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();

      const comments: RegistrationCommentDto[] = [
        {
          id: 'comment-1',
          comment: 'Test comment',
          commentBy: { preferredUsername: 'johndoe' },
          createdAt: '2026-07-01T10:00:00Z',
        },
      ];
      viewModelSubject.next({ comments });

      expect(component.comments[0].author).toBe('johndoe');
    });

    it('should_use_empty_string_when_comment_by_is_undefined', (): void => {
      const activatedRoute = createActivatedRouteWithRegistrationId('test-id');
      const viewModelSubject = setupViewModelTestBed(activatedRoute);

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();

      const comments: RegistrationCommentDto[] = [
        {
          id: 'comment-1',
          comment: 'Test comment',
          createdAt: '2026-07-01T10:00:00Z',
        },
      ];
      viewModelSubject.next({ comments });

      expect(component.comments[0].author).toBe('');
    });
  });

  describe('commentsConfig', (): void => {
    it('should_have_add_button_disabled_by_default', (): void => {
      const activatedRoute = createActivatedRouteWithRegistrationId(null);
      setupCommentsTestBed(activatedRoute, false, false);

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;

      expect(component.commentsConfig.addConfig!.addButton!.disabled).toBe(true);
    });

    it('should_enable_add_button_when_user_has_update_role', (): void => {
      const activatedRoute = createActivatedRouteWithRegistrationId(null);
      setupCommentsTestBed(activatedRoute, true, true, true);

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();

      expect(component.commentsConfig.addConfig!.addButton!.disabled).toBe(false);
    });

    it('should_keep_add_button_disabled_when_user_has_no_update_role', (): void => {
      const activatedRoute = createActivatedRouteWithRegistrationId(null);
      setupCommentsTestBed(activatedRoute, true, true, false);

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();

      expect(component.commentsConfig.addConfig!.addButton!.disabled).toBe(true);
    });

    it('should_call_createComment_on_store_when_confirmDialogHandler_is_invoked', (): void => {
      const activatedRoute = createActivatedRouteWithRegistrationId('my-reg-id');
      setupCommentsTestBed(activatedRoute);

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();

      routerEventsSubject.next(new NavigationEnd(1, '/registrations/my-reg-id', '/registrations/my-reg-id'));

      component.commentsConfig.addConfig!.confirmDialogHandler!({ author: 'Test', comment: 'My comment', date: new Date() });

      expect(mockRegistrationCommentStore.createComment).toHaveBeenCalledWith({ registrationId: 'my-reg-id', comment: 'My comment' });
    });

    it('should_have_correct_i18n_key_for_add_button', (): void => {
      const activatedRoute = createActivatedRouteWithRegistrationId(null);
      setupCommentsTestBed(activatedRoute);

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();

      expect(component.commentsConfig.addConfig!.addButton!.i18n).toBe('i18n.detailview.comments.add');
    });
  });

  describe('qd-comments visibility', (): void => {
    it('should_show_qd_comments_when_registrationId_is_set', fakeAsync((): void => {
      const activatedRoute = createActivatedRouteWithRegistrationId('some-id');
      setupCommentsTestBed(activatedRoute);
      TestBed.overrideComponent(AppComponent, {
        set: {
          imports: [AsyncPipe],
          providers: [{ provide: RegistrationCommentStore, useValue: mockRegistrationCommentStore }],
        },
      });

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;
      component.registrationId.set('some-id');
      fixture.detectChanges();
      tick();
      fixture.detectChanges();

      const commentsElement = fixture.debugElement.query(By.css('qd-comments'));
      expect(commentsElement).toBeTruthy();
    }));

    it('should_not_show_qd_comments_when_registrationId_is_not_set', fakeAsync((): void => {
      const activatedRoute = createActivatedRouteWithRegistrationId(null);
      setupCommentsTestBed(activatedRoute);
      TestBed.overrideComponent(AppComponent, {
        set: {
          imports: [AsyncPipe],
          providers: [{ provide: RegistrationCommentStore, useValue: mockRegistrationCommentStore }],
        },
      });

      fixture = TestBed.createComponent(AppComponent);
      component = fixture.componentInstance;
      component.registrationId.set(null);
      fixture.detectChanges();
      tick();
      fixture.detectChanges();

      const commentsElement = fixture.debugElement.query(By.css('qd-comments'));
      expect(commentsElement).toBeFalsy();
    }));
  });
});
