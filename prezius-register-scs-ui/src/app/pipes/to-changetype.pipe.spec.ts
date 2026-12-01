import { ToChangetypePipe } from './to-changetype.pipe';
import { RegistrationChangeType } from '../modules/openapi';

describe('ToChangetypePipe', (): void => {
  const pipe: ToChangetypePipe = new ToChangetypePipe();

  test.each([
    [RegistrationChangeType.Deletion, 'i18n.detailview.characteristics.changelogtable.deletion'],
    [RegistrationChangeType.BusinessPartnerChange, 'i18n.detailview.characteristics.changelogtable.businessPartnerChanged'],
    [RegistrationChangeType.Registration, 'i18n.detailview.characteristics.changelogtable.registration'],
    [RegistrationChangeType.TransferOfMark, 'i18n.detailview.characteristics.changelogtable.transferOfMark'],
    [RegistrationChangeType.Renewal, 'i18n.detailview.characteristics.changelogtable.renewal'],
    ['' as RegistrationChangeType, ''],
  ])('%s should be mapped to %s', (input: RegistrationChangeType, expected: string): void => {
    expect(pipe.transform(input)).toBe(expected);
  });
});
