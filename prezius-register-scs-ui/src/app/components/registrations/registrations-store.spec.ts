import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting, TestRequest } from '@angular/common/http/testing';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { MarkAttributesService, TranslatedItemDto } from '../../modules/openapi';
import { QdFilterCategory } from '@quadrel-enterprise-ui/framework';
import { Router } from '@angular/router';
import { ToMarktypePipe } from '../../pipes/to-marktype.pipe';
import { ToTranslatedLicenceTypePipe } from '../../pipes/to-translated-licence-type.pipe';
import { provideHttpClient } from '@angular/common/http';
import { RegistrationsStore } from './registrations-store';

describe('RegistrationsStore', (): void => {
  let store: InstanceType<typeof RegistrationsStore>;
  let router: Router;
  let httpMock: HttpTestingController;
  let translateService: TranslateService;

  let fakeRouter: { navigate: jest.Mock };

  const mockFrameItems: TranslatedItemDto[] = [{ id: '9c96bc7b-c3af-4491-ba51-e667fdcc88a6', de: 'Rahmen', en: 'Frame', fr: 'Cadre', it: 'Cornice' }];
  const mockDescriptorItems: TranslatedItemDto[] = [{ id: '7c944af6-bfcb-4c6d-8c7d-7307a300bf82', de: 'Bezeichner', en: 'Descriptor', fr: 'Descripteur', it: 'Descrittore' }];

  const setupLanguage = (lang: string = 'fr'): void => {
    translateService.use(lang).subscribe();
  };

  beforeEach((): void => {
    fakeRouter = { navigate: jest.fn().mockResolvedValue(true) };

    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot()],
      providers: [{ provide: Router, useValue: fakeRouter }, provideHttpClient(), provideHttpClientTesting(), MarkAttributesService, ToMarktypePipe, ToTranslatedLicenceTypePipe],
      schemas: [NO_ERRORS_SCHEMA],
    });

    store = TestBed.inject(RegistrationsStore);
    httpMock = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    translateService = TestBed.inject(TranslateService);
  });

  describe('filters', () => {
    beforeEach(() => {
      const markFramesRequest: TestRequest = httpMock.expectOne({
        method: 'GET',
        url: '/ui-api/mark-frames',
      });
      const markDescriptorsRequest: TestRequest = httpMock.expectOne({
        method: 'GET',
        url: '/ui-api/mark-descriptors',
      });

      markFramesRequest.flush(mockFrameItems);
      markDescriptorsRequest.flush(mockDescriptorItems);
    });

    it('should populate frameId filter with markItems ', (): void => {
      setupLanguage('fr');

      const filterConfig = store.registrationsFilters();
      expect(filterConfig.categories.length).toBe(9);
      expect(filterConfig.categories[0].category).toBe('registeredOn');
      expect(filterConfig.categories[1].category).toBe('status');
      expect(filterConfig.categories[2].category).toBe('charactersCombination');
      expect(filterConfig.categories[3].category).toBe('numbersCombination');
      expect(filterConfig.categories[4].category).toBe('descriptorId');
      expect(filterConfig.categories[5].category).toBe('markAndLicenceTypes');
      expect(filterConfig.categories[6].category).toBe('frameId');
      expect(filterConfig.categories[7].category).toBe('registrationNumber');
      expect(filterConfig.categories[8].category).toBe('ownerId');

      const frameCategory: QdFilterCategory | undefined = filterConfig.categories.find((c: QdFilterCategory): boolean => c.category === 'frameId');
      expect(frameCategory).toBeTruthy();
      expect(frameCategory!.type).toBe('multiSelect');
      expect(frameCategory!.items.length).toBe(1);
      expect(frameCategory!.items[0].item).toBe('9c96bc7b-c3af-4491-ba51-e667fdcc88a6');
      expect(frameCategory!.items[0].i18n).toBe('Cadre');

      const descriptorCategory: QdFilterCategory | undefined = filterConfig.categories.find((c: QdFilterCategory): boolean => c.category === 'descriptorId');
      expect(descriptorCategory).toBeTruthy();
      expect(descriptorCategory!.type).toBe('multiSelect');
      expect(descriptorCategory!.items.length).toBe(1);
      expect(descriptorCategory!.items[0].item).toBe('7c944af6-bfcb-4c6d-8c7d-7307a300bf82');
      expect(descriptorCategory!.items[0].i18n).toBe('Descripteur');
    });

    it('should populate frameId/descriptor in filter for image search', (): void => {
      setupLanguage('fr');

      const filterConfig = store.imagesSearchFilters();
      expect(filterConfig.categories.length).toBe(9);
      expect(filterConfig.categories[0].category).toBe('registeredOn');
      expect(filterConfig.categories[1].category).toBe('status');
      expect(filterConfig.categories[2].category).toBe('charactersCombination');
      expect(filterConfig.categories[3].category).toBe('numbersCombination');
      expect(filterConfig.categories[4].category).toBe('descriptorId');
      expect(filterConfig.categories[5].category).toBe('markTypes');
      expect(filterConfig.categories[6].category).toBe('frameId');
      expect(filterConfig.categories[7].category).toBe('registrationNumber');
      expect(filterConfig.categories[8].category).toBe('ownerId');

      const frameCategory: QdFilterCategory | undefined = filterConfig.categories.find((c: QdFilterCategory): boolean => c.category === 'frameId');
      expect(frameCategory).toBeTruthy();
      expect(frameCategory!.type).toBe('multiSelect');
      expect(frameCategory!.items.length).toBe(1);
      expect(frameCategory!.items[0].item).toBe('9c96bc7b-c3af-4491-ba51-e667fdcc88a6');
      expect(frameCategory!.items[0].i18n).toBe('Cadre');

      const descriptorCategory: QdFilterCategory | undefined = filterConfig.categories.find((c: QdFilterCategory): boolean => c.category === 'descriptorId');
      expect(descriptorCategory).toBeTruthy();
      expect(descriptorCategory!.type).toBe('multiSelect');
      expect(descriptorCategory!.items.length).toBe(1);
      expect(descriptorCategory!.items[0].item).toBe('7c944af6-bfcb-4c6d-8c7d-7307a300bf82');
      expect(descriptorCategory!.items[0].i18n).toBe('Descripteur');

      const markTypesCategory: QdFilterCategory | undefined = filterConfig.categories.find((c: QdFilterCategory): boolean => c.category === 'markTypes');
      expect(markTypesCategory).toBeTruthy();
      expect(markTypesCategory!.items.length).toBe(5);
      expect(markTypesCategory!.items[0].item).toBe('RESPONSIBILITY_MARK');
      expect(markTypesCategory!.items[0].i18n).toBe('i18n.detailview.characteristics.markType.responsibilityMark');
      expect(markTypesCategory!.items[1].item).toBe('MELTERS_MARK');
      expect(markTypesCategory!.items[1].i18n).toBe('i18n.detailview.characteristics.markType.meltersMark');
      expect(markTypesCategory!.items[2].item).toBe('INDIVIDUAL_MELTERS_MARK');
      expect(markTypesCategory!.items[2].i18n).toBe('i18n.detailview.characteristics.markType.individualMeltersMark');
      expect(markTypesCategory!.items[3].item).toBe('ASSAYERS_MARK');
      expect(markTypesCategory!.items[3].i18n).toBe('i18n.detailview.characteristics.markType.assayersMark');
      expect(markTypesCategory!.items[4].item).toBe('COLLECTIVE_RESPONSIBILITY_MARK');
      expect(markTypesCategory!.items[4].i18n).toBe('i18n.detailview.characteristics.markType.collectiveResponsibilityMark');
    });

    it('should use translate.currentLang correctly', (): void => {
      setupLanguage('it');

      const filterConfig = store.registrationsFilters();
      const frameCategory = filterConfig.categories.find((c) => c.category === 'frameId');
      expect(frameCategory!.items[0].i18n).toBe('Cornice');
    });

    it('should not include the ownerId filter for bp registrations', () => {
      setupLanguage('fr');

      const filterConfig = store.bpRegistrationsFilters();
      const isCategoryOwnerIdPresent = filterConfig.categories.some((c) => c.category === 'ownerId');
      expect(isCategoryOwnerIdPresent).toBeFalsy();
    });

    it('should have a different uid for the registrations and bpRegistrations filters', () => {
      expect(store.registrationsFilters().uid).not.toEqual(store.bpRegistrationsFilters().uid);
    });

    it('should have uids corresponding to the table config', () => {
      expect(store.registrationsFilters().uid).toEqual(store.registrationsConfig().uid);
      expect(store.bpRegistrationsFilters().uid).toEqual(store.bpRegistrationsConfig().uid);
    });
  });

  describe('table configs', () => {
    it('should navigate to mark registration detail page when primaryAction handler is called with type MARK', () => {
      const navigationSpy = jest.spyOn(router, 'navigate');
      const mockRowData = {
        id: 'test123',
        type: 'MARK',
        subType: 'TestSubType',
        businessId: 'BusinessId123',
        businessPartnerName: 'Test Partner',
        registeredOn: '2023-01-01',
        status: 'ACTIVE',
      };
      const mockData = { rowData: mockRowData, index: 0 };

      store.registrationsConfig().primaryAction!.handler(mockData);

      expect(navigationSpy).toHaveBeenCalledWith(['views/mark-registrations/test123']);
    });
    it('should navigate to license registration detail page when primaryAction handler is called with type LICENSE', () => {
      const navigationSpy = jest.spyOn(router, 'navigate');
      const mockRowData = {
        id: 'test123',
        type: 'LICENCE',
        subType: 'TestSubType',
        businessId: 'BusinessId123',
        businessPartnerName: 'Test Partner',
        registeredOn: '2023-01-01',
        status: 'ACTIVE',
      };
      const mockData = { rowData: mockRowData, index: 0 };

      store.registrationsConfig().primaryAction!.handler(mockData);

      expect(navigationSpy).toHaveBeenCalledWith(['views/licence-registrations/test123']);
    });
  });
});
