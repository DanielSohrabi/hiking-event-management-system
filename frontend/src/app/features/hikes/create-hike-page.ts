import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { Router, RouterLink } from '@angular/router';
import { CreateHikeRequest, HikeManagementApi, TrailOption } from '../../api/hike-management-api.service';

@Component({
  imports: [FormsModule, MatButtonModule, MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule, RouterLink],
  template: `
    <section class="create-page">
      <h1 class="page-heading">Create Hike</h1>
      <p class="page-intro">Plan an outing for the club. Times are in Ottawa local time.</p>
      @if (error()) { <p class="error-banner" role="alert">{{ error() }}</p> }
      @if (loading()) { <p role="status">Loading trails…</p> }
      @else if (loadFailed()) { <button mat-button (click)="loadTrails()">Retry loading trails</button> }
      @else if (!trails().length) { <p>No cached trails are available. Please try again later.</p> }
      @else {
        <mat-card><mat-card-content>
          <form #form="ngForm" (ngSubmit)="submit(form)">
            <mat-form-field appearance="outline">
              <mat-label>Search trails</mat-label>
              <input matInput name="trailSearch" [ngModel]="search()" (ngModelChange)="search.set($event)" />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>NCC Trail</mat-label>
              <mat-select name="trailId" [ngModel]="trailId()" (ngModelChange)="trailId.set($event)" required>
                @for (trail of filteredTrails(); track trail.id) {
                  <mat-option [value]="trail.id">{{ trail.name }}</mat-option>
                }
              </mat-select>
            </mat-form-field>
            @if (selectedTrail(); as trail) {
              <div class="trail-summary">
                <strong>{{ trail.name }}</strong>
                <p>Difficulty: {{ trail.difficulty.replaceAll('_', ' ') }} · Open season: {{ trail.openSeason }}</p>
                <p>Meeting point: {{ trail.latitude }}, {{ trail.longitude }}</p>
                @if (!trail.hikingPermitted) { <p role="alert">Hiking is not permitted on this trail.</p> }
              </div>
            }
            <mat-form-field appearance="outline"><mat-label>Title</mat-label>
              <input matInput name="title" [(ngModel)]="model.title" required maxlength="255" />
            </mat-form-field>
            <mat-form-field appearance="outline"><mat-label>Description</mat-label>
              <textarea matInput name="description" [(ngModel)]="model.description" required rows="3"></textarea>
            </mat-form-field>
            <div class="form-row">
              <mat-form-field appearance="outline"><mat-label>Start date</mat-label>
                <input matInput type="date" name="startDate" [(ngModel)]="model.startDate" required />
              </mat-form-field>
              <mat-form-field appearance="outline"><mat-label>Start time</mat-label>
                <input matInput type="time" name="startTime" [(ngModel)]="model.startTime" required />
              </mat-form-field>
              <mat-form-field appearance="outline"><mat-label>Expected duration (minutes)</mat-label>
                <input matInput type="number" name="duration" [(ngModel)]="model.durationMinutes" min="1" step="1" required />
              </mat-form-field>
            </div>
            <div class="form-row">
              <mat-form-field appearance="outline"><mat-label>Registration deadline</mat-label>
                <input matInput type="datetime-local" name="deadline" [(ngModel)]="model.registrationDeadline" required />
                <mat-hint>Before the hike, by no more than two weeks.</mat-hint>
              </mat-form-field>
              <mat-form-field appearance="outline"><mat-label>Capacity</mat-label>
                <input matInput type="number" name="capacity" [(ngModel)]="model.capacity" min="1" step="1" required />
              </mat-form-field>
            </div>
            <div class="form-actions">
              <button mat-flat-button type="submit" [disabled]="saving() || form.invalid || !selectedTrail()?.hikingPermitted">{{ saving() ? 'Creating…' : 'Create Hike' }}</button>
              <a mat-button routerLink="/my-hikes">Cancel</a>
            </div>
          </form>
        </mat-card-content></mat-card>
      }
    </section>
  `,
  styleUrl: './hike-management.css',
})
export class CreateHikePage {
  private readonly api = inject(HikeManagementApi);
  private readonly router = inject(Router);
  readonly trails = signal<TrailOption[]>([]);
  readonly search = signal('');
  readonly trailId = signal('');
  readonly loading = signal(true);
  readonly loadFailed = signal(false);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly selectedTrail = computed(() => this.trails().find((trail) => trail.id === this.trailId()));
  readonly filteredTrails = computed(() => this.trails().filter((trail) =>
    trail.id === this.trailId() || trail.name.toLowerCase().includes(this.search().trim().toLowerCase())));
  readonly model: Omit<CreateHikeRequest, 'trailId'> = {
    title: '', description: '', startDate: '', startTime: '', durationMinutes: 120, registrationDeadline: '', capacity: 12,
  };

  constructor() { this.loadTrails(); }

  loadTrails(): void {
    this.loading.set(true); this.loadFailed.set(false); this.error.set('');
    this.api.trails().subscribe({
      next: (trails) => { this.trails.set(trails); this.loading.set(false); },
      error: (error: HttpErrorResponse) => {
        this.error.set(error.error?.message ?? 'Unable to load trails. Please try again.');
        this.loadFailed.set(true); this.loading.set(false);
      },
    });
  }

  submit(form: NgForm): void {
    if (form.invalid || this.saving() || !this.selectedTrail()?.hikingPermitted) return;
    this.saving.set(true); this.error.set('');
    this.api.create({ ...this.model, trailId: this.trailId() }).subscribe({
      next: (result) => { void this.router.navigate(['/my-hikes'], { queryParams: { created: result.id } }); },
      error: (error: HttpErrorResponse) => {
        this.error.set(error.error?.message ?? 'Unable to create the hike. Please try again.');
        this.saving.set(false);
      },
    });
  }
}
