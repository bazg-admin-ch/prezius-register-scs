import { Pipe, PipeTransform } from '@angular/core';
import { RegistrationStatus } from '../modules/openapi';

@Pipe({
  standalone: true,
  name: 'translatedStatus',
})
export class ToTranslatedStatusPipe implements PipeTransform {
  transform(registrationStatus: RegistrationStatus | undefined): string {
    switch (registrationStatus) {
      case 'INACTIVE':
        return 'i18n.mainView.table.headers.status.INACTIVE';
      case 'ACTIVE':
        return 'i18n.mainView.table.headers.status.ACTIVE';
      default:
        return '';
    }
  }
}
