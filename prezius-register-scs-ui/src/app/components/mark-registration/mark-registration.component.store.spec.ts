import { MarkRegistrationComponentStore, ViewModel } from './mark-registration.component.store';
import { TestBed } from '@angular/core/testing';
import { GetMarkRegistrationResponseDto, RegistrationService, LicenceType, MarkType, RegistrationChangeType, RegistrationStatus, RegistrationType } from '../../modules/openapi';
import { TranslateModule } from '@ngx-translate/core';
import { RouterTestingModule } from '@angular/router/testing';
import { HttpClientTestingModule, HttpTestingController, provideHttpClientTesting, TestRequest } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { ToTranslatedStatusPipe } from '../../pipes/to-translated-status.pipe';
import { ToMarktypePipe } from '../../pipes/to-marktype.pipe';
import { filter, Observable, of, NEVER, Subject, take, throwError } from 'rxjs';
import DoneCallback = jest.DoneCallback;
import { DatePipe } from '@angular/common';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { FeatureFlags } from '../../models/feature-flags.model';
import { Store } from '@ngrx/store';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';

describe('MyComponentStore', (): void => {
  let store: MarkRegistrationComponentStore;

  let getMarkRegistrationApiService: Partial<jest.Mocked<RegistrationService>> = {
    getMarkRegistration: jest.fn(),
    regenerateRegistrationPdfDocument: jest.fn(),
    deleteRegistration: jest.fn(),
  };

  describe('companion documents', (): void => {
    let mockStore: MockStore;
    let httpMock: HttpTestingController;

    beforeEach((): void => {
      TestBed.configureTestingModule({
        imports: [TranslateModule.forRoot()],
        providers: [
          provideHttpClient(),
          provideHttpClientTesting(),
          MarkRegistrationComponentStore,
          ToTranslatedStatusPipe,
          DatePipe,
          {
            provide: QdAuthorizationService,
            useValue: { hasRoleForAllPartners: jest.fn().mockReturnValue(of(true)), getPartnersMatchingRole: jest.fn().mockReturnValue(of([])) },
          },
          provideMockStore({ initialState: { featureFlags: { DFEA_3318_BEGLEITDOKUMENTE: true, PREZIUS_3_0: false } } }),
        ],
      });
      store = TestBed.inject(MarkRegistrationComponentStore);
      mockStore = TestBed.inject(MockStore);
      httpMock = TestBed.inject(HttpTestingController);
    });

    afterEach((): void => {
      httpMock.verify();
    });

    it('should include the companion-document flag and exact update role in the view model', (done: DoneCallback): void => {
      store.viewModel$
        .pipe(
          filter((vm: ViewModel): boolean => vm.hasUpdateRole === true),
          take(1),
        )
        .subscribe((vm: ViewModel): void => {
          expect(vm.featureFlagCompanionDocumentsEnabled).toBe(true);
          expect(vm.featureFlagRenewalsAndDeletionsEnabled).toBe(false);
          expect(vm.hasUpdateRole).toBe(true);
          expect(TestBed.inject(QdAuthorizationService).hasRoleForAllPartners).toHaveBeenCalledWith({
            system: 'prezius',
            resource: 'marklicence-registration',
            operation: 'update',
          });
          done();
        });
    });

    it('should reactively update the companion-document flag', (): void => {
      const values: boolean[] = [];
      store.featureFlagCompanionDocumentsEnabled$.subscribe((enabled: boolean): void => {
        values.push(enabled);
      });

      mockStore.setState({ featureFlags: { DFEA_3318_BEGLEITDOKUMENTE: false } });
      mockStore.setState({ featureFlags: { DFEA_3318_BEGLEITDOKUMENTE: true } });

      expect(values).toStrictEqual([true, false, true]);
    });

    it('should disable companion documents when DFEA_3318_BEGLEITDOKUMENTE is not loaded', (done: DoneCallback): void => {
      mockStore.setState({ featureFlags: {} });

      store.viewModel$.pipe(take(1)).subscribe((vm: ViewModel): void => {
        expect(vm.featureFlagCompanionDocumentsEnabled).toBe(false);
        done();
      });
    });

    it('should POST the PDF regeneration check to the registration endpoint', (): void => {
      const registrationId: string = '6577724d-f523-466a-9cda-d3c0c917cce1';

      store.regenerateRegistrationPdfDocument(registrationId);

      const request: TestRequest = httpMock.expectOne(`/ui-api/registrations/${registrationId}/pdf-documents`);
      expect(request.request.method).toBe('POST');
      expect(request.request.body).toBeNull();
      request.flush(null);
    });

    it('should POST the PDF regeneration check when DFEA_3318_BEGLEITDOKUMENTE is disabled', (): void => {
      const registrationId: string = '6577724d-f523-466a-9cda-d3c0c917cce1';
      mockStore.setState({ featureFlags: { DFEA_3318_BEGLEITDOKUMENTE: false } });

      store.regenerateRegistrationPdfDocument(registrationId);

      const request: TestRequest = httpMock.expectOne(`/ui-api/registrations/${registrationId}/pdf-documents`);
      expect(request.request.method).toBe('POST');
      request.flush(null);
    });
  });

  describe('feature flag loading', (): void => {
    let featureFlagSubject$: Subject<boolean>;

    beforeEach((): void => {
      featureFlagSubject$ = new Subject<boolean>();
      const mockGlobalStore = {
        select: jest.fn().mockReturnValue(featureFlagSubject$.asObservable()),
      };

      TestBed.configureTestingModule({
        imports: [HttpClientTestingModule, RouterTestingModule, TranslateModule.forRoot()],
        providers: [
          MarkRegistrationComponentStore,
          ToTranslatedStatusPipe,
          ToMarktypePipe,
          DatePipe,
          { provide: RegistrationService, useValue: getMarkRegistrationApiService },
          { provide: Store, useValue: mockGlobalStore },
          {
            provide: QdAuthorizationService,
            useValue: { hasRoleForAllPartners: jest.fn().mockReturnValue(of(false)), getPartnersMatchingRole: jest.fn().mockReturnValue(of([])) },
          },
        ],
      });
      store = TestBed.inject(MarkRegistrationComponentStore);
    });

    it('should emit null when global store emits undefined', (done: jest.DoneCallback): void => {
      store.featureFlagRenewalsAndDeletionsEnabled$.subscribe((value) => {
        expect(value).toBeNull();
        done();
      });
      featureFlagSubject$.next(undefined as unknown as boolean);
    });

    it('should emit true when global store emits true', (done: jest.DoneCallback): void => {
      store.featureFlagRenewalsAndDeletionsEnabled$.subscribe((value) => {
        expect(value).toBe(true);
        done();
      });
      featureFlagSubject$.next(true);
    });

    it('should emit false when global store emits false', (done: jest.DoneCallback): void => {
      store.featureFlagRenewalsAndDeletionsEnabled$.subscribe((value) => {
        expect(value).toBe(false);
        done();
      });
      featureFlagSubject$.next(false);
    });

    it('should reactively update when global store emits new values', (done: jest.DoneCallback): void => {
      const emittedValues: (boolean | null)[] = [];
      store.featureFlagRenewalsAndDeletionsEnabled$.subscribe((value) => {
        emittedValues.push(value);
        if (emittedValues.length === 2) {
          expect(emittedValues).toEqual([false, true]);
          done();
        }
      });
      featureFlagSubject$.next(false);
      featureFlagSubject$.next(true);
    });
  });

  describe('hasUpdateRole$', (): void => {
    it('should emit true when the authorization service grants the update role', (done: DoneCallback): void => {
      TestBed.configureTestingModule({
        imports: [HttpClientTestingModule, RouterTestingModule, TranslateModule.forRoot()],
        providers: [
          MarkRegistrationComponentStore,
          ToTranslatedStatusPipe,
          ToMarktypePipe,
          DatePipe,
          { provide: RegistrationService, useValue: getMarkRegistrationApiService },
          {
            provide: QdAuthorizationService,
            useValue: { hasRoleForAllPartners: jest.fn().mockReturnValue(of(true)), getPartnersMatchingRole: jest.fn().mockReturnValue(of([])) },
          },
          provideMockStore({ initialState: { featureFlags: {} } }),
        ],
      });
      store = TestBed.inject(MarkRegistrationComponentStore);
      store.hasUpdateRole$.subscribe((hasRole: boolean): void => {
        expect(hasRole).toBe(true);
        done();
      });
    });

    it('should emit false when the authorization service denies the update role', (done: DoneCallback): void => {
      TestBed.configureTestingModule({
        imports: [HttpClientTestingModule, RouterTestingModule, TranslateModule.forRoot()],
        providers: [
          MarkRegistrationComponentStore,
          ToTranslatedStatusPipe,
          ToMarktypePipe,
          DatePipe,
          { provide: RegistrationService, useValue: getMarkRegistrationApiService },
          {
            provide: QdAuthorizationService,
            useValue: { hasRoleForAllPartners: jest.fn().mockReturnValue(of(false)), getPartnersMatchingRole: jest.fn().mockReturnValue(of([])) },
          },
          provideMockStore({ initialState: { featureFlags: {} } }),
        ],
      });
      store = TestBed.inject(MarkRegistrationComponentStore);
      store.hasUpdateRole$.subscribe((hasRole: boolean): void => {
        expect(hasRole).toBe(false);
        done();
      });
    });
  });

  describe('mark registration data', (): void => {
    beforeEach((): void => {
      TestBed.configureTestingModule({
        imports: [HttpClientTestingModule, RouterTestingModule, TranslateModule.forRoot()],
        providers: [
          MarkRegistrationComponentStore,
          ToTranslatedStatusPipe,
          ToMarktypePipe,
          DatePipe,
          { provide: RegistrationService, useValue: getMarkRegistrationApiService },
          {
            provide: QdAuthorizationService,
            useValue: { hasRoleForAllPartners: jest.fn().mockReturnValue(of(false)), getPartnersMatchingRole: jest.fn().mockReturnValue(of(['bp-owner-id'])) },
          },
          provideMockStore({
            initialState: {
              featureFlags: {
                PREZIUS_TEST_FEATURE_FLAG: false,
                DFEA_4162_INBOX_AND_PRESET_FILTER: false,
                PREZIUS_3_0: true,
              } as FeatureFlags,
            },
          }),
        ],
      });
      store = TestBed.inject(MarkRegistrationComponentStore);
    });

    it('should call getMarkRegistration when it is called', (): void => {
      getMarkRegistrationApiService.getMarkRegistration.mockReturnValue(of());
      store.getMarkRegistrationDetails({ markRegistrationId: 'my-id' });
      expect(getMarkRegistrationApiService.getMarkRegistration).toHaveBeenCalled();
    });

    it('should regenerate the registration PDF document by id', (): void => {
      getMarkRegistrationApiService.regenerateRegistrationPdfDocument.mockReturnValue(of(undefined as any));

      store.regenerateRegistrationPdfDocument('my-id');

      expect(getMarkRegistrationApiService.regenerateRegistrationPdfDocument).toHaveBeenCalledWith('my-id');
    });

    it('should return the data of the mark registration', (done: jest.DoneCallback): void => {
      getMarkRegistrationApiService.getMarkRegistration?.('test', 'body');
      getMarkRegistrationApiService.getMarkRegistration?.mockReturnValue(of({ id: 'test', businessPartnerId: 'whatever' } as GetMarkRegistrationResponseDto) as any);
      store.getMarkRegistrationDetails({ markRegistrationId: 'test' });
      const savedData: Observable<ViewModel> = store.viewModel$;
      savedData.subscribe((viewModel: ViewModel): void => {
        expect(viewModel.data).toBeDefined();
        expect(viewModel.translations).toBeDefined();
        done();
      });
    });

    it('should call deleteRegistration when deleteMarkRegistration is called', (): void => {
      getMarkRegistrationApiService.deleteRegistration.mockReturnValue(of(undefined as any));
      getMarkRegistrationApiService.getMarkRegistration.mockReturnValue(of({} as any));

      store.deleteMarkRegistration({ markRegistrationId: 'my-id' });

      expect(getMarkRegistrationApiService.deleteRegistration).toHaveBeenCalledWith('my-id');
    });

    it('should reload the mark registration after a successful delete', (done: jest.DoneCallback): void => {
      getMarkRegistrationApiService.deleteRegistration.mockReturnValue(of(undefined as any));
      const reloadedMarkRegistration = { id: 'my-id', businessPartnerId: 'whatever' } as GetMarkRegistrationResponseDto;
      getMarkRegistrationApiService.getMarkRegistration.mockReturnValue(of(reloadedMarkRegistration) as any);

      store.deleteMarkRegistration({ markRegistrationId: 'my-id' });

      store.markRegistrationDetails$.subscribe((markRegistration): void => {
        if (markRegistration?.id) {
          expect(getMarkRegistrationApiService.getMarkRegistration).toHaveBeenCalledWith('my-id');
          expect(markRegistration).toStrictEqual(reloadedMarkRegistration);
          done();
        }
      });
    });

    it('should not reload the mark registration when delete fails', (): void => {
      jest.spyOn(console, 'error').mockImplementation();
      getMarkRegistrationApiService.deleteRegistration.mockReturnValue(throwError(() => new Error('delete failed')));
      getMarkRegistrationApiService.getMarkRegistration.mockClear();

      store.deleteMarkRegistration({ markRegistrationId: 'my-id' });

      expect(getMarkRegistrationApiService.getMarkRegistration).not.toHaveBeenCalled();
    });

    it('should set the new data', (done: DoneCallback): void => {
      store.updateMarkRegistrationDetails({
        id: 'my-test-id',
        type: RegistrationType.Mark,
        businessPartnerBusinessType: 'my-business-partner-type',
        businessPartnerName: 'my-business-partner-name',
        businessPartnerStreet: 'my-business-partner-street',
        businessPartnerCountry: 'my-business-partner-country',
        businessPartnerId: 'my-business-partner-id',
        businessPartnerZipCode: 'my-business-partner-zip-code',
        businessPartnerCity: 'my-business-partner-city',
        imageUrl: 'my-image-url',
        status: RegistrationStatus.Active,
        markType: MarkType.MeltersMark,
        businessId: 'my-business-id',
        charactersCombination: 'ABCDE',
        numbersCombination: '234567',
        markFrames: [
          {
            translatedDescription: {
              descriptionDe: '',
              descriptionFr: '',
              descriptionIt: '',
              descriptionEn: '',
            },
          },
        ],
        markDescriptors: [
          {
            translatedDescription: {
              descriptionDe: '',
              descriptionFr: '',
              descriptionIt: '',
              descriptionEn: '',
            },
          },
        ],
        registeredOn: '2014-09-17',
        licenceRegistration: {
          id: 'my-licence-id',
          businessId: 'my-business-id',
          businessPartnerName: 'my-business-partner-name',
          registrationDate: 'my-registration-date',
          licenceType: LicenceType.AdditionalLicenceForTradingInBanking,
        },
        changeLogs: [
          {
            changeType: RegistrationChangeType.BusinessPartnerChange,
            oldBusinessPartnerName: '',
            changedOn: '2024-12-14',
          },
        ],
      } as GetMarkRegistrationResponseDto);

      store.viewModel$.subscribe((data: ViewModel): void => {
        expect(data.data.id).toBeDefined();
        expect(data.data.id).toBe('my-test-id');
        expect(data.data.type).toBeDefined();
        expect(data.data.type).toBe(RegistrationType.Mark);
        expect(data.data.businessPartnerBusinessType).toBeDefined();
        expect(data.data.businessPartnerBusinessType).toBe('my-business-partner-type');
        expect(data.data.businessPartnerName).toBeDefined();
        expect(data.data.businessPartnerName).toBe('my-business-partner-name');
        expect(data.data.businessPartnerStreet).toBeDefined();
        expect(data.data.businessPartnerStreet).toBe('my-business-partner-street');
        expect(data.data.businessPartnerCountry).toBeDefined();
        expect(data.data.businessPartnerCountry).toBe('my-business-partner-country');
        expect(data.data.businessPartnerId).toBeDefined();
        expect(data.data.businessPartnerId).toBe('my-business-partner-id');
        expect(data.data.businessPartnerZipCode).toBeDefined();
        expect(data.data.businessPartnerZipCode).toBe('my-business-partner-zip-code');
        expect(data.data.businessPartnerCity).toBeDefined();
        expect(data.data.businessPartnerCity).toBe('my-business-partner-city');
        expect(data.data.imageUrl).toBeDefined();
        expect(data.data.imageUrl).toBe('my-image-url');
        expect(data.data.status).toBeDefined();
        expect(data.data.status).toBe(RegistrationStatus.Active);
        expect(data.data.markType).toBeDefined();
        expect(data.data.markType).toBe(MarkType.MeltersMark);
        expect(data.data.businessId).toBeDefined();
        expect(data.data.businessId).toBe('my-business-id');
        expect(data.data.charactersCombination).toBeDefined();
        expect(data.data.charactersCombination).toBe('ABCDE');
        expect(data.data.numbersCombination).toBeDefined();
        expect(data.data.numbersCombination).toBe('234567');
        expect(data.data.markFrames).toBeDefined();
        expect(data.data.markDescriptors).toBeDefined();
        expect(data.data.registeredOn).toBeDefined();
        expect(data.data.registeredOn).toBe('2014-09-17');
        expect(data.data.licenceRegistration).toBeDefined();
        expect(data.data.changeLogs).toBeDefined();
        done();
      });
    });
  });

  describe('isOwner$', (): void => {
    it('should emit true when registration businessPartnerId matches user BP IDs', (done: DoneCallback): void => {
      TestBed.configureTestingModule({
        imports: [HttpClientTestingModule, RouterTestingModule, TranslateModule.forRoot()],
        providers: [
          MarkRegistrationComponentStore,
          ToTranslatedStatusPipe,
          ToMarktypePipe,
          DatePipe,
          { provide: RegistrationService, useValue: getMarkRegistrationApiService },
          {
            provide: QdAuthorizationService,
            useValue: { hasRoleForAllPartners: jest.fn().mockReturnValue(of(false)), getPartnersMatchingRole: jest.fn().mockReturnValue(of(['bp-owner-id', 'bp-other-id'])) },
          },
          provideMockStore({
            initialState: {
              featureFlags: {
                PREZIUS_TEST_FEATURE_FLAG: false,
                DFEA_4162_INBOX_AND_PRESET_FILTER: false,
                PREZIUS_3_0: true,
              } as FeatureFlags,
            },
          }),
        ],
      });
      store = TestBed.inject(MarkRegistrationComponentStore);
      store.updateMarkRegistrationDetails({ businessPartnerId: 'bp-owner-id' } as GetMarkRegistrationResponseDto);
      store.isOwner$.subscribe((isOwner: boolean): void => {
        expect(isOwner).toBe(true);
        done();
      });
    });

    it('should emit false when registration businessPartnerId does not match user BP IDs', (done: DoneCallback): void => {
      TestBed.configureTestingModule({
        imports: [HttpClientTestingModule, RouterTestingModule, TranslateModule.forRoot()],
        providers: [
          MarkRegistrationComponentStore,
          ToTranslatedStatusPipe,
          ToMarktypePipe,
          DatePipe,
          { provide: RegistrationService, useValue: getMarkRegistrationApiService },
          {
            provide: QdAuthorizationService,
            useValue: { hasRoleForAllPartners: jest.fn().mockReturnValue(of(false)), getPartnersMatchingRole: jest.fn().mockReturnValue(of(['bp-other-id'])) },
          },
          provideMockStore({
            initialState: {
              featureFlags: {
                PREZIUS_TEST_FEATURE_FLAG: false,
                DFEA_4162_INBOX_AND_PRESET_FILTER: false,
                PREZIUS_3_0: true,
              } as FeatureFlags,
            },
          }),
        ],
      });
      store = TestBed.inject(MarkRegistrationComponentStore);
      store.updateMarkRegistrationDetails({ businessPartnerId: 'bp-owner-id' } as GetMarkRegistrationResponseDto);
      store.isOwner$.subscribe((isOwner: boolean): void => {
        expect(isOwner).toBe(false);
        done();
      });
    });

    it('should emit false when registration has no businessPartnerId', (done: DoneCallback): void => {
      TestBed.configureTestingModule({
        imports: [HttpClientTestingModule, RouterTestingModule, TranslateModule.forRoot()],
        providers: [
          MarkRegistrationComponentStore,
          ToTranslatedStatusPipe,
          ToMarktypePipe,
          DatePipe,
          { provide: RegistrationService, useValue: getMarkRegistrationApiService },
          {
            provide: QdAuthorizationService,
            useValue: { hasRoleForAllPartners: jest.fn().mockReturnValue(of(false)), getPartnersMatchingRole: jest.fn().mockReturnValue(of(['bp-owner-id'])) },
          },
          provideMockStore({
            initialState: {
              featureFlags: {
                PREZIUS_TEST_FEATURE_FLAG: false,
                DFEA_4162_INBOX_AND_PRESET_FILTER: false,
                PREZIUS_3_0: true,
              } as FeatureFlags,
            },
          }),
        ],
      });
      store = TestBed.inject(MarkRegistrationComponentStore);
      store.updateMarkRegistrationDetails({ businessPartnerId: undefined } as unknown as GetMarkRegistrationResponseDto);
      store.isOwner$.subscribe((isOwner: boolean): void => {
        expect(isOwner).toBe(false);
        done();
      });
    });

    it('should emit false when user is not authenticated (getPartnersMatchingRole never emits)', (done: DoneCallback): void => {
      TestBed.configureTestingModule({
        imports: [HttpClientTestingModule, RouterTestingModule, TranslateModule.forRoot()],
        providers: [
          MarkRegistrationComponentStore,
          ToTranslatedStatusPipe,
          ToMarktypePipe,
          DatePipe,
          { provide: RegistrationService, useValue: getMarkRegistrationApiService },
          { provide: QdAuthorizationService, useValue: { hasRoleForAllPartners: jest.fn().mockReturnValue(of(false)), getPartnersMatchingRole: jest.fn().mockReturnValue(NEVER) } },
          provideMockStore({
            initialState: {
              featureFlags: {
                PREZIUS_TEST_FEATURE_FLAG: false,
                DFEA_4162_INBOX_AND_PRESET_FILTER: false,
                PREZIUS_3_0: true,
              } as FeatureFlags,
            },
          }),
        ],
      });
      store = TestBed.inject(MarkRegistrationComponentStore);
      store.updateMarkRegistrationDetails({ businessPartnerId: 'bp-owner-id' } as GetMarkRegistrationResponseDto);
      store.isOwner$.subscribe((isOwner: boolean): void => {
        expect(isOwner).toBe(false);
        done();
      });
    });

    it('should still emit viewModel when user is not authenticated', (done: DoneCallback): void => {
      TestBed.configureTestingModule({
        imports: [HttpClientTestingModule, RouterTestingModule, TranslateModule.forRoot()],
        providers: [
          MarkRegistrationComponentStore,
          ToTranslatedStatusPipe,
          ToMarktypePipe,
          DatePipe,
          { provide: RegistrationService, useValue: getMarkRegistrationApiService },
          { provide: QdAuthorizationService, useValue: { hasRoleForAllPartners: jest.fn().mockReturnValue(of(false)), getPartnersMatchingRole: jest.fn().mockReturnValue(NEVER) } },
          provideMockStore({
            initialState: {
              featureFlags: {
                PREZIUS_TEST_FEATURE_FLAG: false,
                DFEA_4162_INBOX_AND_PRESET_FILTER: false,
                PREZIUS_3_0: true,
              } as FeatureFlags,
            },
          }),
        ],
      });
      store = TestBed.inject(MarkRegistrationComponentStore);
      store.updateMarkRegistrationDetails({ id: 'test-id', businessPartnerId: 'bp-owner-id' } as GetMarkRegistrationResponseDto);
      store.viewModel$.subscribe((vm: ViewModel): void => {
        expect(vm.data.id).toBe('test-id');
        expect(vm.isOwner).toBe(false);
        done();
      });
    });

    it('should update isOwner to true when auth service emits after initial startWith fallback', (done: DoneCallback): void => {
      const authSubject$ = new Subject<string[]>();
      TestBed.configureTestingModule({
        imports: [HttpClientTestingModule, RouterTestingModule, TranslateModule.forRoot()],
        providers: [
          MarkRegistrationComponentStore,
          ToTranslatedStatusPipe,
          ToMarktypePipe,
          DatePipe,
          { provide: RegistrationService, useValue: getMarkRegistrationApiService },
          {
            provide: QdAuthorizationService,
            useValue: { hasRoleForAllPartners: jest.fn().mockReturnValue(of(false)), getPartnersMatchingRole: jest.fn().mockReturnValue(authSubject$.asObservable()) },
          },
          provideMockStore({
            initialState: {
              featureFlags: {
                PREZIUS_TEST_FEATURE_FLAG: false,
                DFEA_4162_INBOX_AND_PRESET_FILTER: false,
                PREZIUS_3_0: true,
              } as FeatureFlags,
            },
          }),
        ],
      });
      store = TestBed.inject(MarkRegistrationComponentStore);
      store.updateMarkRegistrationDetails({ businessPartnerId: 'bp-owner-id' } as GetMarkRegistrationResponseDto);
      const emittedValues: boolean[] = [];
      store.isOwner$.subscribe((isOwner: boolean): void => {
        emittedValues.push(isOwner);
        if (emittedValues.length === 2) {
          expect(emittedValues).toEqual([false, true]);
          done();
        }
      });
      authSubject$.next(['bp-owner-id']);
    });
  });
});
