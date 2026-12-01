import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter, Router } from '@angular/router';
import { provideMockStore } from '@ngrx/store/testing';
import { StoreModule } from '@ngrx/store';
import { TranslateLoader, TranslateModule, TranslateService } from '@ngx-translate/core';
import { QdDialogService } from '@quadrel-enterprise-ui/framework';
import { BehaviorSubject, of, Subject } from 'rxjs';
import { MarkRegistrationComponent } from './mark-registration.component';
import { MarkRegistrationComponentStore, ViewModel } from './mark-registration.component.store';
import { GetMarkRegistrationResponseDto, MarkType, RegistrationActionDto, RegistrationActionKindDto } from '../../modules/openapi';
import { FakeTranslateLoader } from '../../test/fake-translate-loader';
import { ServiceUrlsService } from '../../services/service-urls.service';
import { EXTERNAL_NAVIGATOR } from '../../services/external-navigator';
import { MarkActionDialogComponent } from '../shared/mark-action-dialog/mark-action-dialog.component';
import { DeactivationDialogComponent } from '../shared/deactivation-dialog/deactivation-dialog.component';
import { LicenceInformationDialogComponent } from './licence-information-modal-component/licence-information-dialog.component';
import { LicenceType, RegistrationChangeType } from '../../modules/openapi';
import serviceUrlsResponse from '../../../../../prezius-register-scs-web/src/test/resources/rest-bodies/response/get-service-urls.json';

