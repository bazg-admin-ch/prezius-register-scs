import { RegistrationStatus } from '../modules/openapi';
import { ToTranslatedStatusPipe } from './to-translated-status.pipe';

describe('ToTranslatedStatusPipe', (): void => {
  const pipe: ToTranslatedStatusPipe = new ToTranslatedStatusPipe();

  test.each([
    [RegistrationStatus.Active, 'i18n.mainView.table.headers.status.ACTIVE'],
    [RegistrationStatus.Inactive, 'i18n.mainView.table.headers.status.INACTIVE'],
    [undefined, ''],
    ['' as RegistrationStatus, ''],
  ])('%s should be mapped to %s', (input: RegistrationStatus, expected: string): void => {
    expect(pipe.transform(input)).toBe(expected);
  });
});
