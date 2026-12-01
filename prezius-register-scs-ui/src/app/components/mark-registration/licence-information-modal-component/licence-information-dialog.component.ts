import { Component, inject } from '@angular/core';
import { QdFormInputConfiguration, QdDialogModule, QdGridModule, QdFormModule, QdColumnDirective, QdButtonModule, QdIconModule } from '@quadrel-enterprise-ui/framework';
import { DialogRef } from '@angular/cdk/dialog';
import { Router } from '@angular/router';
import { ContainedLicenceRegistrationDto } from '../../../modules/openapi';
import { DatePipe } from '@angular/common';
import { TranslatePipe } from '@ngx-translate/core';
import { ToTranslatedLicenceTypePipe } from '../../../pipes/to-translated-licence-type.pipe';

@Component({
  selector: 'app-licence-information-modal-component',
  templateUrl: './licence-information-dialog.component.html',
  providers: [],
  imports: [QdDialogModule, QdGridModule, QdFormModule, QdColumnDirective, QdButtonModule, QdIconModule, DatePipe, TranslatePipe, ToTranslatedLicenceTypePipe],
})
export class LicenceInformationDialogComponent {
  private readonly dialogRef = inject<DialogRef<string>>(DialogRef);
  private readonly router = inject(Router);

  data: ContainedLicenceRegistrationDto = {} as ContainedLicenceRegistrationDto;

  // Input Configs
  ownerInputConfig: QdFormInputConfiguration = {
    label: {
      i18n: 'i18n.detailview.dialog.owner',
    },
    viewonly: true,
  };

  typeInputConfig: QdFormInputConfiguration = {
    label: {
      i18n: 'i18n.detailview.dialog.marktype',
    },
    viewonly: true,
  };

  registrationDateInputConfig: QdFormInputConfiguration = {
    label: {
      i18n: 'i18n.detailview.dialog.registeredAt',
    },
    viewonly: true,
  };

  constructor() {
    this.data = this.dialogRef.config.data;
  }

  openLicence(): void {
    this.dialogRef.close();
    this.router.navigate([`views/licence-registrations/${this.data.id}`]);
  }

  close(): void {
    this.dialogRef.close();
  }
}
