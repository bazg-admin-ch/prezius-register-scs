import { LicenceType } from '../modules/openapi';
import { ToTranslatedLicenceTypePipe } from './to-translated-licence-type.pipe';

describe('ToTranslatedLicenceTypePipe', (): void => {
  const pipe: ToTranslatedLicenceTypePipe = new ToTranslatedLicenceTypePipe();

  test.each([
    [LicenceType.AssayerLicence, 'i18n.detailview.characteristics.licenceType.assayersLicence'],
    [LicenceType.MeltersLicence, 'i18n.detailview.characteristics.licenceType.meltersLicence'],
    [LicenceType.PurchaseLicence, 'i18n.detailview.characteristics.licenceType.purchaseLicence'],
    [LicenceType.AdditionalLicenceForTradingInBanking, 'i18n.detailview.characteristics.licenceType.additionalLicenceForTradingInBanking'],
    [LicenceType.PurchaseRegistration, 'i18n.detailview.characteristics.licenceType.purchaseRegistration'],
    [LicenceType.IndividualMeltersLicence, 'i18n.detailview.characteristics.licenceType.individualMeltersLicence'],
    [undefined, ''],
  ])('%s should be mapped to %s', (input: LicenceType | undefined, expected: string): void => {
    expect(pipe.transform(input)).toBe(expected);
  });
});
