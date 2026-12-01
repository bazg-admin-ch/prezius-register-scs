import { Component, inject } from '@angular/core';
import { QD_TABLE_DATA_RESOLVER_TOKEN, QdTableModule, QdSectionModule, QdSpinnerModule } from '@quadrel-enterprise-ui/framework';
import { RegistrationsStore } from '../../registrations-store';
import { RegistrationsTableDataResolverService } from '../../../../services/registration-table-data-resolver.service';

@Component({
  selector: 'app-registrations-table',
  templateUrl: './registrations-table.component.html',
  providers: [
    {
      provide: QD_TABLE_DATA_RESOLVER_TOKEN,
      useClass: RegistrationsTableDataResolverService,
    },
  ],
  imports: [QdTableModule, QdSectionModule, QdSpinnerModule],
})
export class RegistrationsTableComponent {
  readonly store = inject(RegistrationsStore);
}
