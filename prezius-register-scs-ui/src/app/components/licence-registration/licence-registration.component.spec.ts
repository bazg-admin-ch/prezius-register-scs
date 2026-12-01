import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter, Router } from '@angular/router';
import { provideMockStore } from '@ngrx/store/testing';
import { StoreModule } from '@ngrx/store';
import { TranslateLoader, TranslateModule, TranslateService } from '@ngx-translate/core';
import { QdDialogService } from '@quadrel-enterprise-ui/framework';
import { BehaviorSubject, of, Subject } from 'rxjs';
import { LicenceRegistrationComponent } from './licence-registration.component';
import { LicenceRegistrationStore, LicenceRegistrationLoadingStatus, ViewModel } from './licence-registration.store';
import { LicenceType, RegistrationActionKindDto } from '../../modules/openapi';
import { FakeTranslateLoader } from '../../test/fake-translate-loader';
import { ServiceUrlsService } from '../../services/service-urls.service';
import { EXTERNAL_NAVIGATOR } from '../../services/external-navigator';
import { DeactivationDialogComponent } from '../shared/deactivation-dialog/deactivation-dialog.component';
import { MarkInformationDialogComponent } from './mark-information-dialog/mark-information-dialog.component';
import { MarkActionDialogComponent } from '../shared/mark-action-dialog/mark-action-dialog.component';
import { MarkType, RegistrationChangeType } from '../../modules/openapi';
import serviceUrlsResponse from '../../../../../prezius-register-scs-web/src/test/resources/rest-bodies/response/get-service-urls.json';

