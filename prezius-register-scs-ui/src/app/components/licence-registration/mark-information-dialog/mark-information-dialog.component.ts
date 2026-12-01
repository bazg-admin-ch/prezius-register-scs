import { Component, inject } from '@angular/core';
import { ContainedMarkRegistrationDto } from '../../../modules/openapi';
import {
  QdFormInputConfiguration,
  QdSectionConfig,
  QdDialogModule,
  QdSectionModule,
  QdGridModule,
  QdFormModule,
  QdColumnDirective,
  QdButtonModule,
  QdIconModule,
} from '@quadrel-enterprise-ui/framework';
import { DialogRef } from '@angular/cdk/dialog';
import { Router } from '@angular/router';
import { DatePipe } from '@angular/common';
import { TranslatePipe } from '@ngx-translate/core';
import { ToMarktypePipe } from '../../../pipes/to-marktype.pipe';

@Component({
  selector: 'app-mark-information-dialog',
  templateUrl: './mark-information-dialog.component.html',
  styleUrl: './mark-information-dialog.component.scss',
  imports: [QdDialogModule, QdSectionModule, QdGridModule, QdFormModule, QdColumnDirective, QdButtonModule, QdIconModule, DatePipe, TranslatePipe, ToMarktypePipe],
})
export class MarkInformationDialogComponent {
  private dialogRef = inject<DialogRef<string>>(DialogRef);
  private router = inject(Router);

  data: ContainedMarkRegistrationDto = this.dialogRef.config.data;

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

  characteristicSectionConfig: QdSectionConfig = {
    title: {
      i18n: 'i18n.detailview.sections.characteristics.title',
    },
  };

  imageSectionConfig: QdSectionConfig = {
    title: {
      i18n: 'i18n.detailview.sections.image.title',
    },
  };

  goToMarkDetails(): void {
    this.dialogRef.close();
    this.router.navigate([`views/mark-registrations/${this.data.id}`]);
  }

  close(): void {
    this.dialogRef.close();
  }
}
