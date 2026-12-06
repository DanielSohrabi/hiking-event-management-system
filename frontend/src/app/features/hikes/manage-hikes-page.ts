import { DatePipe, NgTemplateOutlet } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatTabsModule } from '@angular/material/tabs';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HikeManagement, HikeManagementApi, HikeTriggerAction, ManagedHike } from '../../api/hike-management-api.service';
import { AuthService } from '../../auth';
import { HikeMapComponent } from './hike-map';
import { SignedUpHikesSection } from './signed-up-hikes';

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
  imports: [DatePipe, MatButtonModule, MatCardModule, MatTabsModule, NgTemplateOutlet, RouterLink, SignedUpHikesSection, HikeMapComponent],
  template: `
    <section>
      <h1 class="page-heading">{{ overview()?.administrator ? 'Manage Hikes' : 'My Hikes' }}</h1>
      <p class="page-intro">
        {{
          overview()?.administrator
            ? 'Review and cancel club hikes.'
            : isHikerOnly()
              ? 'View your signed-up hikes and cancel upcoming registrations.'
              : 'View your signed-up hikes and manage the hikes you organize.'
        }}
      </p>

      <ng-template #managedSection>
        @if (notice()) { <p class="success-banner" role="status">{{ notice() }}</p> }
        @if (error()) { <p class="error-banner" role="alert">{{ error() }}</p><button mat-button (click)="load()">Retry</button> }
        @if (overview()?.administrator) {
          <mat-card class="system-actions">
            <mat-card-content>
              <h2>System Actions</h2>
              <p>Run scheduled hike actions now for testing or operational recovery.</p>
              <div class="form-actions">
                <button mat-stroked-button [disabled]="triggering() !== null || anyHikeTriggerPending()" (click)="runTrigger('close')">
                  {{ triggering() === 'close' ? 'Closing hikes…' : 'Close all hikes now' }}
                </button>
                <button mat-stroked-button [disabled]="triggering() !== null || anyHikeTriggerPending()" (click)="runTrigger('reminders')">
                  {{ triggering() === 'reminders' ? 'Sending reminders…' : 'Send reminder to all' }}
                </button>
              </div>
              @if (triggerMessage()) { <p role="status">{{ triggerMessage() }}</p> }
              @if (triggerError()) { <p class="error-banner" role="alert">{{ triggerError() }}</p> }
            </mat-card-content>
          </mat-card>
        }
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
                <app-hike-map
                  [routePoints]="hike.routePoints"
                  [meetingPoint]="{ latitude: hike.latitude, longitude: hike.longitude }"
                />
                <p>Registration deadline: {{ hike.registrationDeadline | date:'MMM d, y · h:mm a' }}</p>
                @if (hike.cancellationReason) { <p>Cancellation reason: {{ hike.cancellationReason }}</p> }
                @if (data.administrator) {
                  <div class="form-actions">
                    <button mat-stroked-button [disabled]="triggering() !== null || anyHikeTriggerPending()" (click)="runHikeTrigger(hike, 'close')">
                      {{ hikeTriggering()[hike.id] === 'close' ? 'Closing…' : 'Close this hike' }}
                    </button>
                    <button mat-stroked-button [disabled]="triggering() !== null || anyHikeTriggerPending()" (click)="runHikeTrigger(hike, 'reminders')">
                      {{ hikeTriggering()[hike.id] === 'reminders' ? 'Sending…' : 'Send reminder' }}
                    </button>
                  </div>
                  @if (hikeTriggerMessages()[hike.id]) { <p role="status">{{ hikeTriggerMessages()[hike.id] }}</p> }
                  @if (hikeTriggerErrors()[hike.id]) { <p class="error-banner" role="alert">{{ hikeTriggerErrors()[hike.id] }}</p> }
                }
                <button mat-button [disabled]="!hike.canCancel" (click)="cancel(hike)">Cancel Hike</button>
              </mat-card-content></mat-card>
            } @empty { <p>No organized hikes yet.</p> }
          </div>
        }
      </ng-template>

      @if (isHikerOnly()) {
        <app-signed-up-hikes />
      } @else if (isOrganizer()) {
        <mat-tab-group [selectedIndex]="1">
          <mat-tab label="Signed-Up Hikes">
            <div class="tab-panel">
              <app-signed-up-hikes />
            </div>
          </mat-tab>
          <mat-tab label="Organized Hikes">
            <div class="tab-panel">
              <ng-container *ngTemplateOutlet="managedSection" />
            </div>
          </mat-tab>
        </mat-tab-group>
      } @else {
        <ng-container *ngTemplateOutlet="managedSection" />
      }
    </section>
  `,
  styleUrl: './hike-management.css',
})
export class ManageHikesPage {
  private readonly api = inject(HikeManagementApi);
  private readonly auth = inject(AuthService);
  private readonly dialogs = inject(MatDialog);
  readonly isHikerOnly = computed(() => this.auth.user()?.role === 'ROLE_HIKER' && !this.auth.user()?.organizer);
  readonly isOrganizer = computed(() => this.auth.user()?.role === 'ROLE_HIKER' && Boolean(this.auth.user()?.organizer));
  readonly overview = signal<HikeManagement | null>(null);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly notice = signal(inject(ActivatedRoute).snapshot.queryParamMap.has('created') ? 'Hike created successfully.' : '');
  readonly triggering = signal<HikeTriggerAction | null>(null);
  readonly triggerMessage = signal('');
  readonly triggerError = signal('');
  readonly hikeTriggering = signal<Record<string, HikeTriggerAction | null>>({});
  readonly hikeTriggerMessages = signal<Record<string, string>>({});
  readonly hikeTriggerErrors = signal<Record<string, string>>({});
  constructor() {
    if (!this.isHikerOnly()) {
      this.load();
    }
  }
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
  runTrigger(action: HikeTriggerAction): void {
    if (this.triggering() !== null || this.anyHikeTriggerPending()) return;
    const confirmation = action === 'close'
      ? 'This closes every future open or full hike, even if its registration deadline has not passed. Continue?'
      : 'This sends reminder emails to confirmed participants of every upcoming non-cancelled hike and may send duplicates. Continue?';
    if (!window.confirm(confirmation)) return;

    this.triggering.set(action);
    this.triggerMessage.set('');
    this.triggerError.set('');
    const request = action === 'close' ? this.api.closeHikesNow() : this.api.sendRemindersNow();
    request.subscribe({
      next: (result) => {
        const failures = result.failedHikeIds.length
          ? ` Failed hike IDs: ${result.failedHikeIds.join(', ')}.`
          : '';
        this.triggerMessage.set(`${result.succeeded} of ${result.selected} selected hikes processed successfully.${failures}`);
        this.triggering.set(null);
        this.load();
      },
      error: (error: HttpErrorResponse) => {
        this.triggerError.set(error.error?.message ?? 'Unable to run this action. Please try again.');
        this.triggering.set(null);
      },
    });
  }
  anyHikeTriggerPending(): boolean {
    return Object.values(this.hikeTriggering()).some((action) => action !== null);
  }
  runHikeTrigger(hike: ManagedHike, action: HikeTriggerAction): void {
    if (this.triggering() !== null || this.anyHikeTriggerPending()) return;
    const confirmation = action === 'close'
      ? `Close "${hike.title}" now, even if its registration deadline has not passed?`
      : `Send a reminder to confirmed participants of "${hike.title}" now? This may send duplicates.`;
    if (!window.confirm(confirmation)) return;

    this.hikeTriggering.update((current) => ({ ...current, [hike.id]: action }));
    this.hikeTriggerMessages.update((current) => ({ ...current, [hike.id]: '' }));
    this.hikeTriggerErrors.update((current) => ({ ...current, [hike.id]: '' }));
    const request = action === 'close'
      ? this.api.closeHikeNow(hike.id)
      : this.api.sendHikeReminderNow(hike.id);
    request.subscribe({
      next: (result) => {
        let message: string;
        if (result.selected === 0) {
          message = action === 'close'
            ? 'Not closed: this hike is not open/full or has already started.'
            : 'No reminder sent: the hike may have started, been cancelled, or have no confirmed participants.';
        } else if (result.succeeded === 1) {
          message = action === 'close' ? 'Hike closed.' : 'Reminder sent.';
        } else {
          message = `Action failed for this hike. Failed hike IDs: ${result.failedHikeIds.join(', ')}.`;
        }
        this.hikeTriggerMessages.update((current) => ({ ...current, [hike.id]: message }));
        this.hikeTriggering.update((current) => ({ ...current, [hike.id]: null }));
        this.load();
      },
      error: (error: HttpErrorResponse) => {
        this.hikeTriggerErrors.update((current) => ({
          ...current,
          [hike.id]: error.error?.message ?? 'Unable to run this action. Please try again.',
        }));
        this.hikeTriggering.update((current) => ({ ...current, [hike.id]: null }));
      },
    });
  }
}
