import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HikeManagement, HikeManagementApi, ManagedHike } from '../../api/hike-management-api.service';

@Component({
  imports: [FormsModule, MatButtonModule, MatDialogModule, MatFormFieldModule, MatInputModule],
  template: `
    <h2 mat-dialog-title>Cancel Hike?</h2>
    <mat-dialog-content>
      <p>Cancel “{{ hike.title }}”? Confirmed and waitlisted participants will be notified.</p>
      @if (error()) { <p role="alert">{{ error() }}</p> }
      <mat-form-field appearance="outline" style="width:100%"><mat-label>Cancellation reason</mat-label>
        <textarea matInput [(ngModel)]="reason" name="reason" required rows="3"></textarea>
      </mat-form-field>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button [disabled]="saving()" (click)="dialog.close(false)">Keep</button>
      <button mat-flat-button [disabled]="saving() || !reason.trim()" (click)="cancel()">{{ saving() ? 'Cancelling…' : 'Cancel Hike' }}</button>
    </mat-dialog-actions>
  `,
})
export class CancelHikeDialog {
  readonly hike = inject<Pick<ManagedHike, 'id' | 'title'>>(MAT_DIALOG_DATA);
  readonly dialog = inject(MatDialogRef<CancelHikeDialog>);
  private readonly api = inject(HikeManagementApi);
  readonly saving = signal(false);
  readonly error = signal('');
  reason = '';
  cancel(): void {
    if (this.saving() || !this.reason.trim()) return;
    this.saving.set(true); this.dialog.disableClose = true; this.error.set('');
    this.api.cancel(this.hike.id, this.reason.trim()).subscribe({
      next: () => this.dialog.close(true),
      error: (error: HttpErrorResponse) => {
        this.error.set(error.error?.message ?? 'Unable to cancel the hike. Please try again.');
        this.saving.set(false); this.dialog.disableClose = false;
      },
    });
  }
}

@Component({
  imports: [DatePipe, MatButtonModule, MatCardModule, RouterLink],
  template: `
    <section>
      <h1 class="page-heading">{{ overview()?.administrator ? 'Manage Hikes' : 'My Hikes' }}</h1>
      <p class="page-intro">{{ overview()?.administrator ? 'Review and cancel club hikes.' : 'Manage the hikes you organize.' }}</p>
      @if (notice()) { <p class="success-banner" role="status">{{ notice() }}</p> }
      @if (error()) { <p class="error-banner" role="alert">{{ error() }}</p><button mat-button (click)="load()">Retry</button> }
      @if (overview()?.canCreate) { <a mat-flat-button routerLink="/create-hike">Create Hike</a> }
      <h2>{{ overview()?.administrator ? 'All Hikes' : 'Organized Hikes' }}</h2>
      @if (loading()) { <p role="status">Loading hikes…</p> }
      @else if (overview(); as data) {
        <div class="hike-grid">
          @for (hike of data.hikes; track hike.id) {
            <mat-card><mat-card-content>
              <p class="trail-name">{{ hike.trailName }}</p><h3>{{ hike.title }}</h3>
              <span class="status-badge">{{ hike.status }}</span>
              <p>{{ hike.description }}</p>
              <p>{{ hike.startDate | date:'EEE, MMM d, y · h:mm a' }} · {{ hike.durationMinutes }} minutes</p>
              <p>{{ hike.difficulty.replaceAll('_', ' ') }} · Participants: {{ hike.capacity - hike.remainingSpots }} / {{ hike.capacity }}</p>
              <p>Meeting point: {{ hike.latitude }}, {{ hike.longitude }}</p>
              <p>Registration deadline: {{ hike.registrationDeadline | date:'MMM d, y · h:mm a' }}</p>
              @if (hike.cancellationReason) { <p>Cancellation reason: {{ hike.cancellationReason }}</p> }
              <button mat-button [disabled]="!hike.canCancel" (click)="cancel(hike)">Cancel Hike</button>
            </mat-card-content></mat-card>
          } @empty { <p>No organized hikes yet.</p> }
        </div>
      }
    </section>
  `,
  styleUrl: './hike-management.css',
})
export class ManageHikesPage {
  private readonly api = inject(HikeManagementApi);
  private readonly dialogs = inject(MatDialog);
  readonly overview = signal<HikeManagement | null>(null);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly notice = signal(inject(ActivatedRoute).snapshot.queryParamMap.has('created') ? 'Hike created successfully.' : '');
  constructor() { this.load(); }
  load(): void {
    this.loading.set(true); this.error.set('');
    this.api.overview().subscribe({
      next: (data) => { this.overview.set(data); this.loading.set(false); },
      error: () => { this.error.set('Unable to load hikes. Please try again.'); this.loading.set(false); },
    });
  }
  cancel(hike: ManagedHike): void {
    this.dialogs.open(CancelHikeDialog, { data: hike, width: '460px' }).afterClosed().subscribe((cancelled) => {
      if (cancelled) { this.notice.set('Hike cancelled. Participant notifications have been queued.'); this.load(); }
    });
  }
}
