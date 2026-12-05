import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, forwardRef, inject, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import {
  MatDialog,
  MatDialogModule,
  MatDialogRef,
  MAT_DIALOG_DATA,
} from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ActivatedRoute, RouterLink } from '@angular/router';
import {
  HikeApiService,
  HikeBrowseResponse,
  HikeSignUpState,
  SignUpHikeResponse,
} from '../../api/hike-api.service';
import { AuthService } from '../../auth';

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
    RouterLink,
    forwardRef(() => HikeSignUpAction),
  ],
  template: `
    <section>
      <p class="eyebrow">Find your next outing</p>
      <h1 class="page-heading">Hikes worth getting out for.</h1>
      <p class="page-intro">
        Explore guided hikes across Gatineau Park, compare trail difficulty, and find a date that
        works for you.
      </p>

      <form class="filter-bar" (ngSubmit)="$event.preventDefault()">
        <mat-form-field appearance="outline">
          <mat-label>Search trail or hike</mat-label>
          <input
            matInput
            name="trailFilter"
            [(ngModel)]="trailFilter"
            placeholder="e.g. Pink Lake"
          />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Difficulty</mat-label>
          <mat-select name="difficultyFilter" [(ngModel)]="difficultyFilter">
            <mat-option value="">Any difficulty</mat-option>
            @for (difficulty of difficultyLevels; track difficulty) {
              <mat-option [value]="difficulty.value">{{ difficulty.label }}</mat-option>
            }
          </mat-select>
        </mat-form-field>
        <button mat-button type="button" (click)="clearFilters()">Clear filters</button>
      </form>

      <div class="results-heading">
        <h2>Upcoming hikes</h2>
        <span>{{ filteredHikes.length }} hikes</span>
      </div>
      @if (loading()) {
        <p role="status" aria-live="polite">Loading available hikes…</p>
      } @else if (errorMessage()) {
        <div class="error-banner" role="alert">
          <p>{{ errorMessage() }}</p>
          <button mat-button type="button" (click)="loadHikes()">Try again</button>
        </div>
      } @else if (filteredHikes.length) {
        <div class="hike-grid">
          @for (hike of filteredHikes; track hike.id) {
            <mat-card class="hike-card">
              <div class="card-accent" aria-hidden="true"></div>
              <mat-card-content>
                <p class="trail-name">{{ hike.trailName }}</p>
                <h3>{{ hike.title }}</h3>
                <p class="hike-description">{{ hike.description }}</p>
                <div class="hike-facts">
                  <span>{{ hike.startDate | date: 'EEE, MMM d · h:mm a' }}</span>
                  <span
                    >{{ formatDuration(hike.durationMinutes) }} ·
                    {{ displayDifficulty(hike.difficulty) }}</span
                  >
                  <span>{{ availability(hike) }}</span>
                </div>
                <div class="card-actions">
                  <a mat-button [routerLink]="['/hikes', hike.id]">View details</a>
                  <app-hike-sign-up-action
                    [hike]="hike"
                    (signUpCompleted)="updateHike(hike.id, $event)"
                  />
                </div>
              </mat-card-content>
            </mat-card>
          }
        </div>
      } @else {
        <mat-card class="empty-state">
          <mat-card-content>
            <h3>No matching hikes</h3>
            <p>
              {{
                hikes().length
                  ? 'Try a different trail name or difficulty.'
                  : 'There are no open hikes available right now. Please check back soon.'
              }}
            </p>
          </mat-card-content>
        </mat-card>
      }
    </section>
  `,
  styles: `
    .eyebrow {
      margin: 0 0 0.75rem;
      color: #397455;
      font-size: 0.8rem;
      font-weight: 750;
      letter-spacing: 0.12em;
      text-transform: uppercase;
    }
    .filter-bar {
      display: grid;
      grid-template-columns: minmax(12rem, 1fr) minmax(12rem, 0.7fr) auto;
      align-items: start;
      gap: 1rem;
      margin-bottom: 1.5rem;
    }
    .results-heading {
      display: flex;
      justify-content: space-between;
      align-items: baseline;
      margin: 1.5rem 0 1rem;
    }
    .results-heading h2 {
      margin: 0;
      color: #173a2c;
      font-size: 1.45rem;
    }
    .results-heading span,
    .trail-name {
      color: #617168;
    }
    .hike-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(min(100%, 20rem), 1fr));
      gap: 1rem;
    }
    .hike-card {
      overflow: hidden;
      border: 1px solid #e3e8e4;
    }
    .card-accent {
      height: 0.5rem;
      background: linear-gradient(90deg, #397455, #b8cf9b);
    }
    mat-card-content {
      display: grid;
      gap: 0.65rem;
      padding: 1.25rem !important;
    }
    .trail-name {
      margin: 0;
      font-size: 0.82rem;
      font-weight: 650;
    }
    h3 {
      margin: 0;
      color: #173a2c;
      font-size: 1.35rem;
    }
    .hike-description {
      min-height: 3rem;
      margin: 0;
      color: #536159;
      line-height: 1.5;
    }
    .hike-facts {
      display: grid;
      gap: 0.35rem;
      margin: 0.5rem 0;
      color: #36493d;
      font-size: 0.9rem;
    }
    .card-actions {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      gap: 0.5rem;
    }
    .empty-state {
      text-align: center;
    }
    .error-banner {
      padding: 0.75rem 1rem;
      border-left: 4px solid #a32d25;
      background: #fff0ef;
      color: #76251f;
    }
    .error-banner p {
      margin: 0;
    }
    @media (max-width: 700px) {
      .filter-bar {
        grid-template-columns: 1fr;
        gap: 0;
      }
    }
  `,
})
export class BrowseHikesPage {
  private readonly api = inject(HikeApiService);
  protected readonly hikes = signal<HikeBrowseResponse[]>([]);
  protected readonly loading = signal(true);
  protected readonly errorMessage = signal('');
  protected trailFilter = '';
  protected difficultyFilter = '';
  protected readonly difficultyLevels = [
    { value: 'EASY', label: 'Easy' },
    { value: 'MODERATE', label: 'Moderate' },
    { value: 'DIFFICULT', label: 'Difficult' },
    { value: 'MOST_DIFFICULT', label: 'Most difficult' },
  ];