describe(LicenceRegistrationComponent.name, () => {
  let fixture: ComponentFixture<LicenceRegistrationComponent>;
  let component: LicenceRegistrationComponent;
  let vm$: BehaviorSubject<ViewModel>;
  let closed$: Subject<boolean>;
  const store = { loadLicenceRegistration: jest.fn(), regenerateRegistrationPdfDocument: jest.fn(), deleteLicenceRegistration: jest.fn() };
  const dialog = { open: jest.fn() };
  const navigate = jest.fn();

  beforeEach(async () => {
    jest.clearAllMocks();
    closed$ = new Subject<boolean>();
    dialog.open.mockReturnValue({ closed: closed$ });
    vm$ = new BehaviorSubject({
      licenceRegistration: { id: 'licence-id', licenceType: LicenceType.IndividualMeltersLicence, actions: [], changeLogs: [], markRegistrations: [] },
      loadingStatus: LicenceRegistrationLoadingStatus.SUCCESS,
      isOwner: false,
      hasUpdateRole: false,
      featureFlagRenewalsAndDeletionsEnabled: false,
      featureFlagCompanionDocumentsEnabled: false,
    });
    TestBed.configureTestingModule({
      imports: [LicenceRegistrationComponent, StoreModule.forRoot({}), TranslateModule.forRoot({ loader: { provide: TranslateLoader, useClass: FakeTranslateLoader } })],
      providers: [
        provideRouter([]),
        provideMockStore({ initialState: { featureFlags: {} } }),
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: { paramMap: convertToParamMap({ registrationId: 'licence-id' }) },
            paramMap: of(convertToParamMap({ registrationId: 'licence-id' })),
            queryParamMap: of(convertToParamMap({})),
            url: of([]),
            params: of({}),
            queryParams: of({}),
            data: of({}),
          },
        },
        { provide: QdDialogService, useValue: dialog },
        { provide: EXTERNAL_NAVIGATOR, useValue: navigate },
        {
          provide: ServiceUrlsService,
          useValue: {
            getServiceUrls: () => of({ ...serviceUrlsResponse, preziusApplicationBaseUrl: 'https://application.example/', preziusInputServiceBaseUrl: 'https://input.example' }),
          },
        },
      ],
    });
    TestBed.overrideComponent(LicenceRegistrationComponent, {
      remove: { providers: [LicenceRegistrationStore] },
      add: {
        providers: [
          { provide: LicenceRegistrationStore, useValue: { ...store, viewModel$: vm$, licenceRegistration$: of(vm$.value.licenceRegistration), headerFacetsInfos$: of({}) } },
        ],
      },
    });
    await TestBed.compileComponents();
    fixture = TestBed.createComponent(LicenceRegistrationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => jest.restoreAllMocks());

  it('should load the licence and render its real template', () => {
    expect(store.loadLicenceRegistration).toHaveBeenCalledWith('licence-id');
    expect(fixture.nativeElement.querySelector('qd-page')).not.toBeNull();
  });

  it('should render exactly the server list without a default PDF action', () => {
    const vm = vm$.value;
    vm.licenceRegistration.actions = [{ kind: RegistrationActionKindDto.RequestRenewal, labelKey: 'server.label', targetRegistrationId: 'server-target' }];
    component.resolveQdPageConfig(vm).subscribe((config) => {
      expect(config.pageTypeConfig.customActions).toHaveLength(1);
      expect(config.pageTypeConfig.customActions[0].label.i18n).toBe('server.label');
    });
  });

  it.each([{ actions: undefined }, { actions: [] }])('should not infer actions from legacy actor and flag fields when the server list is $actions', ({ actions }) => {
    const vm = vm$.value;
    vm.licenceRegistration.actions = actions;
    vm.isOwner = true;
    vm.hasUpdateRole = true;
    vm.featureFlagRenewalsAndDeletionsEnabled = true;
    component.resolveQdPageConfig(vm).subscribe((config) => expect(config.pageTypeConfig.customActions).toEqual([]));
  });

  it.each([
    [RegistrationActionKindDto.RequestRenewal, 'RENEWAL', 'https://application.example/prezius-application'],
    [RegistrationActionKindDto.RequestRenewal, 'RENEWAL', 'https://application.example/prezius-application/'],
    [RegistrationActionKindDto.RequestRenewal, 'RENEWAL', 'https://application.example/prezius-application////'],
    [RegistrationActionKindDto.RequestDeletion, 'DELETION', 'https://application.example/prezius-application'],
    [RegistrationActionKindDto.RequestDeletion, 'DELETION', 'https://application.example/prezius-application/'],
    [RegistrationActionKindDto.RequestDeletion, 'DELETION', 'https://application.example/prezius-application////'],
  ] as const)('should use the server target for %s (%s) with base URL %s', (kind, applicationType, baseUrl) => {
    jest.spyOn(TestBed.inject(ServiceUrlsService), 'getServiceUrls').mockReturnValue(of({ ...serviceUrlsResponse, preziusApplicationBaseUrl: baseUrl }));

    component.handleAction({ kind, labelKey: 'label', targetRegistrationId: 'server-target' }, vm$.value.licenceRegistration, 'Licence');

    expect(navigate).toHaveBeenCalledWith(
      `https://application.example/prezius-application/views/create-application?applicationType=${applicationType}&subjectRegistrationId=server-target`,
    );
  });

  it('should execute the backend action through its page-menu handler', () => {
    const vm = vm$.value;
    vm.licenceRegistration.actions = [{ kind: RegistrationActionKindDto.RequestRenewal, labelKey: 'server.label', targetRegistrationId: 'server-target' }];

    component.resolveQdPageConfig(vm).subscribe((config) => config.pageTypeConfig.customActions[0].handler());

    expect(navigate).toHaveBeenCalledWith('https://application.example/views/create-application?applicationType=RENEWAL&subjectRegistrationId=server-target');
  });

  it('should add an eSHAB references header facet after the registration date when the registration has a publication deeplink', (done) => {
    const vm = vm$.value;
    vm.licenceRegistration.actions = [];
    vm.licenceRegistration.shabPublicationDeeplink = 'https://preview.epublication.ch/announcements/abc';

    component.resolveQdPageConfig(vm).subscribe((config) => {
      expect(config.pageTypeConfig.customActions).toEqual([]);
      expect(config.headerFacets.map((facet) => facet.name)).toEqual(['status', 'id', 'registeredAt', 'shabPublication']);
      expect(config.headerFacets[3].options).toEqual({ type: 'references' });
      done();
    });
  });

  it('should not add an eSHAB header facet when the registration has no publication deeplink', (done) => {
    const vm = vm$.value;
    vm.licenceRegistration.shabPublicationDeeplink = undefined;

    component.resolveQdPageConfig(vm).subscribe((config) => {
      expect(config.headerFacets.map((facet) => facet.name)).toEqual(['status', 'id', 'registeredAt']);
      done();
    });
  });

  it('should export the localized PDF when the backend PDF action is selected', () => {
    const open = jest.spyOn(window, 'open').mockImplementation(() => null);
    vm$.value.licenceRegistration.pdfDeepLink = { deepLinkDe: 'pdf-de', deepLinkFr: 'pdf-fr', deepLinkIt: 'pdf-it', deepLinkEn: 'pdf-en' };
    TestBed.inject(TranslateService).use('fr');

    component.handleAction({ kind: RegistrationActionKindDto.ExportPdf, labelKey: 'pdf', targetRegistrationId: 'licence-id' }, vm$.value.licenceRegistration, 'Licence');

    expect(open).toHaveBeenCalledWith('pdf-fr', '_blank');
  });

  it('should open the backend document-access URL when the retrieve action is selected', () => {
    const open = jest.spyOn(window, 'open').mockImplementation(() => null);
    vm$.value.licenceRegistration.registrationBusinessPartnerDocumentsDeeplink = 'https://documents.example/output/view/dossiergroup?groupId=L-1';

    component.handleAction(
      { kind: RegistrationActionKindDto.RetrieveDocuments, labelKey: 'documents', targetRegistrationId: 'licence-id' },
      vm$.value.licenceRegistration,
      'Licence',
    );

    expect(open).toHaveBeenCalledWith('https://documents.example/output/view/dossiergroup?groupId=L-1', '_blank');
  });

  it('should not open a document window when the response has no document-access URL', () => {
    const open = jest.spyOn(window, 'open').mockImplementation(() => null);

    component.handleAction(
      { kind: RegistrationActionKindDto.RetrieveDocuments, labelKey: 'documents', targetRegistrationId: 'licence-id' },
      vm$.value.licenceRegistration,
      'Licence',
    );

    expect(open).not.toHaveBeenCalled();
  });

  it.each(['https://input.example/prezius-input', 'https://input.example/prezius-input/', 'https://input.example/prezius-input////'])(
    'should manage documents at the server target with base URL %s',
    (baseUrl) => {
      const open = jest.spyOn(window, 'open').mockImplementation(() => null);
      jest.spyOn(TestBed.inject(ServiceUrlsService), 'getServiceUrls').mockReturnValue(of({ ...serviceUrlsResponse, preziusInputServiceBaseUrl: baseUrl }));

      component.handleAction(
        { kind: RegistrationActionKindDto.ManageDocuments, labelKey: 'manage', targetRegistrationId: 'server-target' },
        vm$.value.licenceRegistration,
        'Licence',
      );

      expect(open).toHaveBeenCalledWith('https://input.example/prezius-input/views/registration-inputs?correlationId=server-target&registrationType=LICENCE', '_self');
    },
  );

  it('should navigate to the licence target explicitly supplied by the backend', () => {
    const router = jest.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);

    component.handleAction(
      { kind: RegistrationActionKindDto.SwitchToLicence, labelKey: 'switch', targetRegistrationId: 'server-licence' },
      vm$.value.licenceRegistration,
      'Licence',
    );

    expect(router).toHaveBeenCalledWith(['views/licence-registrations/server-licence']);
    expect(store.deleteLicenceRegistration).not.toHaveBeenCalled();
  });

  it.each([true, false])('should execute a server-dialog action only when confirmation is %s', (confirmed) => {
    const action = {
      kind: RegistrationActionKindDto.RequestDeletion,
      labelKey: 'deletion',
      targetRegistrationId: 'server-target',
      dialog: { titleKey: 'server.title', textKey: 'server.text', secondTextKey: 'server.secondText', confirmLabelKey: 'server.confirm' },
    };

    component.handleAction(action, vm$.value.licenceRegistration, 'Licence');

    expect(dialog.open).toHaveBeenCalledWith(
      MarkActionDialogComponent,
      expect.objectContaining({
        title: { i18n: 'server.title' },
        data: { infoTextI18n: 'server.text', infoTextI18n2: 'server.secondText', confirmLabelI18n: 'server.confirm' },
      }),
    );
    expect(navigate).not.toHaveBeenCalled();
    closed$.next(confirmed);
    expect(navigate).toHaveBeenCalledTimes(confirmed ? 1 : 0);
    if (confirmed) expect(navigate).toHaveBeenCalledWith('https://application.example/views/create-application?applicationType=DELETION&subjectRegistrationId=server-target');
    expect(store.deleteLicenceRegistration).not.toHaveBeenCalled();
  });

  it.each([true, false])('should deactivate only when confirmation is %s', (confirmed) => {
    component.handleAction({ kind: RegistrationActionKindDto.Deactivate, labelKey: 'label', targetRegistrationId: 'licence-id' }, vm$.value.licenceRegistration, 'Licence');
    expect(dialog.open).toHaveBeenCalledWith(DeactivationDialogComponent, expect.anything());
    expect(store.deleteLicenceRegistration).not.toHaveBeenCalled();
    closed$.next(confirmed);
    expect(store.deleteLicenceRegistration).toHaveBeenCalledTimes(confirmed ? 1 : 0);
  });

  it('should preserve the retry interaction with the scoped store', () => {
    vm$.next({ ...vm$.value, loadingStatus: LicenceRegistrationLoadingStatus.ERROR });
    fixture.detectChanges();
    fixture.nativeElement.querySelector('[data-test-id="e2e-licence-registration-loading-retry-button"]').click();
    expect(store.loadLicenceRegistration).toHaveBeenLastCalledWith('licence-id');
  });

  it.each([LicenceRegistrationLoadingStatus.INITIAL, LicenceRegistrationLoadingStatus.IN_PROGRESS])('should show the spinner for loading status %s', (loadingStatus) => {
    vm$.next({ ...vm$.value, loadingStatus });
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('qd-spinner')).not.toBeNull();
    expect(fixture.nativeElement.querySelector('qd-page')).toBeNull();
  });

  it.each([
    ['de', 'pdf-de'],
    ['fr', 'pdf-fr'],
    ['it', 'pdf-it'],
    ['en', 'pdf-en'],
    ['es', 'pdf-en'],
  ])('should export the expected PDF for language %s', (language, expectedUrl) => {
    const open = jest.spyOn(window, 'open').mockImplementation(() => null);
    vm$.value.licenceRegistration.pdfDeepLink = { deepLinkDe: 'pdf-de', deepLinkFr: 'pdf-fr', deepLinkIt: 'pdf-it', deepLinkEn: 'pdf-en' };
    const translate = TestBed.inject(TranslateService);
    translate.use(language);
    component.exportPDF();
    expect(open).toHaveBeenCalledWith(expectedUrl, '_blank');
    open.mockRestore();
  });

  it('should map owner contact details', () => {
    const contact = component.resolveContactCardData({
      businessPartnerName: 'Owner',
      businessPartnerStreet: 'Street 1',
      businessPartnerCountry: 'CH',
      businessPartnerZipCode: '3000',
      businessPartnerCity: 'Bern',
    });
    expect(contact.companyName).toBe('Owner');
    expect(contact.address).toEqual({ street: 'Street 1', countryCode: 'CH', postalCode: '3000', city: 'Bern' });
  });

  it('should map the contained-mark table row', () => {
    const marks = [{ id: 'contained-mark', businessId: 'M-1', markType: MarkType.IndividualMeltersMark }];
    component.resolveMarksTableData(marks).subscribe((rows) => expect(rows[0].id).toBe('M-1'));
  });

  it('should open the contained-mark dialog with its registration', () => {
    const marks = [{ id: 'contained-mark', businessId: 'M-1', markType: MarkType.IndividualMeltersMark }];
    component.resolveMarksTableConfig(marks).primaryAction.handler({ index: 0 } as never);
    expect(dialog.open).toHaveBeenCalledWith(MarkInformationDialogComponent, expect.objectContaining({ data: marks[0] }));
  });

  it('should map and order the history with dates and previous owners', () => {
    component
      .resolveHistoryTableData([
        { changeType: RegistrationChangeType.Renewal, changedOn: '2026-11-01', oldBusinessPartnerName: 'Previous owner' },
        { changeType: RegistrationChangeType.Registration, changedOn: '2026-01-01' },
      ])
      .subscribe((rows) => {
        expect(rows).toHaveLength(2);
        expect(rows[0].details).toBe('Previous owner');
        expect(rows[0].date).toBe('01.11.2026');
      });
  });
});
