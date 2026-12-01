import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RegistrationsComponent } from './registrations.component';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { NO_ERRORS_SCHEMA, Signal, signal } from '@angular/core';
import { BehaviorSubject, EMPTY, Observable, of } from 'rxjs';
import { filter, take } from 'rxjs/operators';
import { MarkAttributesService, GetMarkImageGalleryResponseDto, RegistrationImageService, TranslatedItemDto } from '../../modules/openapi';
import { By } from '@angular/platform-browser';
import { Router } from '@angular/router';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import { RegistrationsStore } from './registrations-store';
import { QdFilterConfigData, QdPageTabsComponent } from '@quadrel-enterprise-ui/framework';
import { FF_DFEA_4162 } from '../../store/selectors/feature-flags.selector';
import { fakeAuthorizationService } from '../../test/service-mocks';
import { AppState } from '../../store/reducers/app.reducer';
import { StoreModule } from '@ngrx/store';

describe('RegistrationsComponent', (): void => {
  let component: RegistrationsComponent;
  let fixture: ComponentFixture<RegistrationsComponent>;
  let translateService: TranslateService;
  let authorizationService: QdAuthorizationService;
  let store: MockStore;
  let router: { navigate: jest.Mock; events: Observable<never> };

  const mockFrameItems: TranslatedItemDto[] = [{ id: '9c96bc7b-c3af-4491-ba51-e667fdcc88a6', de: 'Rahmen', en: 'Frame', fr: 'Cadre', it: 'Cornice' }];
  const mockDescriptorItems: TranslatedItemDto[] = [{ id: '7c944af6-bfcb-4c6d-8c7d-7307a300bf82', de: 'Bezeichner', en: 'Descriptor', fr: 'Descripteur', it: 'Descrittore' }];
  const mockImages: GetMarkImageGalleryResponseDto = { totalHits: 1, items: [{ id: '7d744af6-bfcb-4c6d-8c7d-7307a300ca54', imageUrl: 'http://example.com/image1.jpg' }] };

  let mockFrameItemsSubject: BehaviorSubject<TranslatedItemDto[]>;
  let mockDescriptorItemsSubject: BehaviorSubject<TranslatedItemDto[]>;
  let mockImagesSubject: BehaviorSubject<GetMarkImageGalleryResponseDto>;
  let mockMarkRegistrationsImageService: { searchMarkRegistrationImages: jest.Mock };
  let mockRegistrationsStore: { loading: Signal<boolean>; imagesSearchFilters: Signal<QdFilterConfigData> };

  const setupLanguage = (lang: string = 'fr'): void => {
    jest.spyOn(translateService, 'getCurrentLang').mockReturnValue(lang);
  };

  const selectTab = (tabIndex: number): void => {
    const pageTabs = fixture.debugElement.query(By.directive(QdPageTabsComponent)).componentInstance as QdPageTabsComponent;
    pageTabs.selectedIndex = tabIndex;
    fixture.detectChanges();
  };

  beforeEach((): void => {
    router = { navigate: jest.fn().mockResolvedValue(true), events: EMPTY };
    mockFrameItemsSubject = new BehaviorSubject<TranslatedItemDto[]>(null);
    mockDescriptorItemsSubject = new BehaviorSubject<TranslatedItemDto[]>(null);
    mockImagesSubject = new BehaviorSubject<GetMarkImageGalleryResponseDto>(null);
    const mockMarkAttributesService = {
      getMarkFrames: jest.fn().mockReturnValue(mockFrameItemsSubject),
      getMarkDescriptors: jest.fn().mockReturnValue(mockDescriptorItemsSubject),
    };
    mockMarkRegistrationsImageService = {
      searchMarkRegistrationImages: jest.fn().mockReturnValue(mockImagesSubject),
    };
    mockRegistrationsStore = {
      loading: signal(true),
      imagesSearchFilters: signal({} as QdFilterConfigData),
    };

    TestBed.configureTestingModule({
      imports: [RegistrationsComponent, StoreModule.forRoot({}), HttpClientTestingModule, TranslateModule.forRoot()],
      providers: [
        provideMockStore({
          initialState: {
            featureFlags: {
              DFEA_4162_INBOX_AND_PRESET_FILTER: true,
            },
          } as AppState,
        }),
        { provide: Router, useValue: router },
        { provide: QdAuthorizationService, useValue: fakeAuthorizationService },
        { provide: MarkAttributesService, useValue: mockMarkAttributesService },
        { provide: RegistrationImageService, useValue: mockMarkRegistrationsImageService },
        { provide: RegistrationsStore, useValue: mockRegistrationsStore },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    });

    fixture = TestBed.createComponent(RegistrationsComponent);
    component = fixture.componentInstance;
    translateService = TestBed.inject(TranslateService);
    authorizationService = TestBed.inject(QdAuthorizationService);
    store = TestBed.inject(MockStore);

    fixture.detectChanges();
  });

  it("should show the bp's registrations tab if the user is an authorized bp", (done) => {
    jest.spyOn(authorizationService, 'getPartnersMatchingRole').mockReturnValue(of(['partner-id']));
    fixture = TestBed.createComponent(RegistrationsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();

    component.showBpRegistrationsTab$.pipe(filter(Boolean), take(1)).subscribe((showBpTab) => {
      expect(showBpTab).toBeTruthy();
      fixture.detectChanges();
      const tabHeaders = fixture.debugElement.queryAll(By.css('[data-test-id^="e2e-registrations-overview-tabs-header-"]'));
      expect(tabHeaders.length).toBe(3);
      done();
    });
  });

  it("should not show the bp's registrations tab if FF_DFEA_4162 is disabled even if the user is an authorized bp", (done) => {
    store.overrideSelector(FF_DFEA_4162, false);
    jest.spyOn(authorizationService, 'getPartnersMatchingRole').mockReturnValue(of(['partner-id']));
    fixture = TestBed.createComponent(RegistrationsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();

    component.showBpRegistrationsTab$.subscribe((showBpTab: boolean): void => {
      expect(showBpTab).toBeFalsy();
      fixture.detectChanges();
      const tabHeaders = fixture.debugElement.queryAll(By.css('[data-test-id^="e2e-registrations-overview-tabs-header-"]'));
      expect(tabHeaders.length).toBe(2);
      done();
    });
  });

  it('should display a spinner when filter data is not loaded', () => {
    selectTab(1);

    expect(fixture.debugElement.query(By.css('[data-test-id=e2e-mark-images-search-tab-filter-data-loading-spinner]'))).toBeTruthy();
  });

  it('should load images for marks', (done: jest.DoneCallback) => {
    setupLanguage('fr');
    mockFrameItemsSubject.next(mockFrameItems);
    mockDescriptorItemsSubject.next(mockDescriptorItems);
    mockImagesSubject.next(mockImages);
    component.markRegistrationImages$.pipe(filter((images) => images !== null)).subscribe((images): void => {
      expect(images.length).toBe(1);
      expect(images[0].id).toBe('7d744af6-bfcb-4c6d-8c7d-7307a300ca54');
      expect(images[0].imageUrl).toBe('http://example.com/image1.jpg');
    });
    component.totalHits$.pipe(filter((hits) => hits !== null)).subscribe((hits) => {
      expect(hits).toBe(1);
      done();
    });
  });

  it('should display two tabs', () => {
    store.refreshState();
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('[data-test-id=e2e-registrations-overview-tabs]'))).toBeTruthy();
    expect(fixture.debugElement.query(By.css('[data-test-id=e2e-registrations-section]'))).toBeFalsy();
  });

  it('should onImageClick navigate to mark registrations detail', () => {
    const navigationSpy = jest.spyOn(router, 'navigate');
    component.onImageClick('123');
    expect(navigationSpy).toHaveBeenCalledWith(['views/mark-registrations/123']);
  });

  it('should on filter call searchMarkRegistrationImages with correct parameters', () => {
    const uiApiMarkRegistrationsImagesGetSpy = jest.spyOn(mockMarkRegistrationsImageService, 'searchMarkRegistrationImages');
    component.filter({ category: 'status', items: ['ACTIVE', 'INACTIVE'] });
    expect(uiApiMarkRegistrationsImagesGetSpy).toHaveBeenCalledWith('{"category":"status","items":["ACTIVE","INACTIVE"]}', 250);
  });

  it('should show info banner when hits 0', () => {
    component.totalHits$.next(0);
    store.refreshState();
    fixture.detectChanges();
    selectTab(1);

    expect(fixture.debugElement.query(By.css('[data-test-id=e2e-info-banner]'))).toBeTruthy();
  });

  it('should show info banner when hits > 250', () => {
    component.totalHits$.next(251);
    store.refreshState();
    fixture.detectChanges();
    selectTab(1);

    expect(fixture.debugElement.query(By.css('[data-test-id=e2e-info-banner]'))).toBeTruthy();
  });

  it('should not show info banner when hits > 0 and hits  < = 250', () => {
    component.totalHits$.next(250);
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('[data-test-id=e2e-info-banner]'))).toBeFalsy();
  });

  describe('getEmkLink', (): void => {
    it('when getCurrentLang returns de, then return link for de', (): void => {
      jest.spyOn(translateService, 'getCurrentLang').mockReturnValue('de');

      expect(component.getEmkLink()).toBe('https://www.bazg.admin.ch/bazg/de/home/themen/edelmetallkontrolle.html');
    });

    it('when getCurrentLang returns it, then return link for it', (): void => {
      jest.spyOn(translateService, 'getCurrentLang').mockReturnValue('it');

      expect(component.getEmkLink()).toBe('https://www.bazg.admin.ch/bazg/it/home/themen/edelmetallkontrolle.html');
    });
  });
});
