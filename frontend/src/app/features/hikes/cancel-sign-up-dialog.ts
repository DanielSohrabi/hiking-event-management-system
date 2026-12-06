import { Component, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import {
  apiErrorMessage,
  HikeManagementApi,
  SignedUpHike,
} from '../../api/hike-management-api.service';

@Component({
  selector: 'app-cancel-sign-up-dialog',
  imports: [MatButtonModule, MatDialogModule],
  templateUrl: './cancel-sign-up-dialog.html',
  styleUrl: './cancel-sign-up-dialog.css',
})
export class CancelSignUpDialog {
  readonly signUp = inject<SignedUpHike>(MAT_DIALOG_DATA);
  readonly dialog = inject(MatDialogRef<CancelSignUpDialog>);
  private readonly api = inject(HikeManagementApi);

  readonly saving = signal(false);
  readonly error = signal('');

  confirmCancel(): void {
    if (this.saving()) return;
    this.saving.set(true);
    this.dialog.disableClose = true;
    this.error.set('');

    this.api.cancelSignUp(this.signUp.hikeId, this.signUp.signUpId).subscribe({
      next: () => this.dialog.close(true),
      error: (error: unknown) => {
        this.error.set(apiErrorMessage(error, 'Unable to cancel this sign-up. Please try again.'));
        this.saving.set(false);
        this.dialog.disableClose = false;
      },
    });
  }
}