  constructor() {
    this.loadHikes();
  }

  protected get filteredHikes(): HikeBrowseResponse[] {
    const trail = this.trailFilter.trim().toLowerCase();
    return this.hikes().filter(
      (hike) =>
        hike.trailName.toLowerCase().includes(trail) &&
        (!this.difficultyFilter || hike.difficulty === this.difficultyFilter),
    );
  }

  protected loadHikes(): void {
    this.loading.set(true);
    this.errorMessage.set('');
    this.api.browse().subscribe({
      next: (hikes) => {
        this.hikes.set(hikes);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.errorMessage.set(
          apiErrorMessage(error, 'Could not load hikes. Check your connection and try again.'),
        );
        this.loading.set(false);
      },
    });
  }

  protected updateHike(id: string, result: SignUpHikeResponse): void {
    this.hikes.update((hikes) =>
      hikes.map((hike) =>
        hike.id !== id
          ? hike
          : {
              ...hike,
              remainingSpots:
                result.signUpStatus === 'CONFIRMED'
                  ? Math.max(0, hike.remainingSpots - 1)
                  : hike.remainingSpots,
              status: result.hikeStatus,
              userSignUpStatus: result.signUpStatus,
              userWaitlistPosition: result.waitlistPosition,
            },
      ),
    );
  }

  protected clearFilters(): void {
    this.trailFilter = '';
    this.difficultyFilter = '';
  }

