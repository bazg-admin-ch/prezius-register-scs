import { featureFlagsReducer, initialFeatureFlagsState } from './feature-flags.reducer';
import { featureFlagsReceived } from '../actions/feature-flag.action';
import { FeatureFlags } from '../../models/feature-flags.model';

describe('FeatureFlag Reducer Test', (): void => {
  it('should set the initial state of the feature flags', (): void => {
    const action = {} as any;
    const state: FeatureFlags = featureFlagsReducer(initialFeatureFlagsState, action);

    expect(state).toBe(initialFeatureFlagsState);
  });

  it('should update the state of the feature flags', (): void => {
    const action = featureFlagsReceived({
      featureFlags: {
        PREZIUS_TEST_FEATURE_FLAG: true,
      } as FeatureFlags,
    });
    const state: FeatureFlags = featureFlagsReducer(initialFeatureFlagsState, action);
    expect(state).toStrictEqual({
      PREZIUS_TEST_FEATURE_FLAG: true,
    });
  });
});
