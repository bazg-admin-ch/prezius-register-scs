import { HeaderFacetsInfos, MarkRegistrationHeaderDataResolverService } from './mark-registration-header-data-resolver.service';
import { MarkRegistrationComponentStore } from './mark-registration.component.store';
import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { MarkType, RegistrationStatus } from '../../modules/openapi';
import { MockStore, provideMockStore } from '@ngrx/store/testing';

describe('Markregistration Resolver Test', (): void => {
  const mockData: any = {
    id: 'my-test-id',
    registeredAt: '14.12.2024',
    status: 'ACTIVE',
    type: MarkType.MeltersMark,
  };

  let resolver: MarkRegistrationHeaderDataResolverService;
  let store: MockStore;
  let storeMock: Partial<jest.Mocked<MarkRegistrationComponentStore>> = {
    headerFacetsInfos$: of(mockData),
    select: jest.fn(),
  };

  beforeEach((): void => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        provideMockStore(),
        {
          provide: MarkRegistrationComponentStore,
          useValue: storeMock,
        },
        MarkRegistrationHeaderDataResolverService,
      ],
    });

    resolver = TestBed.inject(MarkRegistrationHeaderDataResolverService);
    store = TestBed.inject(MockStore);
  });

  it('should load data from a public observable', (done: jest.DoneCallback): void => {
    resolver.resolve().subscribe((data: HeaderFacetsInfos): void => {
      expect(data).toEqual({
        id: 'my-test-id',
        registeredAt: '14.12.2024',
        status: RegistrationStatus.Active,
        type: MarkType.MeltersMark,
      });
      done();
    });
  });
});
