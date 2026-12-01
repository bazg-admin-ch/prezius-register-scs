import { ServiceUrlsService } from './service-urls.service';
import { TestBed } from '@angular/core/testing';
import { ServiceUrlsResponseDto, UrlsService } from '../modules/openapi';
import { of } from 'rxjs';

describe('ServiceUrlsService', (): void => {
  let service: ServiceUrlsService;
  let generatedUrlsService: Partial<jest.Mocked<UrlsService>>;

  beforeEach((): void => {
    generatedUrlsService = {
      getServiceUrls: jest.fn(),
    };

    TestBed.configureTestingModule({
      providers: [ServiceUrlsService, { provide: UrlsService, useValue: generatedUrlsService }],
    });
    service = TestBed.inject(ServiceUrlsService);
  });

  it('should delegate to generated urls client', (done: jest.DoneCallback): void => {
    const mockResponse: ServiceUrlsResponseDto = {
      preziusAnalysisServiceBaseUrl: 'http://localhost:4269/prezius-analysis/',
      preziusBillingServiceBaseUrl: 'http://localhost:4203/prezius-billing/',
      preziusReportingServiceBaseUrl: 'http://localhost:4206/prezius-reporting/',
      preziusApplicationBaseUrl: 'http://localhost:4297/prezius-application/',
      preziusBusinessPartnerMatchingBaseUrl: 'http://localhost:4221/prezius-matchmaking/',
      preziusOrderServiceBaseUrl: 'http://localhost:4200/prezius-order/',
      preziusAuditServiceBaseUrl: 'http://localhost:4265/prezius-audit/',
      preziusInputServiceBaseUrl: 'http://localhost:4205/prezius-input/',
    };

    generatedUrlsService.getServiceUrls.mockReturnValue(of(mockResponse) as any);

    service.getServiceUrls().subscribe((data: ServiceUrlsResponseDto) => {
      expect(data.preziusBusinessPartnerMatchingBaseUrl).toEqual('http://localhost:4221/prezius-matchmaking/');
      expect(data.preziusApplicationBaseUrl).toEqual('http://localhost:4297/prezius-application/');
      expect(data.preziusAnalysisServiceBaseUrl).toEqual('http://localhost:4269/prezius-analysis/');
      expect(data.preziusBillingServiceBaseUrl).toEqual('http://localhost:4203/prezius-billing/');
      expect(data.preziusReportingServiceBaseUrl).toEqual('http://localhost:4206/prezius-reporting/');
      expect(data.preziusOrderServiceBaseUrl).toEqual('http://localhost:4200/prezius-order/');
      expect(data.preziusAuditServiceBaseUrl).toEqual('http://localhost:4265/prezius-audit/');
      expect(data.preziusInputServiceBaseUrl).toEqual('http://localhost:4205/prezius-input/');
      expect(generatedUrlsService.getServiceUrls).toHaveBeenCalled();
      done();
    });
  });
});