  protected formatDuration(minutes: number): string {
    const hours = Math.floor(minutes / 60);
    const remainingMinutes = minutes % 60;
    if (hours === 0) return `${remainingMinutes} min`;
    return remainingMinutes === 0 ? `${hours} hr` : `${hours} hr ${remainingMinutes} min`;
  }

  protected displayDifficulty(difficulty: string): string {
    return difficulty
      .replaceAll('_', ' ')
      .toLowerCase()
      .replace(/\b\w/g, (letter) => letter.toUpperCase());
  }

  protected availability(hike: HikeBrowseResponse): string {
    return hike.status === 'FULL' ? 'Waitlist open' : `${hike.remainingSpots} spots remaining`;
  }
}

@Component({
  selector: 'app-hike-detail-page',
  imports: [
    DatePipe,
    MatButtonModule,
    MatCardModule,
    MatDialogModule,
    RouterLink,
    forwardRef(() => HikeSignUpAction),
  ],
  template: `
    <a class="back-link" routerLink="/hikes">All hikes</a>
    @if (loading()) {
      <p role="status" aria-live="polite">Loading hike details…</p>
    } @else if (errorMessage()) {
      <div class="error-banner" role="alert">{{ errorMessage() }}</div>
      <a mat-flat-button color="primary" routerLink="/hikes">Browse available hikes</a>
    } @else if (hike(); as selectedHike) {
      <p class="eyebrow">{{ selectedHike.trailName }}</p>
      <h1 class="page-heading">{{ selectedHike.title }}</h1>
      <p class="page-intro">{{ selectedHike.description }}</p>
      <mat-card class="detail-card">
        <mat-card-content>
          <h2>Hike details</h2>
          <dl>
            <dt>Date and time</dt>
            <dd>{{ selectedHike.startDate | date: 'EEEE, MMMM d, y · h:mm a' }}</dd>
            <dt>Registration deadline</dt>
            <dd>{{ selectedHike.registrationDeadline | date: 'MMM d, y · h:mm a' }}</dd>
            <dt>Duration</dt>
            <dd>{{ formatDuration(selectedHike.durationMinutes) }}</dd>
            <dt>Difficulty</dt>
            <dd>{{ displayDifficulty(selectedHike.difficulty) }}</dd>
            <dt>Meeting point</dt>
            <dd>{{ selectedHike.latitude }}, {{ selectedHike.longitude }}</dd>
            <dt>Availability</dt>
            <dd>
              {{
                selectedHike.status === 'FULL'
                  ? 'Waitlist available'
                  : selectedHike.remainingSpots + ' spots remaining'
              }}
            </dd>
          </dl>
          <app-hike-sign-up-action [hike]="selectedHike" (signUpCompleted)="updateHike($event)" />
        </mat-card-content>
      </mat-card>
    }
  `,
  styles: `
    .back-link {
      display: inline-block;
      min-height: 44px;
      margin-bottom: 1rem;
      padding-top: 0.5rem;
      color: #397455;
      text-decoration: none;
    }
    .eyebrow {
      margin: 0 0 0.75rem;
      color: #397455;
      font-size: 0.8rem;
      font-weight: 750;
      letter-spacing: 0.12em;
      text-transform: uppercase;
    }
    .detail-card {
      max-width: 48rem;
      border: 1px solid #e3e8e4;
    }
    mat-card-content {
      padding: 1.5rem !important;
    }
    h2 {
      margin-top: 0;
      color: #173a2c;
    }
    dl {
      display: grid;
      grid-template-columns: minmax(10rem, 0.4fr) 1fr;
      gap: 0.8rem 1rem;
    }
    dt {
      color: #617168;
    }
    dd {
      margin: 0;
      font-weight: 600;
    }
    .error-banner {
      margin-bottom: 1rem;
      padding: 0.75rem 1rem;
      border-left: 4px solid #a32d25;
      background: #fff0ef;
      color: #76251f;
    }
    @media (max-width: 520px) {
      dl {
        grid-template-columns: 1fr;
        gap: 0.25rem;
      }
      dd {
        margin-bottom: 0.75rem;
      }
    }
  `,
})
export class HikeDetailPage {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(HikeApiService);
  protected readonly hike = signal<HikeBrowseResponse | null>(null);
  protected readonly loading = signal(true);
  protected readonly errorMessage = signal('');

