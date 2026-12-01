import { Component, inject } from '@angular/core';
import { DialogRef } from '@angular/cdk/dialog';
import { QdDialogModule, QdButtonModule } from '@quadrel-enterprise-ui/framework';
import { TranslatePipe } from '@ngx-translate/core';

export interface DeactivationDialogData {
  registrationId: string;
}

@Component({
  selector: 'app-deactivation-dialog',
  templateUrl: './deactivation-dialog.component.html',
  imports: [QdDialogModule, QdButtonModule, TranslatePipe],
})
export class DeactivationDialogComponent {
  private readonly dialogRef = inject<DialogRef<boolean>>(DialogRef);

  readonly registrationId: string = (this.dialogRef.config.data as DeactivationDialogData).registrationId;

  cancel(): void {
    this.dialogRef.close(false);
  }

  confirm(): void {
    this.dialogRef.close(true);
  }
}
