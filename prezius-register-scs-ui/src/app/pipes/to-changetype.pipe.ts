import { Pipe, PipeTransform } from '@angular/core';
import { RegistrationChangeType } from '../modules/openapi';

@Pipe({
  standalone: true,
  name: 'changetype',
})
export class ToChangetypePipe implements PipeTransform {
  transform(changeType: RegistrationChangeType | undefined): string {
    switch (changeType) {
      case RegistrationChangeType.BusinessPartnerChange:
        return 'i18n.detailview.characteristics.changelogtable.businessPartnerChanged';
      case RegistrationChangeType.Deletion:
        return 'i18n.detailview.characteristics.changelogtable.deletion';
      case RegistrationChangeType.Registration:
        return 'i18n.detailview.characteristics.changelogtable.registration';
      case RegistrationChangeType.Renewal:
        return 'i18n.detailview.characteristics.changelogtable.renewal';
      case RegistrationChangeType.TransferOfMark:
        return 'i18n.detailview.characteristics.changelogtable.transferOfMark';
      default:
        return '';
    }
  }
}
