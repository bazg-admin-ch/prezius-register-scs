import { Component, inject } from '@angular/core';
import { QD_TABLE_DATA_RESOLVER_TOKEN, QdTableModule, QdSectionModule, QdSpinnerModule } from '@quadrel-enterprise-ui/framework';
import { RegistrationsStore } from '../../registrations-store';
import { BpRegistrationsTableDataResolverService } from '../../../../services/bp-registration-table-data-resolver.service';

@Component({
  selector: 'app-bp-registrations-table',
  templateUrl: './bp-registrations-table.component.html',
  providers: [
    {
      provide: QD_TABLE_DATA_RESOLVER_TOKEN,
      useClass: BpRegistrationsTableDataResolverService,
    },
  ],
  imports: [QdTableModule, QdSectionModule, QdSpinnerModule],
})
export class BpRegistrationsTableComponent {
  readonly store = inject(RegistrationsStore);
}
