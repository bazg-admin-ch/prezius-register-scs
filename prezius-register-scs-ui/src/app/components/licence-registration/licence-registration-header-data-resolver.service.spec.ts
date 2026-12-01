import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { GetLicenceRegistrationResponseDto } from '../../modules/openapi';
import { provideMockStore } from '@ngrx/store/testing';
import { LicenceRegistrationStore } from './licence-registration.store';
import { HeaderFacetsInfos, LicenceRegistrationHeaderDataResolverService } from './licence-registration-header-data-resolver.service';
import { TranslateLoader, TranslateModule } from '@ngx-translate/core';
import { ToTranslatedStatusPipe } from '../../pipes/to-translated-status.pipe';
import { DatePipe } from '@angular/common';
import { FakeTranslateLoader } from '../../test/fake-translate-loader';

describe('LicenceRegistration Resolver Test', (): void => {
  const mockData: GetLicenceRegistrationResponseDto = {
    businessId: 'lizencini-idiini',
    registeredOn: '2020-11-22',
    status: 'ACTIVE',
  } as GetLicenceRegistrationResponseDto;

  let resolver: LicenceRegistrationHeaderDataResolverService;
  let storeMock: Partial<jest.Mocked<LicenceRegistrationStore>> = {
    licenceRegistration$: of(mockData),
    select: jest.fn(),
  };

  beforeEach((): void => {
    TestBed.configureTestingModule({
      imports: [
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: FakeTranslateLoader },
        }),
      ],
      providers: [
        provideMockStore(),
        {
          provide: LicenceRegistrationStore,
          useValue: storeMock,
        },
        LicenceRegistrationHeaderDataResolverService,
        ToTranslatedStatusPipe,
        DatePipe,
      ],
    });

    resolver = TestBed.inject(LicenceRegistrationHeaderDataResolverService);
  });

  it('should load data from the component store', (done: jest.DoneCallback): void => {
    resolver.resolve().subscribe((data: HeaderFacetsInfos): void => {
      expect(data).toEqual({
        id: 'lizencini-idiini',
        registeredAt: '22.11.2020',
        status: 'i18n.mainView.table.headers.status.ACTIVE',
      });
      done();
    });
  });

  it('should expose the eSHAB publication link as a reference when a deeplink exists', (done: jest.DoneCallback): void => {
    Object.assign(storeMock, { licenceRegistration$: of({ ...mockData, shabPublicationDeeplink: 'https://preview.epublication.ch/announcements/abc' }) });

    resolver.resolve().subscribe((data: HeaderFacetsInfos): void => {
      expect(data.shabPublication).toEqual([{ label: 'i18n.detailview.action.shabPublication', url: 'https://preview.epublication.ch/announcements/abc' }]);
      done();
    });
  });
});
