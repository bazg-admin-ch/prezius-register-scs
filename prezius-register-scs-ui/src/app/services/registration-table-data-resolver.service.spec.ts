import { TestBed } from '@angular/core/testing';
import { RegistrationsTableDataResolverService } from './registration-table-data-resolver.service';
import { Configuration, GetRegistrationsPageResponseDto, RegistrationService } from '../modules/openapi';
import { Observable, of } from 'rxjs';
import { HttpContext, HttpHeaders } from '@angular/common/http';
import { RegistrationsTableColumnDefinition } from '../components/registrations/registrations.component';
import { QdTableResolvedData } from '@quadrel-enterprise-ui/framework';

describe('RegistrationsTableDataResolverService', () => {
  let service: RegistrationsTableDataResolverService;

  let mockRegistrationService: {
    searchRegistrations: jest.Mock<
      Observable<GetRegistrationsPageResponseDto>,
      [
        filter?: { [key: string]: any },
        sort?: string,
        pageIndex?: number,
        pageSize?: number,
        observe?: 'body',
        reportProgress?: boolean,
        options?: { httpHeaderAccept?: 'application/json'; context?: HttpContext },
      ]
    >;
    defaultHeaders: HttpHeaders;
    configuration: Configuration;
  };

  beforeEach(() => {
    mockRegistrationService = {
      searchRegistrations: jest.fn(),
      defaultHeaders: {} as HttpHeaders,
      configuration: {} as Configuration,
    };

    TestBed.configureTestingModule({
      providers: [RegistrationsTableDataResolverService, { provide: RegistrationService, useValue: mockRegistrationService }],
    });

    service = TestBed.inject(RegistrationsTableDataResolverService);
  });

  it('when passed size is 0, then do not call API and return empty observable', (done) => {
    // When
    service.resolve({ filter: {}, page: 0, size: 0, sort: null }).subscribe((response: QdTableResolvedData<RegistrationsTableColumnDefinition>) => {
      // Then
      expect(mockRegistrationService.searchRegistrations).not.toHaveBeenCalled();
      expect(response).toBeDefined();
      expect(response.page).toBe(0);
      expect(response.size).toBe(0);
      expect(response.totalElements).toBe(0);
      expect(response.data.length).toBe(0);
      done();
    });
  });

  it('when API returns empty page, then map to QdTableResolveData with empty data', (done) => {
    // Given
    const filter = { status: { category: 'status', items: ['ACTIVE'] } };
    const sort = 'businessPartnerName,asc';
    const pageNumber = 1;
    const size = 10;

    const mockResponse: GetRegistrationsPageResponseDto = {
      content: [],
      pageNumber: pageNumber,
      pageSize: size,
      totalElements: 0,
      totalPages: 0,
    };

    mockRegistrationService.searchRegistrations.mockReturnValue(of(mockResponse));

    // When
    service.resolve({ filter: filter, page: pageNumber, size: size, sort: sort }).subscribe((response: QdTableResolvedData<RegistrationsTableColumnDefinition>) => {
      // Then
      expect(mockRegistrationService.searchRegistrations).toHaveBeenCalledWith(filter, sort, pageNumber, size);
      expect(response).toBeDefined();
      expect(response.page).toBe(pageNumber);
      expect(response.size).toBe(size);
      expect(response.totalElements).toBe(0);
      expect(response.data.length).toBe(0);
      done();
    });
  });

  it('when API returns two registrations, then map to QdTableResolveData with two rows', (done) => {
    // Given
    const filter = { status: { category: 'status', items: ['ACTIVE'] } };
    const sort = 'businessPartnerName,asc';
    const pageNumber = 1;
    const size = 2;
    const mockApiResponse: GetRegistrationsPageResponseDto = {
      content: [
        {
          id: 'test-id-1',
          businessId: 'bp-1',
          businessPartnerName: 'Test Partner 1',
          businessPartnerBusinessType: 'Test Business Type 1',
          type: 'MARK',
          subType: 'RESPONSIBILITY_MARK',
          registeredOn: '2023-01-01T00:00:00Z',
          status: 'ACTIVE',
        },
        {
          id: 'test-id-2',
          businessId: 'bp-2',
          businessPartnerName: 'Test Partner 2',
          businessPartnerBusinessType: 'Test Business Type 2',
          type: 'LICENCE',
          subType: 'MELTERS_LICENCE',
          registeredOn: '2023-02-01T00:00:00Z',
          status: 'INACTIVE',
        },
      ],
      pageNumber: pageNumber,
      pageSize: size,
      totalElements: 3,
      totalPages: 2,
    };

    mockRegistrationService.searchRegistrations.mockReturnValue(of(mockApiResponse));

    // When
    service.resolve({ filter: filter, page: pageNumber, size: size, sort: sort }).subscribe((response: QdTableResolvedData<RegistrationsTableColumnDefinition>) => {
      // Then
      expect(mockRegistrationService.searchRegistrations).toHaveBeenCalledWith(filter, sort, pageNumber, size);
      expect(response).toBeDefined();
      expect(response.page).toBe(pageNumber);
      expect(response.size).toBe(size);
      expect(response.totalElements).toBe(3);
      expect(response.data.length).toBe(2);
      expect(response.data[0].id).toBe('test-id-1');
      expect(response.data[0].type).toBe('MARK');
      expect(response.data[0].subType).toBe('RESPONSIBILITY_MARK');
      expect(response.data[0].businessId).toBe('bp-1');
      expect(response.data[0].businessPartnerName).toBe('Test Partner 1');
      expect(response.data[0].registeredOn).toBe('2023-01-01T00:00:00Z');
      expect(response.data[0].status).toBe('ACTIVE');
      expect(response.data[1].id).toBe('test-id-2');
      expect(response.data[1].type).toBe('LICENCE');
      expect(response.data[1].subType).toBe('MELTERS_LICENCE');
      expect(response.data[1].businessId).toBe('bp-2');
      expect(response.data[1].businessPartnerName).toBe('Test Partner 2');
      expect(response.data[1].registeredOn).toBe('2023-02-01T00:00:00Z');
      expect(response.data[1].status).toBe('INACTIVE');
      done();
    });
  });
});
