import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnDestroy, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { RouterLink } from '@angular/router';
import { Subscription } from 'rxjs';
import { HikeApiService } from '../../api/hike-api.service';
import { HikeDifficulty, HikeResult, HikesApi } from '../../api/hikes-api.service';
import { AuthService } from '../../auth';
import { HikeMapComponent } from './hike-map';
import { CancelHikeDialog } from './manage-hikes-page';

export const DIFFICULTY_OPTIONS: { value: HikeDifficulty; label: string }[] = [
  { value: 'EASY', label: 'Easy' },
  { value: 'MODERATE', label: 'Moderate' },
  { value: 'DIFFICULT', label: 'Difficult' },
  { value: 'MOST_DIFFICULT', label: 'Most difficult' },
];

/** "MOST_DIFFICULT" -> "Most difficult" */
export function difficultyLabel(value: string): string {
  const text = value.replaceAll('_', ' ').toLowerCase();
  return text.charAt(0).toUpperCase() + text.slice(1);
}

/** 150 -> "2 h 30 min" */
export function formatDuration(minutes: number): string {
  const hours = Math.floor(minutes / 60);
  const rest = minutes % 60;
  if (hours === 0) return `${rest} min`;
  return rest === 0 ? `${hours} h` : `${hours} h ${rest} min`;
}

export type HikeAction = 'sign-in' | 'sign-up' | 'waitlist' | 'signed-up' | 'cancel';

/** Which primary button a hike card (or the detail page) shows for the current viewer. */
export function hikeAction(hike: HikeResult, role: string | null | undefined): HikeAction {
  if (!role) return 'sign-in';
  if (role === 'ROLE_ADMIN' || hike.isOrganizer) return 'cancel';
  if (hike.isParticipating) return 'signed-up';
  return hike.status === 'FULL' ? 'waitlist' : 'sign-up';
}

export function isBookable(hike: HikeResult): boolean {
  return hike.status === 'OPEN' || hike.status === 'FULL';
}

function canCancelHike(hike: HikeResult): boolean {
  return isBookable(hike) && new Date(hike.startDateTime).getTime() > Date.now();
}

export interface SignUpDialogData {
  hike: HikeResult;
  waitlist: boolean;
}

/** Confirmation modal for "Sign up for hike" / "Join waitlist". Closes with true when the hiker confirms. */
@Component({
  selector: 'app-sign-up-confirm-dialog',
  imports: [DatePipe, MatButtonModule, MatDialogModule, HikeMapComponent],
  template: `
    <h2 mat-dialog-title>{{ data.waitlist ? 'Join the waitlist?' : 'Sign up for this hike?' }}</h2>
    <mat-dialog-content>
      <p><strong>{{ data.hike.title }}</strong></p>
      <dl>
        <dt>Trail</dt><dd>{{ data.hike.trailName }}</dd>
        <dt>Date and time</dt><dd>{{ data.hike.startDateTime | date: 'EEEE, MMMM d, y · h:mm a' }}</dd>
        <dt>Duration</dt><dd>{{ duration(data.hike.durationMinutes) }}</dd>
        <dt>Difficulty</dt><dd>{{ label(data.hike.difficulty) }}</dd>
        <dt>Meeting point</dt><dd>{{ data.hike.meetingPointName }}</dd>
        <dt>Organizer</dt><dd>{{ data.hike.organizerName }}</dd>
      </dl>
      <app-hike-map
        [routePoints]="data.hike.routePoints"
        [meetingPoint]="{ latitude: data.hike.meetingLatitude, longitude: data.hike.meetingLongitude }"
      />
      @if (data.waitlist) {
        <p>This hike is full. You will be added to the waitlist in the order you sign up, and moved onto the hike if a spot opens.</p>
      } @else {
        <p>{{ data.hike.remainingSpots }} of {{ data.hike.capacity }} spots are left. You will receive a confirmation email.</p>
      }
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button type="button" (click)="dialog.close(false)">Cancel</button>
      <button mat-flat-button color="primary" type="button" (click)="dialog.close(true)">
        {{ data.waitlist ? 'Join waitlist' : 'Confirm sign-up' }}
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    h2 { color: #173a2c; }
    dl { display: grid; grid-template-columns: minmax(7rem, 0.35fr) 1fr; gap: 0.4rem 1rem; margin: 0 0 1rem; }
    dt { color: #617168; }
    dd { margin: 0; font-weight: 600; }
  `,
})
export class SignUpConfirmDialog {
  readonly data = inject<SignUpDialogData>(MAT_DIALOG_DATA);
  readonly dialog = inject(MatDialogRef<SignUpConfirmDialog>);
  protected label = difficultyLabel;
  protected duration = formatDuration;
}

