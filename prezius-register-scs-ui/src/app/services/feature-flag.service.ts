import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { FeatureFlagsResponseDto, FeatureFlagsService } from '../modules/openapi';

@Injectable({
  providedIn: 'root',
})
export class FeatureFlagService {
  private readonly featureFlagsApi = inject(FeatureFlagsService);

  /**
   * This method gets all feature flags for the service and their state.
   */
  public loadFeatureFlags(): Observable<FeatureFlagsResponseDto> {
    return this.featureFlagsApi.getFeatures();
  }
}
