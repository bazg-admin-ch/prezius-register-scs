import { LicenceRegistrationLoadingStatus, LicenceRegistrationStore, ViewModel } from './licence-registration.store';
import { GetLicenceRegistrationResponseDto, RegistrationService } from '../../modules/openapi';
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting, TestRequest } from '@angular/common/http/testing';
import { NEVER, Observable, of, Subject, take, throwError } from 'rxjs';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import { FeatureFlags } from '../../models/feature-flags.model';
import DoneCallback = jest.DoneCallback;

describe('LicenceRegistrationStore', () => {
  let storeUnderTest: LicenceRegistrationStore;
  let getLicenceRegistrationsService: Partial<jest.Mocked<RegistrationService>>;
  let authorizationService: { hasRoleForAllPartners: jest.Mock; getPartnersMatchingRole: jest.Mock };

  beforeEach(() => {
    getLicenceRegistrationsService = {
      getLicenceRegistration: jest.fn(),
      regenerateRegistrationPdfDocument: jest.fn(),
      deleteRegistration: jest.fn(),
    };
    authorizationService = {
      hasRoleForAllPartners: jest.fn().mockReturnValue(of(false)),
      getPartnersMatchingRole: jest.fn().mockReturnValue(of([])),
    };
    TestBed.configureTestingModule({
      providers: [
        LicenceRegistrationStore,
        {
          provide: RegistrationService,
          useValue: getLicenceRegistrationsService,
        },
        {
          provide: QdAuthorizationService,
          useValue: authorizationService,
        },
        provideMockStore({
          initialState: {
            featureFlags: {
              PREZIUS_3_0: false,
            } as FeatureFlags,
          },
        }),
      ],
    });
    storeUnderTest = TestBed.inject(LicenceRegistrationStore);
  });

  describe('loadLicenceRegistration', () => {
    it('should call get licence registration by id request', () => {
      getLicenceRegistrationsService.getLicenceRegistration.mockReturnValue(of({} as any));

      const testRegistrationId = 'testRegistrationId';
      storeUnderTest.loadLicenceRegistration(testRegistrationId);

      expect(getLicenceRegistrationsService.getLicenceRegistration).toHaveBeenCalledWith(testRegistrationId);
    });

    it('should update loading status to SUCCESS when request succeeds', (done) => {
      getLicenceRegistrationsService.getLicenceRegistration.mockReturnValue(of({} as any));

      storeUnderTest.loadLicenceRegistration('whateverId');

      storeUnderTest.state$.subscribe((state) => {
        expect(state.loadingStatus).toEqual(LicenceRegistrationLoadingStatus.SUCCESS);
        done();
      });
    });

    it('should update loading status to ERROR when request fails', (done) => {
      getLicenceRegistrationsService.getLicenceRegistration.mockReturnValue(throwError(() => new Error('we live in a simulation')));

      storeUnderTest.loadLicenceRegistration('whateverId');

      storeUnderTest.state$.subscribe((state) => {
        expect(state.loadingStatus).toEqual(LicenceRegistrationLoadingStatus.ERROR);
        done();
      });
    });

    it('should update registration details when request succeeds', (done) => {
      const mockedLicenceRegistrationDetails = {
        id: 'H*_*H',
        type: 'LICENCE',
      } as GetLicenceRegistrationResponseDto;
      getLicenceRegistrationsService.getLicenceRegistration.mockReturnValue(of(mockedLicenceRegistrationDetails as any));

      storeUnderTest.loadLicenceRegistration('H*_*H');

      storeUnderTest.state$.subscribe((state) => {
        expect(state.licenceRegistration).toStrictEqual(mockedLicenceRegistrationDetails);
        done();
      });
    });

    it('should call get licence registration by id request when retried after failure', (done) => {
      let index = 0;
      const expectedLoadingStatus = [
        LicenceRegistrationLoadingStatus.INITIAL,
        LicenceRegistrationLoadingStatus.IN_PROGRESS,
        LicenceRegistrationLoadingStatus.ERROR,
        LicenceRegistrationLoadingStatus.IN_PROGRESS,
        LicenceRegistrationLoadingStatus.SUCCESS,
      ];
      storeUnderTest.state$.subscribe((state) => {
        expect(state.loadingStatus).toEqual(expectedLoadingStatus[index++]);
        if (index == expectedLoadingStatus.length) {
          done();
        }
      });
      const testRegistrationId = 'testRegistrationId';

      getLicenceRegistrationsService.getLicenceRegistration.mockReturnValue(throwError(() => new Error('we live in a simulation')));
      storeUnderTest.loadLicenceRegistration(testRegistrationId);

      getLicenceRegistrationsService.getLicenceRegistration.mockReturnValue(of({} as any));
      storeUnderTest.loadLicenceRegistration(testRegistrationId);
    });
  });

  describe('viewModel$', () => {
    it('should emit data from state correctly', () => {
      const mockLicenceRegistration = {
        id: 'testRegistrationId',
        type: 'LICENCE',
        businessId: 'LIC4-41',
      } as GetLicenceRegistrationResponseDto;
      storeUnderTest.setState({
        loadingStatus: LicenceRegistrationLoadingStatus.SUCCESS,
        licenceRegistration: mockLicenceRegistration,
      });

      storeUnderTest.viewModel$.subscribe((vm) => {
        expect(vm.loadingStatus).toEqual(LicenceRegistrationLoadingStatus.SUCCESS);
        expect(vm.licenceRegistration).toStrictEqual(mockLicenceRegistration);
      });
    });
  });

  describe('licenceRegistration$', () => {
    it('should emit data from state correctly', () => {
      const mockLicenceRegistration = {
        id: 'testRegistrationId2',
        type: 'LICENCE',
        businessId: 'LIC4-41',
      } as GetLicenceRegistrationResponseDto;
      storeUnderTest.patchState({
        licenceRegistration: mockLicenceRegistration,
      });

      storeUnderTest.licenceRegistration$.subscribe((licenceRegistration) => {
        expect(licenceRegistration).toStrictEqual(mockLicenceRegistration);
      });
    });
  });

  describe('deleteLicenceRegistration', () => {
    it('should call delete registration by id request', () => {
      getLicenceRegistrationsService.deleteRegistration.mockReturnValue(of(undefined as any));
      getLicenceRegistrationsService.getLicenceRegistration.mockReturnValue(of({} as any));

      const testRegistrationId = 'testRegistrationId';
      storeUnderTest.deleteLicenceRegistration(testRegistrationId);

      expect(getLicenceRegistrationsService.deleteRegistration).toHaveBeenCalledWith(testRegistrationId);
    });

    describe('regenerateRegistrationPdfDocument', () => {
      it('should regenerate the registration PDF document by id', () => {
        getLicenceRegistrationsService.regenerateRegistrationPdfDocument.mockReturnValue(of(undefined as any));

        storeUnderTest.regenerateRegistrationPdfDocument('testRegistrationId');

        expect(getLicenceRegistrationsService.regenerateRegistrationPdfDocument).toHaveBeenCalledWith('testRegistrationId');
      });
    });

    it('should reload the licence registration after a successful delete', (done) => {
      getLicenceRegistrationsService.deleteRegistration.mockReturnValue(of(undefined as any));
      const reloadedLicenceRegistration = {
        id: 'testRegistrationId4',
        type: 'LICENCE',
      } as GetLicenceRegistrationResponseDto;
      getLicenceRegistrationsService.getLicenceRegistration.mockReturnValue(of(reloadedLicenceRegistration as any));

      storeUnderTest.deleteLicenceRegistration('testRegistrationId4');

      storeUnderTest.licenceRegistration$.subscribe((licenceRegistration) => {
        if (licenceRegistration) {
          expect(getLicenceRegistrationsService.getLicenceRegistration).toHaveBeenCalledWith('testRegistrationId4');
          expect(licenceRegistration).toStrictEqual(reloadedLicenceRegistration);
          done();
        }
      });
    });

    it('should not reload the licence registration when delete fails', () => {
      jest.spyOn(console, 'error').mockImplementation();
      getLicenceRegistrationsService.deleteRegistration.mockReturnValue(throwError(() => new Error('delete failed')));

      storeUnderTest.deleteLicenceRegistration('testRegistrationId5');

      expect(getLicenceRegistrationsService.getLicenceRegistration).not.toHaveBeenCalled();
    });
  });

  function configureStoreWithAuth(getPartnersMatchingRoleReturn: Observable<string[]>, hasRoleReturn: Observable<boolean> = of(false)): LicenceRegistrationStore {
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        LicenceRegistrationStore,
        { provide: RegistrationService, useValue: getLicenceRegistrationsService },
        {
          provide: QdAuthorizationService,
          useValue: { hasRoleForAllPartners: jest.fn().mockReturnValue(hasRoleReturn), getPartnersMatchingRole: jest.fn().mockReturnValue(getPartnersMatchingRoleReturn) },
        },
        provideMockStore({
          initialState: {
            featureFlags: {
              PREZIUS_3_0: false,
            } as FeatureFlags,
          },
        }),
      ],
    });
    return TestBed.inject(LicenceRegistrationStore);
  }

  describe('isOwner$', () => {
    it('should emit true when licence registration businessPartnerId matches user BP IDs', (done: DoneCallback) => {
      const store = configureStoreWithAuth(of(['bp-owner-id', 'bp-other-id']));
      store.patchState({ licenceRegistration: { businessPartnerId: 'bp-owner-id' } as GetLicenceRegistrationResponseDto });

      store.isOwner$.subscribe((isOwner: boolean) => {
        expect(isOwner).toBe(true);
        done();
      });
    });

    it('should emit false when licence registration businessPartnerId does not match user BP IDs', (done: DoneCallback) => {
      const store = configureStoreWithAuth(of(['bp-other-id']));
      store.patchState({ licenceRegistration: { businessPartnerId: 'bp-owner-id' } as GetLicenceRegistrationResponseDto });

      store.isOwner$.subscribe((isOwner: boolean) => {
        expect(isOwner).toBe(false);
        done();
      });
    });

    it('should emit false when the licence registration has no businessPartnerId', (done: DoneCallback) => {
      const store = configureStoreWithAuth(of(['bp-owner-id']));
      store.patchState({ licenceRegistration: {} as GetLicenceRegistrationResponseDto });

      store.isOwner$.subscribe((isOwner: boolean) => {
        expect(isOwner).toBe(false);
        done();
      });
    });

    it('should not permanently freeze at false when ownership resolves after the initial emission (race condition regression)', (done: DoneCallback) => {
      // This reproduces the reference-environment bug: getPartnersMatchingRole() (backed by the auth call)
      // can resolve after the store's other observables have already emitted once. isOwner$ must be part of
      // the reactive chain so it re-emits once ownership becomes known, instead of being frozen at the
      // startWith([]) fallback forever.
      const authSubject$ = new Subject<string[]>();
      const store = configureStoreWithAuth(authSubject$.asObservable());
      store.patchState({ licenceRegistration: { businessPartnerId: 'bp-owner-id' } as GetLicenceRegistrationResponseDto });

      const emittedValues: boolean[] = [];
      store.isOwner$.subscribe((isOwner: boolean) => {
        emittedValues.push(isOwner);
        if (emittedValues.length === 2) {
          expect(emittedValues).toEqual([false, true]);
          done();
        }
      });

      authSubject$.next(['bp-owner-id']);
    });

    it('should emit false when the auth service never emits (getPartnersMatchingRole pending)', (done: DoneCallback) => {
      const store = configureStoreWithAuth(NEVER);
      store.patchState({ licenceRegistration: { businessPartnerId: 'bp-owner-id' } as GetLicenceRegistrationResponseDto });

      store.isOwner$.subscribe((isOwner: boolean) => {
        expect(isOwner).toBe(false);
        done();
      });
    });
  });

  describe('hasUpdateRole$', () => {
    it('should emit true when the user has the deactivation role', (done: DoneCallback) => {
      const store = configureStoreWithAuth(of([]), of(true));

      store.hasUpdateRole$.subscribe((hasRole: boolean) => {
        expect(hasRole).toBe(true);
        done();
      });
    });

    it('should emit false when the user does not have the deactivation role', (done: DoneCallback) => {
      const store = configureStoreWithAuth(of([]), of(false));

      store.hasUpdateRole$.subscribe((hasRole: boolean) => {
        expect(hasRole).toBe(false);
        done();
      });
    });
  });

  describe('featureFlagRenewalsAndDeletionsEnabled$', () => {
    it('should reflect the FF_PREZIUS_3_0 feature flag state', (done: DoneCallback) => {
      storeUnderTest.featureFlagRenewalsAndDeletionsEnabled$.subscribe((enabled: boolean) => {
        expect(enabled).toBe(false);
        done();
      });
    });
  });

  describe('companion documents', (): void => {
    let mockStore: MockStore;

    beforeEach((): void => {
      mockStore = TestBed.inject(MockStore);
      mockStore.setState({ featureFlags: { DFEA_3318_BEGLEITDOKUMENTE: true, PREZIUS_3_0: true } });
    });

    it('should include the companion-document flag and exact update role in the view model', (done: DoneCallback): void => {
      const authorizedStore: LicenceRegistrationStore = configureStoreWithAuth(of([]), of(true));
      TestBed.inject(MockStore).setState({ featureFlags: { DFEA_3318_BEGLEITDOKUMENTE: true, PREZIUS_3_0: true } });

      authorizedStore.viewModel$.pipe(take(1)).subscribe((vm: ViewModel): void => {
        expect(vm.featureFlagCompanionDocumentsEnabled).toBe(true);
        expect(vm.featureFlagRenewalsAndDeletionsEnabled).toBe(true);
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
      storeUnderTest.featureFlagCompanionDocumentsEnabled$.subscribe((enabled: boolean): void => {
        values.push(enabled);
      });

      mockStore.setState({ featureFlags: { DFEA_3318_BEGLEITDOKUMENTE: false } });
      mockStore.setState({ featureFlags: { DFEA_3318_BEGLEITDOKUMENTE: true } });

      expect(values).toStrictEqual([true, false, true]);
    });

    it('should disable companion documents when DFEA_3318_BEGLEITDOKUMENTE is not loaded', (done: DoneCallback): void => {
      mockStore.setState({ featureFlags: {} });

      storeUnderTest.viewModel$.pipe(take(1)).subscribe((vm: ViewModel): void => {
        expect(vm.featureFlagCompanionDocumentsEnabled).toBe(false);
        done();
      });
    });
  });

  describe('PDF regeneration HTTP request', (): void => {
    let httpMock: HttpTestingController;

    beforeEach((): void => {
      TestBed.resetTestingModule();
      TestBed.configureTestingModule({
        providers: [
          provideHttpClient(),
          provideHttpClientTesting(),
          LicenceRegistrationStore,
          { provide: QdAuthorizationService, useValue: authorizationService },
          provideMockStore({ initialState: { featureFlags: { DFEA_3318_BEGLEITDOKUMENTE: true } } }),
        ],
      });
      storeUnderTest = TestBed.inject(LicenceRegistrationStore);
      httpMock = TestBed.inject(HttpTestingController);
    });

    afterEach((): void => {
      httpMock.verify();
    });

    it('should POST the PDF regeneration check to the registration endpoint', (): void => {
      const registrationId: string = '6577724d-f523-466a-9cda-d3c0c917cce1';

      storeUnderTest.regenerateRegistrationPdfDocument(registrationId);

      const request: TestRequest = httpMock.expectOne(`/ui-api/registrations/${registrationId}/pdf-documents`);
      expect(request.request.method).toBe('POST');
      expect(request.request.body).toBeNull();
      request.flush(null);
    });

    it('should POST the PDF regeneration check when DFEA_3318_BEGLEITDOKUMENTE is disabled', (): void => {
      const registrationId: string = '6577724d-f523-466a-9cda-d3c0c917cce1';
      TestBed.inject(MockStore).setState({ featureFlags: { DFEA_3318_BEGLEITDOKUMENTE: false } });

      storeUnderTest.regenerateRegistrationPdfDocument(registrationId);

      const request: TestRequest = httpMock.expectOne(`/ui-api/registrations/${registrationId}/pdf-documents`);
      expect(request.request.method).toBe('POST');
      request.flush(null);
    });
  });

  describe('viewModel$ ownership fields', () => {
    it('should include isOwner, hasUpdateRole and featureFlagRenewalsAndDeletionsEnabled', (done: DoneCallback) => {
      const store = configureStoreWithAuth(of(['bp-owner-id']), of(true));
      store.patchState({ licenceRegistration: { businessPartnerId: 'bp-owner-id' } as GetLicenceRegistrationResponseDto });

      store.viewModel$.subscribe((vm: ViewModel) => {
        expect(vm.isOwner).toBe(true);
        expect(vm.hasUpdateRole).toBe(true);
        expect(vm.featureFlagRenewalsAndDeletionsEnabled).toBe(false);
        done();
      });
    });
  });
});
