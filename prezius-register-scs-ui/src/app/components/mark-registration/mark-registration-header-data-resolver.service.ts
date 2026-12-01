import { MarkRegistrationComponentStore } from './mark-registration.component.store';
import { Observable } from 'rxjs';
import { QdPageObjectResolver } from '@quadrel-enterprise-ui/framework';
import { inject, Injectable } from '@angular/core';

@Injectable()
export class MarkRegistrationHeaderDataResolverService implements QdPageObjectResolver<HeaderFacetsInfos> {
  private readonly store: MarkRegistrationComponentStore = inject(MarkRegistrationComponentStore);

  resolve(): Observable<HeaderFacetsInfos> {
    return this.store.headerFacetsInfos$;
  }
}

export interface HeaderFacetsInfos {
  status: string;
  id: string;
  registeredAt: string;
  shabPublication?: { label: string; url: string }[];
}
