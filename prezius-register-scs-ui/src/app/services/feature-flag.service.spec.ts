import { TestBed } from '@angular/core/testing';
import { FeatureFlagService } from './feature-flag.service';
import { FeatureFlagsResponseDto, FeatureFlagsService } from '../modules/openapi';
import { of } from 'rxjs';

describe('FeatureFlagService', (): void => {
  let featureFlagService: FeatureFlagService;
  let generatedFeatureFlagsService: Partial<jest.Mocked<FeatureFlagsService>>;

  beforeEach((): void => {
    generatedFeatureFlagsService = {
      getFeatures: jest.fn(),
    };

    TestBed.configureTestingModule({
      providers: [FeatureFlagService, { provide: FeatureFlagsService, useValue: generatedFeatureFlagsService }],
    });
    featureFlagService = TestBed.inject(FeatureFlagService);
  });

  it('should delegate to generated feature flags client', (done: jest.DoneCallback): void => {
    const mockResponse: FeatureFlagsResponseDto = {
      PREZIUS_TEST_FEATURE_FLAG: true,
    };

    generatedFeatureFlagsService.getFeatures.mockReturnValue(of(mockResponse) as any);

    featureFlagService.loadFeatureFlags().subscribe((data: FeatureFlagsResponseDto): void => {
      expect(data.PREZIUS_TEST_FEATURE_FLAG).toEqual(true);
      expect(generatedFeatureFlagsService.getFeatures).toHaveBeenCalled();
      done();
    });
  });
});
