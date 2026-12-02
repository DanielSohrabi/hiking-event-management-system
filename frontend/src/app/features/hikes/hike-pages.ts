import { DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ActivatedRoute, RouterLink } from '@angular/router';

interface HikePreview {
  id: string;
  name: string;
  trail: string;
  date: string;
  duration: string;
  difficulty: string;
  spotsRemaining: number;
  meetingPoint: string;
  description: string;
}

const HIKES: HikePreview[] = [
  {
    id: 'pink-lake',
    name: 'Pink Lake Lookout',
    trail: 'Pink Lake Trail',
    date: '2027-05-16T09:00:00',
    duration: '3 hours',
    difficulty: 'Moderate',
    spotsRemaining: 6,
    meetingPoint: 'Pink Lake parking lot',
    description: 'A scenic loop through forested hills with a lookout over the turquoise lake.',
  },
  {
    id: 'king-mountain',
    name: 'King Mountain Ridge',
    trail: 'King Mountain Trail',
    date: '2027-05-23T08:30:00',
    duration: '4 hours',
    difficulty: 'Difficult',
    spotsRemaining: 2,
    meetingPoint: 'P7 parking area',
    description: 'A rewarding climb to one of the park’s best-known ridge viewpoints.',
  },
  {
    id: 'macleans-creek',
    name: 'Maclean Creek Wander',
    trail: 'Maclean Creek Trail',
    date: '2027-05-30T10:00:00',
    duration: '2 hours',
    difficulty: 'Easy',
    spotsRemaining: 10,
    meetingPoint: 'Maclean Creek picnic area',
    description: 'A relaxed woodland walk following the creek through a quiet section of the park.',
  },
];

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
  ],
  template: `
    <section>
      <p class="eyebrow">Find your next outing</p>
      <h1 class="page-heading">Hikes worth getting out for.</h1>
      <p class="page-intro">Explore guided hikes across Gatineau Park, compare trail difficulty, and find a date that works for you.</p>
      <p class="preview-notice">Preview only: these example hikes will be replaced by live results when the browse API is connected.</p>

      <form class="filter-bar" (ngSubmit)="$event.preventDefault()">
        <mat-form-field appearance="outline">
          <mat-label>Search trail or hike</mat-label>
          <input matInput name="trailFilter" [(ngModel)]="trailFilter" placeholder="e.g. Pink Lake" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Difficulty</mat-label>
          <mat-select name="difficultyFilter" [(ngModel)]="difficultyFilter">
            <mat-option value="">Any difficulty</mat-option>
            @for (difficulty of difficultyLevels; track difficulty) {
              <mat-option [value]="difficulty">{{ difficulty }}</mat-option>
            }
          </mat-select>
        </mat-form-field>
        <button mat-button type="button" (click)="clearFilters()">Clear filters</button>
      </form>

      <div class="results-heading">
        <h2>Upcoming hikes</h2>
        <span>{{ filteredHikes.length }} hikes</span>
      </div>
      @if (filteredHikes.length) {
        <div class="hike-grid">
          @for (hike of filteredHikes; track hike.id) {
            <mat-card class="hike-card">
              <div class="card-accent" aria-hidden="true"></div>
              <mat-card-content>
                <p class="trail-name">{{ hike.trail }}</p>
                <h3>{{ hike.name }}</h3>
                <p class="hike-description">{{ hike.description }}</p>
                <div class="hike-facts">
                  <span>{{ hike.date | date: 'EEE, MMM d · h:mm a' }}</span>
                  <span>{{ hike.duration }} · {{ hike.difficulty }}</span>
                  <span>{{ hike.spotsRemaining }} spots remaining</span>
                </div>
                <a mat-flat-button color="primary" [routerLink]="['/hikes', hike.id]">View hike</a>
              </mat-card-content>
            </mat-card>
          }
        </div>
      } @else {
        <mat-card class="empty-state">
          <mat-card-content>
            <h3>No matching hikes</h3>
            <p>Try a different trail name or difficulty.</p>
          </mat-card-content>
        </mat-card>
      }
    </section>
  `,
  styles: `
    .eyebrow { margin: 0 0 0.75rem; color: #397455; font-size: 0.8rem; font-weight: 750; letter-spacing: 0.12em; text-transform: uppercase; }
    .filter-bar { display: grid; grid-template-columns: minmax(12rem, 1fr) minmax(12rem, 0.7fr) auto; align-items: start; gap: 1rem; margin-bottom: 1.5rem; }
    .results-heading { display: flex; justify-content: space-between; align-items: baseline; margin: 1.5rem 0 1rem; }
    .results-heading h2 { margin: 0; color: #173a2c; font-size: 1.45rem; }
    .results-heading span, .trail-name { color: #617168; }
    .hike-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(min(100%, 20rem), 1fr)); gap: 1rem; }
    .hike-card { overflow: hidden; border: 1px solid #e3e8e4; }
    .card-accent { height: 0.5rem; background: linear-gradient(90deg, #397455, #b8cf9b); }
    mat-card-content { display: grid; gap: 0.65rem; padding: 1.25rem !important; }
    .trail-name { margin: 0; font-size: 0.82rem; font-weight: 650; }
    h3 { margin: 0; color: #173a2c; font-size: 1.35rem; }
    .hike-description { min-height: 3rem; margin: 0; color: #536159; line-height: 1.5; }
    .hike-facts { display: grid; gap: 0.35rem; margin: 0.5rem 0; color: #36493d; font-size: 0.9rem; }
    .hike-card a { justify-self: start; }
    .empty-state { text-align: center; }
    @media (max-width: 700px) { .filter-bar { grid-template-columns: 1fr; gap: 0; } }
  `,
})
export class BrowseHikesPage {
  protected trailFilter = '';
  protected difficultyFilter = '';
  protected readonly difficultyLevels = ['Easy', 'Moderate', 'Difficult'];

