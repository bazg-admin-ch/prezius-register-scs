import { mergeMap, Observable } from 'rxjs';
import { QdPageObjectResolver } from '@quadrel-enterprise-ui/framework';
import { inject, Injectable } from '@angular/core';
import { LicenceRegistrationStore } from './licence-registration.store';
import { TranslateService } from '@ngx-translate/core';
import { ToTranslatedStatusPipe } from '../../pipes/to-translated-status.pipe';
import { map } from 'rxjs/operators';
import { DatePipe } from '@angular/common';

const SHAB_PUBLICATION_LABEL_KEY = 'i18n.detailview.action.shabPublication';

@Injectable()
export class LicenceRegistrationHeaderDataResolverService implements QdPageObjectResolver<HeaderFacetsInfos> {
  private readonly store: LicenceRegistrationStore = inject(LicenceRegistrationStore);
  private readonly translate: TranslateService = inject(TranslateService);
  private readonly toTranslatedStatus: ToTranslatedStatusPipe = inject(ToTranslatedStatusPipe);
  private readonly datePipe: DatePipe = inject(DatePipe);

  resolve(): Observable<HeaderFacetsInfos> {
    return this.store.licenceRegistration$.pipe(
      mergeMap((licenceRegistration): Observable<HeaderFacetsInfos> => {
        const statusKey = this.toTranslatedStatus.transform(licenceRegistration.status);
        return this.translate.stream([statusKey, SHAB_PUBLICATION_LABEL_KEY]).pipe(
          map(
            (translations): HeaderFacetsInfos => ({
              status: translations[statusKey],
              id: licenceRegistration.businessId,
              registeredAt: this.datePipe.transform(licenceRegistration.registeredOn, 'dd.MM.yyyy'),
              ...(licenceRegistration.shabPublicationDeeplink && {
                shabPublication: [{ label: translations[SHAB_PUBLICATION_LABEL_KEY], url: licenceRegistration.shabPublicationDeeplink }],
              }),
            }),
          ),
        );
      }),
    );
  }
}

export interface HeaderFacetsInfos {
  status: string;
  id: string;
  registeredAt: string;
  shabPublication?: { label: string; url: string }[];
}