@Component({
  selector: 'app-browse-hikes-page',
  imports: [
    DatePipe,
    FormsModule,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatSnackBarModule,
    RouterLink,
    HikeMapComponent,
  ],
  template: `
    <section>
      <p class="eyebrow">Find your next outing</p>
      <h1 class="page-heading">Hikes worth getting out for.</h1>
      <p class="page-intro">Explore guided hikes across Gatineau Park, compare trail difficulty, and find a date that works for you.</p>

      @if (isHiker()) {
        <p class="skill-banner" role="note">
          Showing hikes that match your skill level, plus hikes up to one level above it.
        </p>
      }

      <form class="filter-bar" (ngSubmit)="search()">
        <mat-form-field appearance="outline">
          <mat-label>Trail name</mat-label>
          <input matInput name="trailName" [(ngModel)]="trailName" placeholder="e.g. Pink Lake" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Date</mat-label>
          <input matInput type="date" name="date" [(ngModel)]="date" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Difficulty</mat-label>
          <mat-select name="difficulty" [(ngModel)]="difficulty">
            <mat-option value="">Any difficulty</mat-option>
            @for (option of difficultyOptions; track option.value) {
              <mat-option [value]="option.value">{{ option.label }}</mat-option>
            }
          </mat-select>
        </mat-form-field>
        <div class="filter-actions">
          <button mat-flat-button color="primary" type="submit" [disabled]="loading()">Search</button>
          <button mat-button type="button" (click)="reset()" [disabled]="loading()">Reset</button>
        </div>
      </form>

      <div class="results-heading">
        <h2>{{ hasFilters() ? 'Search results' : 'Open hikes' }}</h2>
        @if (!loading() && !error()) {
          <span>{{ hikes().length }} {{ hikes().length === 1 ? 'hike' : 'hikes' }}</span>
        }
      </div>

      @if (loading()) {
        <p role="status">Loading hikes…</p>
      } @else if (error()) {
        <p class="error-banner" role="alert">{{ error() }}</p>
        <button mat-button type="button" (click)="load()">Retry</button>
      } @else if (hikes().length) {
        <div class="hike-grid">
          @for (hike of hikes(); track hike.id) {
            <mat-card class="hike-card">
              <div class="card-accent" aria-hidden="true"></div>
              <mat-card-content>
                <div class="badges">
                  <span class="badge status" [class.full]="hike.status === 'FULL'">{{ statusLabel(hike.status) }}</span>
                  @if (hike.isOrganizer) { <span class="badge owner">You’re organizing</span> }
                  @if (hike.isParticipating) { <span class="badge joined">You’re signed up</span> }
                </div>
                <p class="trail-name">{{ hike.trailName }}</p>
                <h3>{{ hike.title }}</h3>
                <p class="hike-description">{{ hike.description }}</p>
                <div class="hike-facts">
                  <span>{{ hike.startDateTime | date: 'EEE, MMM d, y · h:mm a' }}</span>
                  <span>{{ duration(hike.durationMinutes) }} · {{ label(hike.difficulty) }}</span>
                  <span>Meeting point: {{ hike.meetingPointName }}</span>
                  <span>Organizer: {{ hike.organizerName }}</span>
                  <span>Register by {{ hike.registrationDeadline | date: 'MMM d, h:mm a' }}</span>
                  <strong>{{ hike.remainingSpots }} / {{ hike.capacity }} spots left</strong>
                </div>
                <app-hike-map
                  [routePoints]="hike.routePoints"
                  [meetingPoint]="{ latitude: hike.meetingLatitude, longitude: hike.meetingLongitude }"
                />
                <div class="card-actions">
                  @switch (action(hike)) {
                    @case ('sign-in') {
                      <a mat-flat-button color="primary" routerLink="/sign-in" [queryParams]="{ returnUrl: '/hikes' }">Sign up</a>
                    }
                    @case ('sign-up') {
                      <button mat-flat-button color="primary" type="button" [disabled]="!bookable(hike)" (click)="openSignUp(hike, false)">Sign up</button>
                    }
                    @case ('waitlist') {
                      <button mat-flat-button color="primary" type="button" [disabled]="!bookable(hike)" (click)="openSignUp(hike, true)">Join waitlist</button>
                    }
                    @case ('signed-up') {
                      <button mat-stroked-button type="button" disabled>
                        {{
                          hike.userSignUpStatus === 'WAITLISTED'
                            ? 'Waitlist position ' + (hike.userWaitlistPosition ?? 'unavailable')
                            : 'Already signed up'
                        }}
                      </button>
                    }
                    @case ('cancel') {
                      <button mat-stroked-button type="button" [disabled]="!cancellable(hike)" (click)="cancelHike(hike)">Cancel hike</button>
                    }
                  }
                </div>
              </mat-card-content>
            </mat-card>
          }
        </div>
      } @else {
        <mat-card class="empty-state">
          <mat-card-content>
            <h3>No matching hikes</h3>
            <p>{{ hasFilters() ? 'Try a different trail name, date or difficulty.' : 'There are no open hikes right now. Check back soon.' }}</p>
          </mat-card-content>
        </mat-card>
      }
    </section>
  `,
  styles: `
    .eyebrow { margin: 0 0 0.75rem; color: #397455; font-size: 0.8rem; font-weight: 750; letter-spacing: 0.12em; text-transform: uppercase; }
    .skill-banner { margin: 0 0 1.5rem; padding: 0.85rem 1rem; border-left: 4px solid #397455; border-radius: 0.25rem; background: #edf7ef; color: #28573d; }
    .filter-bar { display: grid; grid-template-columns: minmax(10rem, 1fr) minmax(10rem, 0.8fr) minmax(10rem, 0.8fr) auto; align-items: start; gap: 0 1rem; margin-bottom: 1.5rem; }
    .filter-actions { display: flex; gap: 0.5rem; padding-top: 0.5rem; }
    .results-heading { display: flex; justify-content: space-between; align-items: baseline; margin: 1.5rem 0 1rem; }
    .results-heading h2 { margin: 0; color: #173a2c; font-size: 1.45rem; }
    .results-heading span, .trail-name { color: #617168; }
    .error-banner { margin: 0 0 0.5rem; padding: 0.85rem 1rem; border-left: 4px solid #9c2525; background: #fff1f0; color: #9c2525; }
    .hike-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(min(100%, 20rem), 1fr)); gap: 1rem; }
    .hike-card { overflow: hidden; border: 1px solid #e3e8e4; }
    .card-accent { height: 0.5rem; background: linear-gradient(90deg, #397455, #b8cf9b); }
    mat-card-content { display: grid; gap: 0.65rem; padding: 1.25rem !important; }
    .badges { display: flex; flex-wrap: wrap; gap: 0.4rem; }
    .badge { padding: 0.15rem 0.6rem; border: 1px solid #658370; border-radius: 1rem; font-size: 0.78rem; font-weight: 600; color: #28573d; }
    .badge.full { border-color: #c7862b; color: #68460f; background: #fff8e9; }
    .badge.owner { border-color: #397455; background: #397455; color: #fff; }
    .badge.joined { border-color: #397455; background: #edf7ef; }
    .trail-name { margin: 0; font-size: 0.82rem; font-weight: 650; }
    h3 { margin: 0; color: #173a2c; font-size: 1.35rem; }
    .hike-description { min-height: 3rem; margin: 0; color: #536159; line-height: 1.5; }
    .hike-facts { display: grid; gap: 0.35rem; margin: 0.5rem 0; color: #36493d; font-size: 0.9rem; }
    .card-actions { display: flex; flex-wrap: wrap; align-items: center; gap: 0.5rem; }
    .empty-state { text-align: center; }
    @media (max-width: 900px) { .filter-bar { grid-template-columns: 1fr 1fr; } }
    @media (max-width: 600px) { .filter-bar { grid-template-columns: 1fr; } }
  `,
})
export class BrowseHikesPage implements OnDestroy {
  private readonly api = inject(HikesApi);
  private readonly signUpApi = inject(HikeApiService);
  private readonly auth = inject(AuthService);
  private readonly dialogs = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private request?: Subscription;

