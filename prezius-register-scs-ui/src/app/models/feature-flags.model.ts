import { FeatureFlagsResponseDto } from '../modules/openapi';

export type FeatureFlags = FeatureFlagsResponseDto & {
  PREZIUS_TEST_FEATURE_FLAG?: boolean;
  DFEA_4162_INBOX_AND_PRESET_FILTER?: boolean;
  DFEA_3318_BEGLEITDOKUMENTE?: boolean;
  PREZIUS_3_0?: boolean;
};