  constructor() {
    const hikeId = this.route.snapshot.paramMap.get('id');
    if (!hikeId) {
      this.errorMessage.set('This hike could not be found.');
      this.loading.set(false);
      return;
    }

    this.api.get(hikeId).subscribe({
      next: (hike) => {
        this.hike.set(hike);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.errorMessage.set(apiErrorMessage(error, 'This hike is not available for sign-up.'));
        this.loading.set(false);
      },
    });
  }

  protected updateHike(result: SignUpHikeResponse): void {
    this.hike.update((hike) =>
      hike === null
        ? null
        : {
            ...hike,
            remainingSpots:
              result.signUpStatus === 'CONFIRMED'
                ? Math.max(0, hike.remainingSpots - 1)
                : hike.remainingSpots,
            status: result.hikeStatus,
          },
    );
  }

  protected formatDuration(minutes: number): string {
    const hours = Math.floor(minutes / 60);
    const remainingMinutes = minutes % 60;
    if (hours === 0) return `${remainingMinutes} min`;
    return remainingMinutes === 0 ? `${hours} hr` : `${hours} hr ${remainingMinutes} min`;
  }

  protected displayDifficulty(difficulty: string): string {
    return difficulty
      .replaceAll('_', ' ')
      .toLowerCase()
      .replace(/\b\w/g, (letter) => letter.toUpperCase());
  }
}

@Component({
  selector: 'app-hike-sign-up-action',
  imports: [MatButtonModule, MatDialogModule, RouterLink],
  template: `
    @if (displayedSignup(); as result) {
      <p class="success-banner" role="status" aria-live="polite">
        @if (result.signUpStatus === 'CONFIRMED') {
          You are confirmed for this hike.
        } @else {
          You are on the waitlist{{
            result.waitlistPosition !== null ? ' at position ' + result.waitlistPosition : ''
          }}.
        }
      </p>
    } @else {
      @if (auth.user()?.role === 'ROLE_HIKER') {
        <button mat-flat-button color="primary" type="button" (click)="openConfirmation()">
          {{ hike().status === 'FULL' ? 'Join waitlist' : 'Sign up' }}
        </button>
      } @else if (!auth.loggedIn()) {
        <a
          mat-flat-button
          color="primary"
          [routerLink]="['/sign-in']"
          [queryParams]="{ returnUrl: '/hikes/' + hike().id }"
        >
          Sign in to sign up
        </a>
      } @else {
        <span class="role-note">Sign-up is available to hiker accounts.</span>
      }
    }
  `,
  styles: `
    :host {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      gap: 0.5rem;
    }
    .role-note {
      color: #617168;
      font-size: 0.9rem;
    }
    .success-banner {
      flex-basis: 100%;
      margin: 0;
      padding: 0.75rem 1rem;
      border-left: 4px solid #397455;
      background: #edf7ef;
      color: #28573d;
    }
  `,
})
export class HikeSignUpAction {
  readonly hike = input.required<HikeBrowseResponse>();
  readonly signUpCompleted = output<SignUpHikeResponse>();
  protected readonly auth = inject(AuthService);
  private readonly dialog = inject(MatDialog);
  protected readonly completed = signal<SignUpHikeResponse | null>(null);

  protected displayedSignup(): HikeSignUpState | null {
    const completed = this.completed();
    if (completed) return completed;

    const hike = this.hike();
    return hike.userSignUpStatus
      ? {
          signUpStatus: hike.userSignUpStatus,
          waitlistPosition: hike.userWaitlistPosition,
        }
      : null;
  }

