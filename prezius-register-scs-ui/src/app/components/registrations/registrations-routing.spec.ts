import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { Component, DebugElement, NO_ERRORS_SCHEMA } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { NavigationEnd, Router, RouterOutlet, Routes, provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { Store, StoreModule } from '@ngrx/store';
import { TranslateModule } from '@ngx-translate/core';
import { QdAuthenticationService, QdAuthorizationService, QdConfigService } from '@quadrel-enterprise-ui/auth';
import {
  QdDialogAuthSessionEndService,
  QdFilterComponent,
  QdFilterService,
  QdFrameworkModule,
  QdPageTabsComponent,
  QdShellConfig,
  QdShellModule,
  qdBackToOverview,
} from '@quadrel-enterprise-ui/framework';
import { filter, firstValueFrom, of, take } from 'rxjs';
import { appEnvironment } from '../../../environments/environment';
import { MarkAttributesService, RegistrationImageService, RegistrationService } from '../../modules/openapi';
import { featureFlagsReceived } from '../../store/actions/feature-flag.action';
import { featureFlagsReducer } from '../../store/reducers/feature-flags.reducer';
import { fakeAuthSupportService, fakeAuthenticationService, fakeAuthorizationService, fakeConfigService } from '../../test/service-mocks';
import { RegistrationsComponent } from './registrations.component';

const overviewPath = '/registrations';
const backToOverview = qdBackToOverview(overviewPath);

@Component({
  standalone: true,
  template: '',
})
class RegistrationDetailRouteStub {}

@Component({
  standalone: true,
  imports: [QdShellModule],
  template: '<qd-shell [config]="shellConfig"></qd-shell>',
})
class ShellRouteHost {
  readonly shellConfig: QdShellConfig = {
    title: { i18n: 'test.title' },
    hasSearch: false,
    isInternal: true,
  };
}

@Component({
  standalone: true,
  imports: [RouterOutlet],
  template: '<router-outlet></router-outlet>',
})
class LayoutRouteHost {}

const routes: Routes = [
  {
    path: '',
    component: ShellRouteHost,
    children: [
      {
        path: '',
        component: LayoutRouteHost,
        children: [
          { path: 'registrations', component: RegistrationsComponent, data: { isHome: true, pageLevel: 'home' } },
          {
            path: 'views/mark-registrations/:registrationId',
            component: RegistrationDetailRouteStub,
            data: { previousHref: backToOverview, pageLevel: 'detail' },
          },
          {
            path: 'views/licence-registrations/:registrationId',
            component: RegistrationDetailRouteStub,
            data: { previousHref: backToOverview, pageLevel: 'detail' },
          },
        ],
      },
    ],
  },
];

async function stabilize(harness: RouterTestingHarness): Promise<void> {
  await harness.fixture.whenStable();
  harness.fixture.detectChanges();
  await harness.fixture.whenStable();
  harness.fixture.detectChanges();
}

function activeRoute(harness: RouterTestingHarness): DebugElement {
  const route = harness.routeDebugElement;
  if (!route) {
    throw new Error('No active route component');
  }
  return route;
}

function registrationsTable(harness: RouterTestingHarness): DebugElement {
  const table = activeRoute(harness).query(By.css('app-registrations-table'));
  if (!table) {
    throw new Error('Registrations table is not rendered');
  }
  return table;
}

function registrationsFilter(harness: RouterTestingHarness): QdFilterComponent {
  const filters = activeRoute(harness)
    .queryAll(By.directive(QdFilterComponent))
    .map((element) => element.componentInstance as QdFilterComponent);
  const filterComponent = filters.find((filter) => filter.filterId === 'all_registrations');
  if (!filterComponent) {
    throw new Error(`Registrations filter is not rendered. Available filters: ${filters.map((filter) => filter.filterId).join(', ')}`);
  }
  return filterComponent;
}

function expectSecondPageVisible(harness: RouterTestingHarness): void {
  const pageIndicator = registrationsTable(harness).query(By.css('qd-table-paginator .paginator-current-page'));
  if (!pageIndicator) {
    throw new Error('Registrations page indicator is not rendered');
  }
  expect(pageIndicator.nativeElement.textContent).toContain('11');
  expect(pageIndicator.nativeElement.textContent).toContain('20');
}

async function applyFilterAndAdvancePage(harness: RouterTestingHarness): Promise<void> {
  const filterComponent = registrationsFilter(harness);
  const filterService = TestBed.inject(QdFilterService);
  filterService.setFilterSelection(filterComponent.filterId, { status: ['ACTIVE'] });
  filterComponent.clickFilter();
  await stabilize(harness);

  const nextPageButton = registrationsTable(harness).query(By.css('qd-table-paginator button.forward'));
  if (!nextPageButton) {
    throw new Error('Registrations paginator is not rendered');
  }
  nextPageButton.nativeElement.click();
  await stabilize(harness);
}

async function returnToOverview(harness: RouterTestingHarness, router: Router): Promise<void> {
  const backButton = activeRoute(harness).query(By.css('button.back-link'));
  if (!backButton) {
    throw new Error('Overview back button is not rendered');
  }
  const overviewNavigation = firstValueFrom(
    router.events.pipe(
      filter((event): event is NavigationEnd => event instanceof NavigationEnd && event.urlAfterRedirects.startsWith(overviewPath)),
      take(1),
    ),
  );
  backButton.nativeElement.click();
  await overviewNavigation;
  await stabilize(harness);
}

async function restoreRegistrationState(harness: RouterTestingHarness, router: Router, store: Store, partnerTabEnabled: boolean): Promise<void> {
  const initialTabName = partnerTabEnabled ? 'bp-registrations' : 'mark-images';
  store.dispatch(
    featureFlagsReceived({
      featureFlags: {
        PREZIUS_TEST_FEATURE_FLAG: false,
        DFEA_4162_INBOX_AND_PRESET_FILTER: partnerTabEnabled,
        DFEA_3318_BEGLEITDOKUMENTE: false,
        PREZIUS_3_0: false,
      },
    }),
  );
  await harness.navigateByUrl(`${overviewPath}?tab=${initialTabName}`, ShellRouteHost);
  await stabilize(harness);

  const tabs = activeRoute(harness).query(By.directive(QdPageTabsComponent));
  if (!tabs) {
    throw new Error('Registrations tabs are not rendered');
  }
  const tabsComponent = tabs.componentInstance as QdPageTabsComponent;
  expect(tabsComponent.tabs.length).toBe(partnerTabEnabled ? 3 : 2);
  expect(tabsComponent.selected?.config.name).toBe(initialTabName);

  const registrationsTabHeader = activeRoute(harness).query(By.css(`[data-test-id="e2e-registrations-overview-tabs-header-${partnerTabEnabled ? 1 : 0}"]`));
  if (!registrationsTabHeader) {
    throw new Error('Registrations tab header is not rendered');
  }
  const tabNavigation = firstValueFrom(
    router.events.pipe(
      filter((event): event is NavigationEnd => event instanceof NavigationEnd && router.parseUrl(event.urlAfterRedirects).queryParams['tab'] === 'registrations'),
      take(1),
    ),
  );
  registrationsTabHeader.nativeElement.click();
  await tabNavigation;
  await stabilize(harness);
  expect(tabsComponent.selected?.config.name).toBe('registrations');

  await applyFilterAndAdvancePage(harness);
  const paramsBeforeLeaving = router.parseUrl(router.url).queryParams;
  expect(paramsBeforeLeaving['tab']).toBe('registrations');
  expect(paramsBeforeLeaving['all_registrations.filter']).toContain('ACTIVE');
  expect(paramsBeforeLeaving['all_registrations.page']).toBe('2');

  await router.navigateByUrl('/views/mark-registrations/registration-1');
  await stabilize(harness);
  await returnToOverview(harness, router);

  expect(router.parseUrl(router.url).queryParams).toMatchObject({
    tab: 'registrations',
    'all_registrations.filter': paramsBeforeLeaving['all_registrations.filter'],
    'all_registrations.page': '2',
  });
  const restoredTabs = activeRoute(harness).query(By.directive(QdPageTabsComponent));
  if (!restoredTabs) {
    throw new Error('Registrations tabs are not rendered after returning');
  }
  expect((restoredTabs.componentInstance as QdPageTabsComponent).selected?.config.name).toBe('registrations');
  expectSecondPageVisible(harness);
  const restoredFilter = registrationsFilter(harness);
  expect(await firstValueFrom(restoredFilter.getCurrentFilterUrlParameterString())).toContain('ACTIVE');
}

describe('Registrations router state', (): void => {
  jest.setTimeout(30000);

  let router: Router;
  let store: Store;
  let harness: RouterTestingHarness;

  beforeAll((): void => {
    if (typeof globalThis.structuredClone !== 'function') {
      globalThis.structuredClone = <T>(value: T): T => JSON.parse(JSON.stringify(value)) as T;
    }
  });

  beforeEach(async (): Promise<void> => {
    const registration = {
      id: 'registration-1',
      type: 'MARK',
      subType: 'RESPONSIBILITY_MARK',
      businessId: '250101-ABCD',
      businessPartnerName: 'Test partner',
      registeredOn: '2025-01-01',
      status: 'ACTIVE',
    };
    const registrationService = {
      searchRegistrations: jest.fn((_filter: string, _sort: string, page: number, size: number) =>
        of({
          content: [registration],
          pageNumber: page,
          pageSize: size,
          totalElements: 30,
        }),
      ),
    };

    await TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot(), StoreModule.forRoot({ featureFlags: featureFlagsReducer }), QdFrameworkModule.forRoot(appEnvironment)],
      providers: [
        provideRouter(routes),
        {
          provide: QdDialogAuthSessionEndService,
          useValue: fakeAuthSupportService,
        },
        {
          provide: QdAuthorizationService,
          useValue: {
            ...fakeAuthorizationService,
            getPartnersMatchingRole: jest.fn().mockReturnValue(of(['partner-1'])),
          },
        },
        { provide: QdAuthenticationService, useValue: fakeAuthenticationService },
        { provide: QdConfigService, useValue: fakeConfigService },
        {
          provide: MarkAttributesService,
          useValue: {
            getMarkFrames: jest.fn().mockReturnValue(of([])),
            getMarkDescriptors: jest.fn().mockReturnValue(of([])),
          },
        },
        {
          provide: RegistrationImageService,
          useValue: {
            searchMarkRegistrationImages: jest.fn().mockReturnValue(of({ totalHits: 0, items: [] })),
          },
        },
        { provide: RegistrationService, useValue: registrationService },
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    store = TestBed.inject(Store);
    router = TestBed.inject(Router);
    harness = await RouterTestingHarness.create();
  });

  it('restores the selected tab, filter, and page when returning from registration details', async (): Promise<void> => {
    await restoreRegistrationState(harness, router, store, true);
  });

  it('restores the selected tab, filter, and page when the business partner tab feature flag is disabled', async (): Promise<void> => {
    await restoreRegistrationState(harness, router, store, false);
  });
});
