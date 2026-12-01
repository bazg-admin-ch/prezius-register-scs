import { Component, inject } from '@angular/core';
import { DialogRef } from '@angular/cdk/dialog';
import { QdDialogModule, QdButtonModule } from '@quadrel-enterprise-ui/framework';
import { TranslatePipe } from '@ngx-translate/core';

export interface MarkActionDialogData {
  infoTextI18n: string;
  infoTextI18n2: string;
  confirmLabelI18n: string;
}

@Component({
  selector: 'app-mark-action-dialog',
  templateUrl: './mark-action-dialog.component.html',
  imports: [QdDialogModule, QdButtonModule, TranslatePipe],
})
export class MarkActionDialogComponent {
  private readonly dialogRef = inject<DialogRef<boolean>>(DialogRef);

  readonly data: MarkActionDialogData = this.dialogRef.config.data as MarkActionDialogData;

  cancel(): void {
    this.dialogRef.close(false);
  }

  confirm(): void {
    this.dialogRef.close(true);
  }
}
