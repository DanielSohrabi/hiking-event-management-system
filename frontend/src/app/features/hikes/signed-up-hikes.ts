import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { RouterLink } from '@angular/router';
import {
  apiErrorMessage,
  HikeManagementApi,
  SignedUpHike,
} from '../../api/hike-management-api.service';
import { CancelSignUpDialog } from './cancel-sign-up-dialog';
import { HikeMapComponent } from './hike-map';

@Component({
  selector: 'app-signed-up-hikes',
  imports: [DatePipe, MatButtonModule, MatCardModule, RouterLink, HikeMapComponent],
  templateUrl: './signed-up-hikes.html',
  styleUrl: './signed-up-hikes.css',
})
export class SignedUpHikesSection {
  private readonly api = inject(HikeManagementApi);
  private readonly dialogs = inject(MatDialog);

  readonly signUps = signal<SignedUpHike[]>([]);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly notice = signal('');

  constructor() {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set('');

    this.api.signUps().subscribe({
      next: (items) => {
        this.signUps.set(items);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.error.set(apiErrorMessage(error, 'Unable to load signed-up hikes. Please try again.'));
        this.loading.set(false);
      },
    });
  }

  cancelSignUp(signUp: SignedUpHike): void {
    this.dialogs
      .open(CancelSignUpDialog, { data: signUp, width: '440px' })
      .afterClosed()
      .subscribe((cancelled) => {
        if (cancelled) {
          this.notice.set(`Your sign-up for "${signUp.title}" has been cancelled.`);
          this.load();
        }
      });
  }

  protected formatLabel(value: string): string {
    const clean = value.replaceAll('_', ' ').toLowerCase();
    return clean.charAt(0).toUpperCase() + clean.slice(1);
  }

  protected signUpBadgeText(signUp: SignedUpHike): string {
    if (signUp.signUpStatus === 'WAITLISTED' && signUp.waitlistPosition !== null) {
      return `Waitlisted · #${signUp.waitlistPosition}`;
    }
    return this.formatLabel(signUp.signUpStatus);
  }

  protected signUpBadgeClass(signUp: SignedUpHike): string {
    return `status-badge status-badge--${signUp.signUpStatus.toLowerCase()}`;
  }
}
