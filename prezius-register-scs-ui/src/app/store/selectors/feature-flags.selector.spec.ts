import { FeatureFlags } from '../../models/feature-flags.model';
import { FF_DFEA_3318 } from './feature-flags.selector';

describe('FF_DFEA_3318', (): void => {
  it('should select the enabled companion-document flag', (): void => {
    const flags: FeatureFlags = { DFEA_3318_BEGLEITDOKUMENTE: true };

    expect(FF_DFEA_3318.projector(flags)).toBe(true);
  });

  it('should select false when DFEA_3318_BEGLEITDOKUMENTE is disabled', (): void => {
    const flags: FeatureFlags = { DFEA_3318_BEGLEITDOKUMENTE: false };

    expect(FF_DFEA_3318.projector(flags)).toBe(false);
  });

  it('should select undefined when DFEA_3318_BEGLEITDOKUMENTE is absent', (): void => {
    const flags: FeatureFlags = {};

    expect(FF_DFEA_3318.projector(flags)).toBeUndefined();
  });
});