  protected trailName = '';
  protected date = '';
  protected difficulty: HikeDifficulty | '' = '';
  protected readonly difficultyOptions = DIFFICULTY_OPTIONS;

  protected readonly hikes = signal<HikeResult[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  /** Filters that produced the results currently on screen. */
  protected readonly hasFilters = signal(false);
  protected readonly isHiker = computed(() => this.auth.user()?.role === 'ROLE_HIKER');

  constructor() {
    this.load();
  }

  ngOnDestroy(): void {
    this.request?.unsubscribe();
  }

  protected load(): void {
    this.request?.unsubscribe();
    this.loading.set(true);
    this.error.set('');
    const filters = { trailName: this.trailName, date: this.date, difficulty: this.difficulty };
    this.hasFilters.set(Boolean(this.trailName.trim() || this.date || this.difficulty));
    this.request = this.api.search(filters).subscribe({
      next: (hikes) => {
        this.hikes.set(hikes);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.error.set(
          error instanceof HttpErrorResponse && error.status === 0
            ? 'Could not reach the server. Check that the backend is running and try again.'
            : 'Unable to load hikes. Please try again.',
        );
        this.loading.set(false);
      },
    });
  }

  protected search(): void {
    this.load();
  }

  protected reset(): void {
    this.trailName = '';
    this.date = '';
    this.difficulty = '';
    this.load();
  }

  protected action(hike: HikeResult): HikeAction {
    return hikeAction(hike, this.auth.user()?.role);
  }

  protected cancellable(hike: HikeResult): boolean {
    return canCancelHike(hike);
  }

  protected bookable(hike: HikeResult): boolean {
    return isBookable(hike);
  }

  protected openSignUp(hike: HikeResult, waitlist: boolean): void {
    this.dialogs
      .open(SignUpConfirmDialog, { data: { hike, waitlist } satisfies SignUpDialogData, width: '32rem' })
      .afterClosed()
      .subscribe((confirmed) => {
        if (confirmed) this.submitSignUp(hike, waitlist);
      });
  }

  private submitSignUp(hike: HikeResult, waitlist: boolean): void {
    this.signUpApi.signUp(hike.id).subscribe({
      next: (result) => {
        const message =
          result.signUpStatus === 'WAITLISTED'
            ? `You are on the waitlist at position ${result.waitlistPosition}.`
            : 'You are confirmed for this hike.';
        this.snackBar.open(message, 'Dismiss', { duration: 5000 });
        this.load();
      },
      error: (error: unknown) => {
        const body: unknown = error instanceof HttpErrorResponse ? error.error : null;
        const message =
          typeof body === 'object' &&
          body !== null &&
          'message' in body &&
          typeof body.message === 'string'
            ? body.message
            : 'Could not complete sign-up. Please try again.';
        this.snackBar.open(message, 'Dismiss', { duration: 5000 });
      },
    });
  }

  protected cancelHike(hike: HikeResult): void {
    this.dialogs
      .open(CancelHikeDialog, { data: { id: hike.id, title: hike.title }, width: '460px' })
      .afterClosed()
      .subscribe((cancelled) => {
        if (cancelled) {
          this.snackBar.open('Hike cancelled. Participant notifications have been queued.', 'Dismiss', { duration: 5000 });
          this.load();
        }
      });
  }

  protected label = difficultyLabel;
  protected duration = formatDuration;

  protected statusLabel(status: string): string {
    return status === 'FULL' ? 'Full · waitlist open' : status.charAt(0) + status.slice(1).toLowerCase();
  }
}