  protected get filteredHikes(): HikePreview[] {
    const trail = this.trailFilter.trim().toLowerCase();
    const difficulty = this.difficultyFilter.trim().toLowerCase();
    return HIKES.filter((hike) =>
      hike.trail.toLowerCase().includes(trail) &&
      hike.difficulty.toLowerCase().includes(difficulty),
    );
  }

  protected clearFilters(): void {
    this.trailFilter = '';
    this.difficultyFilter = '';
  }
}

@Component({
  selector: 'app-hike-detail-page',
  imports: [DatePipe, MatButtonModule, MatCardModule, MatSnackBarModule, RouterLink],
  template: `
    @if (hike; as selectedHike) {
      <a class="back-link" routerLink="/hikes">← All hikes</a>
      <p class="eyebrow">{{ selectedHike.trail }}</p>
      <h1 class="page-heading">{{ selectedHike.name }}</h1>
      <p class="page-intro">{{ selectedHike.description }}</p>
      <p class="preview-notice">Preview only: hike details and sign-up actions are not connected to the backend yet.</p>
      <mat-card class="detail-card">
        <mat-card-content>
          <h2>Hike details</h2>
          <dl>
            <dt>Date and time</dt><dd>{{ selectedHike.date | date: 'EEEE, MMMM d, y · h:mm a' }}</dd>
            <dt>Duration</dt><dd>{{ selectedHike.duration }}</dd>
            <dt>Difficulty</dt><dd>{{ selectedHike.difficulty }}</dd>
            <dt>Meeting point</dt><dd>{{ selectedHike.meetingPoint }}</dd>
            <dt>Availability</dt><dd>{{ selectedHike.spotsRemaining }} spots remaining</dd>
          </dl>
          <div class="form-actions">
            <button mat-flat-button color="primary" type="button" (click)="showPendingNotice('Sign-up')">Sign up for this hike</button>
            <button mat-button type="button" (click)="showPendingNotice('Cancellation')">Cancel sign-up</button>
          </div>
        </mat-card-content>
      </mat-card>
    } @else {
      <h1 class="page-heading">Hike not found</h1>
      <p class="page-intro">This hike may have been removed or the link may be incorrect.</p>
      <a mat-flat-button color="primary" routerLink="/hikes">Browse hikes</a>
    }
  `,
  styles: `
    .back-link { display: inline-block; margin-bottom: 2rem; color: #397455; text-decoration: none; }
    .eyebrow { margin: 0 0 0.75rem; color: #397455; font-size: 0.8rem; font-weight: 750; letter-spacing: 0.12em; text-transform: uppercase; }
    .detail-card { max-width: 48rem; border: 1px solid #e3e8e4; }
    mat-card-content { padding: 1.5rem !important; }
    h2 { margin-top: 0; color: #173a2c; }
    dl { display: grid; grid-template-columns: minmax(9rem, 0.4fr) 1fr; gap: 0.8rem 1rem; }
    dt { color: #617168; }
    dd { margin: 0; font-weight: 600; }
    @media (max-width: 520px) { dl { grid-template-columns: 1fr; gap: 0.25rem; } dd { margin-bottom: 0.75rem; } }
  `,
})
export class HikeDetailPage {
  private readonly route = inject(ActivatedRoute);
  private readonly snackBar = inject(MatSnackBar);

  protected get hike(): HikePreview | undefined {
    const id = this.route.snapshot.paramMap.get('id');
    return HIKES.find((candidate) => candidate.id === id);
  }

  protected showPendingNotice(action: string): void {
    this.snackBar.open(`${action} is not connected yet. No changes were submitted.`, 'Dismiss', { duration: 5000 });
  }
}
