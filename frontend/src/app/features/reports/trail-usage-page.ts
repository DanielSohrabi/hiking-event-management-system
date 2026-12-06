import { DatePipe } from '@angular/common';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { apiErrorMessage } from '../../api/hike-management-api.service';
import { ReportTrail, TrailUsageApi, TrailUsageReport } from '../../api/trail-usage-api.service';

@Component({
  selector: 'app-trail-usage-page',
  imports: [DatePipe, ReactiveFormsModule, MatButtonModule, MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule],
  templateUrl: './trail-usage-page.html',
  styleUrl: './trail-usage-page.css',
})
export class TrailUsagePage {
  private readonly api = inject(TrailUsageApi);
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  readonly trails = signal<ReportTrail[]>([]);
  readonly loadingTrails = signal(true);
  readonly trailError = signal('');
  readonly errorMessage = signal('');
  readonly generating = signal(false);
  readonly report = signal<TrailUsageReport | null>(null);
  readonly form = this.fb.group({
    trailId: ['', Validators.required],
    startDate: ['', Validators.required],
    endDate: ['', Validators.required],
  }, { validators: (control) => {
    const { startDate, endDate } = control.value;
    return startDate && endDate && startDate > endDate ? { dateOrder: true } : null;
  } });

  constructor() {
    this.loadTrails();
    this.form.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.report.set(null);
      this.errorMessage.set('');
    });
  }

  loadTrails(): void {
    this.loadingTrails.set(true);
    this.trailError.set('');
    this.api.trails().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (trails) => { this.trails.set(trails); this.loadingTrails.set(false); },
      error: (error) => {
        this.trailError.set(apiErrorMessage(error, 'Could not load trails. Please try again.'));
        this.loadingTrails.set(false);
      },
    });
  }

  generate(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid || this.generating() || this.loadingTrails() || this.trailError()) return;
    const query = this.form.getRawValue();
    this.report.set(null);
    this.errorMessage.set('');
    this.generating.set(true);
    this.form.disable({ emitEvent: false });
    this.api.generate(query).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (report) => { this.report.set(report); this.finish(); },
      error: (error) => {
        this.errorMessage.set(apiErrorMessage(error, 'Could not generate the report. Please try again.'));
        this.finish();
      },
    });
  }

  private finish(): void {
    this.generating.set(false);
    this.form.enable({ emitEvent: false });
  }
}
