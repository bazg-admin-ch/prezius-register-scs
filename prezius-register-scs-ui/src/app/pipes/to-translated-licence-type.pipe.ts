import { Injectable, Pipe, PipeTransform } from '@angular/core';
import { LicenceType } from '../modules/openapi';

@Injectable({ providedIn: 'root' })
@Pipe({
  standalone: true,
  name: 'translatedLicence',
})
export class ToTranslatedLicenceTypePipe implements PipeTransform {
  transform(licenceType: LicenceType | undefined): string {
    switch (licenceType) {
      case LicenceType.MeltersLicence:
        return 'i18n.detailview.characteristics.licenceType.meltersLicence';
      case LicenceType.IndividualMeltersLicence:
        return 'i18n.detailview.characteristics.licenceType.individualMeltersLicence';
      case LicenceType.AssayerLicence:
        return 'i18n.detailview.characteristics.licenceType.assayersLicence';
      case LicenceType.PurchaseLicence:
        return 'i18n.detailview.characteristics.licenceType.purchaseLicence';
      case LicenceType.PurchaseRegistration:
        return 'i18n.detailview.characteristics.licenceType.purchaseRegistration';
      case LicenceType.AdditionalLicenceForTradingInBanking:
        return 'i18n.detailview.characteristics.licenceType.additionalLicenceForTradingInBanking';
      default:
        return '';
    }
  }
}