describe(MarkRegistrationComponent.name, () => {
  let fixture: ComponentFixture<MarkRegistrationComponent>;
  let component: MarkRegistrationComponent;
  let vm$: BehaviorSubject<ViewModel>;
  let details$: BehaviorSubject<GetMarkRegistrationResponseDto>;
  let closed$: Subject<boolean>;
  const store = { getMarkRegistrationDetails: jest.fn(), regenerateRegistrationPdfDocument: jest.fn(), deleteMarkRegistration: jest.fn() };
  const dialog = { open: jest.fn() };
  const navigate = jest.fn();
  const action = (kind: RegistrationActionKindDto): RegistrationActionDto => ({ kind, labelKey: 'server.label', targetRegistrationId: 'server-target' });

  beforeEach(async () => {
    jest.clearAllMocks();
    closed$ = new Subject<boolean>();
    dialog.open.mockReturnValue({ closed: closed$ });
    const data: GetMarkRegistrationResponseDto = { id: 'mark-id', markType: MarkType.IndividualMeltersMark, actions: [], changeLogs: [], markDescriptors: [], markFrames: [] };
    details$ = new BehaviorSubject(data);
    vm$ = new BehaviorSubject({
      data,
      translations: [],
      isOwner: false,
      featureFlagRenewalsAndDeletionsEnabled: false,
      featureFlagCompanionDocumentsEnabled: false,
      hasUpdateRole: false,
    });
    TestBed.configureTestingModule({
      imports: [MarkRegistrationComponent, StoreModule.forRoot({}), TranslateModule.forRoot({ loader: { provide: TranslateLoader, useClass: FakeTranslateLoader } })],
      providers: [
        provideRouter([]),
        provideMockStore({ initialState: { featureFlags: {} } }),
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: { paramMap: convertToParamMap({ registrationId: 'mark-id' }) },
            paramMap: of(convertToParamMap({ registrationId: 'mark-id' })),
            queryParamMap: of(convertToParamMap({})),
            url: of([]),
            queryParams: of({}),
            params: of({}),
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
    TestBed.overrideComponent(MarkRegistrationComponent, {
      remove: { providers: [MarkRegistrationComponentStore] },
      add: { providers: [{ provide: MarkRegistrationComponentStore, useValue: { ...store, viewModel$: vm$, markRegistrationDetails$: details$, headerFacetsInfos$: of({}) } }] },
    });
    await TestBed.compileComponents();
    fixture = TestBed.createComponent(MarkRegistrationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => jest.restoreAllMocks());

  it('should load details and render the real detail template', () => {
    expect(store.getMarkRegistrationDetails).toHaveBeenCalledWith({ markRegistrationId: 'mark-id' });
    expect(fixture.nativeElement.querySelector('[data-test-id="e2e-mark-registration-page"]')).not.toBeNull();
  });

  it('should render only server actions regardless of legacy flags, owner and type fields', () => {
    const vm = vm$.value;
    vm.data.actions = [action(RegistrationActionKindDto.RequestRenewal), action(RegistrationActionKindDto.RequestDeletion)];
    const config = component.resolveQdPageConfig(vm);
    expect(config.pageTypeConfig.customActions.map((item) => item.label.i18n)).toEqual(['server.label', 'server.label']);
  });

  it.each([{ actions: undefined }, { actions: [] }])('should not infer any actions from legacy eligibility fields when the server list is $actions', ({ actions }) => {
    const vm = vm$.value;
    vm.data.actions = actions;
    vm.isOwner = true;
    vm.hasUpdateRole = true;
    vm.featureFlagRenewalsAndDeletionsEnabled = true;
    vm.data.renewable = true;
    expect(component.resolveQdPageConfig(vm).pageTypeConfig.customActions).toEqual([]);
  });

  it.each([
    [RegistrationActionKindDto.RequestRenewal, 'RENEWAL', 'https://application.example/prezius-application'],
    [RegistrationActionKindDto.RequestRenewal, 'RENEWAL', 'https://application.example/prezius-application/'],
    [RegistrationActionKindDto.RequestRenewal, 'RENEWAL', 'https://application.example/prezius-application////'],
    [RegistrationActionKindDto.RequestDeletion, 'DELETION', 'https://application.example/prezius-application'],
    [RegistrationActionKindDto.RequestDeletion, 'DELETION', 'https://application.example/prezius-application/'],
    [RegistrationActionKindDto.RequestDeletion, 'DELETION', 'https://application.example/prezius-application////'],
  ] as const)('should navigate to the server target for %s (%s) with base URL %s', (kind, applicationType, baseUrl) => {
    jest.spyOn(TestBed.inject(ServiceUrlsService), 'getServiceUrls').mockReturnValue(of({ ...serviceUrlsResponse, preziusApplicationBaseUrl: baseUrl }));

    component.handleAction(action(kind), vm$.value);

    expect(navigate).toHaveBeenCalledWith(
      `https://application.example/prezius-application/views/create-application?applicationType=${applicationType}&subjectRegistrationId=server-target`,
    );
  });

  it('should execute the backend action through its page-menu handler', () => {
    const vm = vm$.value;
    vm.data.actions = [action(RegistrationActionKindDto.RequestRenewal)];

    component.resolveQdPageConfig(vm).pageTypeConfig.customActions[0].handler();

    expect(navigate).toHaveBeenCalledWith('https://application.example/views/create-application?applicationType=RENEWAL&subjectRegistrationId=server-target');
  });

  it('should add an eSHAB references header facet after the registration date when the registration has a publication deeplink', () => {
    const vm = vm$.value;
    vm.data.actions = [];
    vm.data.shabPublicationDeeplink = 'https://preview.epublication.ch/announcements/abc';

    const config = component.resolveQdPageConfig(vm);

    expect(config.pageTypeConfig.customActions).toEqual([]);
    expect(config.headerFacets.map((facet) => facet.name)).toEqual(['status', 'id', 'registeredAt', 'shabPublication']);
    expect(config.headerFacets[3].options).toEqual({ type: 'references' });
  });

  it('should not add an eSHAB header facet when the registration has no publication deeplink', () => {
    const vm = vm$.value;
    vm.data.shabPublicationDeeplink = undefined;

    expect(component.resolveQdPageConfig(vm).headerFacets.map((facet) => facet.name)).toEqual(['status', 'id', 'registeredAt']);
  });

  it('should export the localized PDF when the backend PDF action is selected', () => {
    const open = jest.spyOn(window, 'open').mockImplementation(() => null);
    details$.next({ ...details$.value, pdfDeepLink: { deepLinkDe: 'pdf-de', deepLinkFr: 'pdf-fr', deepLinkIt: 'pdf-it', deepLinkEn: 'pdf-en' } });
    TestBed.inject(TranslateService).use('fr');

    component.handleAction(action(RegistrationActionKindDto.ExportPdf), vm$.value);

    expect(open).toHaveBeenCalledWith('pdf-fr', '_blank');
  });

  it('should open the backend document-access URL when the retrieve action is selected', () => {
    const open = jest.spyOn(window, 'open').mockImplementation(() => null);
    vm$.value.data.registrationBusinessPartnerDocumentsDeeplink = 'https://documents.example/output/view/dossiergroup?groupId=M-1';

    component.handleAction(action(RegistrationActionKindDto.RetrieveDocuments), vm$.value);

    expect(open).toHaveBeenCalledWith('https://documents.example/output/view/dossiergroup?groupId=M-1', '_blank');
  });

  it('should not open a document window when the response has no document-access URL', () => {
    const open = jest.spyOn(window, 'open').mockImplementation(() => null);

    component.handleAction(action(RegistrationActionKindDto.RetrieveDocuments), vm$.value);

    expect(open).not.toHaveBeenCalled();
  });

  it.each(['https://input.example/prezius-input', 'https://input.example/prezius-input/', 'https://input.example/prezius-input////'])(
    'should manage documents at the server target with base URL %s',
    (baseUrl) => {
      const open = jest.spyOn(window, 'open').mockImplementation(() => null);
      jest.spyOn(TestBed.inject(ServiceUrlsService), 'getServiceUrls').mockReturnValue(of({ ...serviceUrlsResponse, preziusInputServiceBaseUrl: baseUrl }));

      component.handleAction(action(RegistrationActionKindDto.ManageDocuments), vm$.value);

      expect(open).toHaveBeenCalledWith('https://input.example/prezius-input/views/registration-inputs?correlationId=server-target&registrationType=MARK', '_self');
    },
  );

  it('should confirm the server licence-switch dialog and never delete the mark', () => {
    const router = jest.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    const switchAction = { ...action(RegistrationActionKindDto.SwitchToLicence), dialog: { titleKey: 'server.title', textKey: 'server.text', confirmLabelKey: 'server.confirm' } };
    component.handleAction(switchAction, vm$.value);
    expect(dialog.open).toHaveBeenCalledWith(
      MarkActionDialogComponent,
      expect.objectContaining({ data: expect.objectContaining({ infoTextI18n: 'server.text', confirmLabelI18n: 'server.confirm' }) }),
    );
    expect(router).not.toHaveBeenCalled();
    closed$.next(true);
    expect(router).toHaveBeenCalledWith(['views/licence-registrations/server-target']);
    expect(store.deleteMarkRegistration).not.toHaveBeenCalled();
  });

  it('should do nothing when the server dialog is canceled', () => {
    component.handleAction({ ...action(RegistrationActionKindDto.RequestDeletion), dialog: { titleKey: 'title', textKey: 'text', confirmLabelKey: 'confirm' } }, vm$.value);
    closed$.next(false);
    expect(navigate).not.toHaveBeenCalled();
    expect(store.deleteMarkRegistration).not.toHaveBeenCalled();
  });

  it.each([true, false])('should deactivate only when employee confirmation is %s', (confirmed) => {
    component.handleAction(action(RegistrationActionKindDto.Deactivate), vm$.value);
    expect(dialog.open).toHaveBeenCalledWith(DeactivationDialogComponent, expect.anything());
    expect(store.deleteMarkRegistration).not.toHaveBeenCalled();
    closed$.next(confirmed);
    expect(store.deleteMarkRegistration).toHaveBeenCalledTimes(confirmed ? 1 : 0);
    if (confirmed) expect(store.deleteMarkRegistration).toHaveBeenCalledWith({ markRegistrationId: 'mark-id' });
  });

  it('should keep attribute editing and reload the detail after saving', () => {
    component.handleAction(action(RegistrationActionKindDto.EditMarkAttributes), vm$.value);
    const config = dialog.open.mock.calls[0][1];
    config.data.onUpdated();
    expect(store.getMarkRegistrationDetails).toHaveBeenLastCalledWith({ markRegistrationId: 'mark-id' });
  });

  it('should use server-provided warning days without recalculating eligibility', () => {
    const warning = jest.spyOn(component, 'showExpiryWarningModal');
    fixture.destroy();
    details$.next({ ...details$.value, actions: [{ ...action(RegistrationActionKindDto.RequestRenewal), expiryWarningDays: 12 }] });
    fixture = TestBed.createComponent(MarkRegistrationComponent);
    const newWarning = jest.spyOn(fixture.componentInstance, 'showExpiryWarningModal');
    fixture.detectChanges();
    expect(newWarning).toHaveBeenCalledWith(12, 'server-target');
    warning.mockRestore();
  });

  it.each([true, false])('should navigate from the expiry warning only when confirmation is %s', (confirmed) => {
    component.showExpiryWarningModal(12, 'server-renewal-target');

    expect(navigate).not.toHaveBeenCalled();
    closed$.next(confirmed);
    expect(navigate).toHaveBeenCalledTimes(confirmed ? 1 : 0);
    if (confirmed)
      expect(navigate).toHaveBeenCalledWith('https://application.example/views/create-application?applicationType=RENEWAL&subjectRegistrationId=server-renewal-target');
  });

  it.each([
    ['de', 'pdf-de'],
    ['fr', 'pdf-fr'],
    ['it', 'pdf-it'],
    ['en', 'pdf-en'],
    ['es', 'pdf-en'],
  ])('should export the expected PDF for language %s', (language, expectedUrl) => {
    const open = jest.spyOn(window, 'open').mockImplementation(() => null);
    details$.next({ ...details$.value, pdfDeepLink: { deepLinkDe: 'pdf-de', deepLinkFr: 'pdf-fr', deepLinkIt: 'pdf-it', deepLinkEn: 'pdf-en' } });
    const translate = TestBed.inject(TranslateService);
    translate.use(language);
    component.exportPDF();
    expect(open).toHaveBeenCalledWith(expectedUrl, '_blank');
    open.mockRestore();
  });

  it('should map the owner contact details', () => {
    const vm = {
      ...vm$.value,
      data: {
        ...vm$.value.data,
        businessPartnerName: 'Owner',
        businessPartnerStreet: 'Street 1',
        businessPartnerCountry: 'CH',
        businessPartnerZipCode: '3000',
        businessPartnerCity: 'Bern',
        licenceRegistration: { id: 'linked-licence', businessId: 'L-1', licenceType: LicenceType.IndividualMeltersLicence },
      },
    };
    const contact = component.resolveContactCardData(vm);
    expect(contact.companyName).toBe('Owner');
    expect(contact.address).toEqual({ street: 'Street 1', countryCode: 'CH', postalCode: '3000', city: 'Bern' });
  });

  it('should map the linked licence table row', () => {
    const vm = { ...vm$.value, data: { ...vm$.value.data, licenceRegistration: { id: 'linked-licence', businessId: 'L-1', licenceType: LicenceType.IndividualMeltersLicence } } };
    expect(component.resolveLicenceTableData(vm)[0].id).toBe('L-1');
  });

  it('should open the linked-licence dialog with its registration', () => {
    const vm = { ...vm$.value, data: { ...vm$.value.data, licenceRegistration: { id: 'linked-licence', businessId: 'L-1', licenceType: LicenceType.IndividualMeltersLicence } } };
    component.resolveLicenceTableConfig(vm).primaryAction.handler({ index: 0 } as never);
    expect(dialog.open).toHaveBeenCalledWith(LicenceInformationDialogComponent, expect.objectContaining({ data: vm.data.licenceRegistration }));
  });

  it('should order history and preserve previous-owner details', () => {
    const vm = {
      ...vm$.value,
      data: {
        ...vm$.value.data,
        changeLogs: [
          { changeType: RegistrationChangeType.Registration, changedOn: '2026-01-01' },
          { changeType: RegistrationChangeType.Renewal, changedOn: '2026-11-01', oldBusinessPartnerName: 'Previous owner' },
        ],
      },
    };
    const rows = component.resolveHistoryTableData(vm);
    expect(rows).toHaveLength(2);
    expect(rows[0].date).toBe('2026-11-01');
    expect(rows[0].details).toBe('Previous owner');
  });

  it('should preserve localized characteristic descriptions', () => {
    TestBed.inject(TranslateService).use('de');
    const vm = {
      ...vm$.value,
      data: {
        ...vm$.value.data,
        markDescriptors: [{ translatedDescription: { descriptionDe: 'Baum', descriptionEn: 'Tree' } }],
        markFrames: [{ translatedDescription: { descriptionDe: 'Rund', descriptionEn: 'Round' } }],
      },
    };
    expect(component.resolveCharacteristicData(vm)).toBe('Baum');
  });

  it('should preserve localized frame descriptions', () => {
    TestBed.inject(TranslateService).use('de');
    const vm = { ...vm$.value, data: { ...vm$.value.data, markFrames: [{ translatedDescription: { descriptionDe: 'Rund', descriptionEn: 'Round' } }] } };
    expect(component.resolveFrameData(vm)).toBe('Rund');
  });
});