  protected openConfirmation(): void {
    this.dialog
      .open(HikeSignUpConfirmationDialog, {
        width: 'min(92vw, 36rem)',
        maxHeight: '90vh',
        disableClose: true,
        data: this.hike(),
      })
      .afterClosed()
      .subscribe((result: SignUpHikeResponse | undefined) => {
        if (!result) return;
        this.completed.set(result);
        this.signUpCompleted.emit(result);
      });
  }
}

@Component({
  selector: 'app-hike-sign-up-confirmation-dialog',
  imports: [DatePipe, MatButtonModule, MatDialogModule],
  template: `
    <h2 mat-dialog-title>{{ data.status === 'FULL' ? 'Join Waitlist' : 'Confirm Sign Up' }}</h2>
    <mat-dialog-content>
      <div class="hike-summary">
        <strong>{{ data.title }}</strong>
        <span>{{ data.trailName }} · {{ data.startDate | date: 'EEE, MMM d · h:mm a' }}</span>
        <span>Meeting point: {{ data.latitude }}, {{ data.longitude }}</span>
      </div>
      <p class="dialog-note">
        {{
          data.status === 'FULL'
            ? 'This hike is full. Confirm to join the waitlist.'
            : 'Confirm your sign-up. If the last spot is taken before your request is processed, you will be added to the waitlist.'
        }}
      </p>
      @if (errorMessage()) {
        <p class="dialog-error" role="alert">{{ errorMessage() }}</p>
      }
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button type="button" [disabled]="saving()" (click)="close()">Close</button>
      <button
        mat-flat-button
        color="primary"
        type="button"
        [disabled]="saving()"
        (click)="confirm()"
      >
        {{ saving() ? 'Submitting…' : data.status === 'FULL' ? 'Join Waitlist' : 'Confirm' }}
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    .hike-summary {
      display: grid;
      gap: 0.4rem;
      padding: 1rem;
      border: 1px solid #d8e2da;
      border-radius: 0.5rem;
      background: #f5f8f5;
      color: #173a2c;
    }
    .hike-summary span,
    .dialog-note {
      color: #536159;
      line-height: 1.5;
    }
    .dialog-note {
      margin: 1rem 0 0;
    }
    .dialog-error {
      margin: 1rem 0 0;
      padding: 0.75rem 1rem;
      border-left: 4px solid #a32d25;
      background: #fff0ef;
      color: #76251f;
    }
  `,
})
export class HikeSignUpConfirmationDialog {
  protected readonly data = inject<HikeBrowseResponse>(MAT_DIALOG_DATA);
  private readonly api = inject(HikeApiService);
  private readonly dialogRef = inject(
    MatDialogRef<HikeSignUpConfirmationDialog, SignUpHikeResponse>,
  );
  protected readonly saving = signal(false);
  protected readonly errorMessage = signal('');

  protected confirm(): void {
    if (this.saving()) return;
    this.saving.set(true);
    this.errorMessage.set('');
    this.api.signUp(this.data.id).subscribe({
      next: (result) => this.dialogRef.close(result),
      error: (error: unknown) => {
        this.errorMessage.set(
          apiErrorMessage(error, 'Could not complete sign-up. Please try again.'),
        );
        this.saving.set(false);
      },
    });
  }

  protected close(): void {
    this.dialogRef.close();
  }
}

function apiErrorMessage(error: unknown, fallback: string): string {
  if (error instanceof HttpErrorResponse) {
    const body: unknown = error.error;
    if (
      typeof body === 'object' &&
      body !== null &&
      'message' in body &&
      typeof body.message === 'string'
    ) {
      return body.message;
    }
    if (error.status === 401) return 'Your session expired. Close this dialog and sign in again.';
    if (error.status === 0)
      return 'Could not reach the server. Check your connection and try again.';
  }
  return fallback;
}
