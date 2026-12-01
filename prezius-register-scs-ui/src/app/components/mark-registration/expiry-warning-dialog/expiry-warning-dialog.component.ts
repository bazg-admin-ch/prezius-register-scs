import { Component, inject } from '@angular/core';
import { DialogRef } from '@angular/cdk/dialog';
import { QdDialogModule, QdButtonModule } from '@quadrel-enterprise-ui/framework';
import { TranslatePipe } from '@ngx-translate/core';

@Component({
  selector: 'app-expiry-warning-dialog',
  templateUrl: './expiry-warning-dialog.component.html',
  imports: [QdDialogModule, QdButtonModule, TranslatePipe],
})
export class ExpiryWarningDialogComponent {
  private readonly dialogRef = inject<DialogRef<boolean>>(DialogRef);

  daysUntilExpiry: number = 0;

  constructor() {
    this.daysUntilExpiry = this.dialogRef.config.data.daysUntilExpiry;
  }

  confirm(): void {
    this.dialogRef.close(true);
  }

  cancel(): void {
    this.dialogRef.close(false);
  }
}
