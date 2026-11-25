import { TitleCasePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';

@Component({
  selector: 'app-hiker-profile-page',
  imports: [
    FormsModule,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatSnackBarModule,
    TitleCasePipe,
  ],
  template: `
    <section>
      <p class="eyebrow">Your account</p>
      <h1 class="page-heading">Hiker profile</h1>
      <p class="page-intro">Keep your contact details and emergency information up to date.</p>
      <p class="preview-notice">Preview only: profile data is not loaded or saved until the profile API and authentication are connected.</p>

      <mat-card class="profile-card">
        <mat-card-content>
          <form (ngSubmit)="showPendingNotice()">
            <h2>Personal information</h2>
            <div class="form-grid">
              <mat-form-field appearance="outline">
                <mat-label>First name</mat-label>
                <input matInput name="firstName" autocomplete="given-name" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Last name</mat-label>
                <input matInput name="lastName" autocomplete="family-name" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Email address</mat-label>
                <input matInput type="email" name="email" autocomplete="email" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Phone number</mat-label>
                <input matInput type="tel" name="phoneNumber" autocomplete="tel" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Date of birth</mat-label>
                <input matInput type="date" name="dateOfBirth" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Skill level</mat-label>
                <mat-select name="skillLevel">
                  @for (level of skillLevels; track level) {
                    <mat-option [value]="level">{{ level | titlecase }}</mat-option>
                  }
                </mat-select>
              </mat-form-field>
            </div>

            <h2>Home address</h2>
            <div class="form-grid">
              <mat-form-field appearance="outline">
                <mat-label>Street</mat-label>
                <input matInput name="street" autocomplete="street-address" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>City</mat-label>
                <input matInput name="city" autocomplete="address-level2" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Province</mat-label>
                <input matInput name="province" autocomplete="address-level1" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Postal code</mat-label>
                <input matInput name="postalCode" autocomplete="postal-code" />
              </mat-form-field>
            </div>

            <h2>Emergency contact</h2>
            <div class="form-grid">
              <mat-form-field appearance="outline">
                <mat-label>Contact name</mat-label>
                <input matInput name="emergencyContactName" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Contact phone</mat-label>
                <input matInput type="tel" name="emergencyContactPhone" />
              </mat-form-field>
            </div>

            <div class="form-actions">
              <button mat-flat-button color="primary" type="submit">Save changes</button>
            </div>
          </form>
        </mat-card-content>
      </mat-card>

      <h2 class="section-title">Membership and upcoming hikes</h2>
      <p class="muted-copy">Membership status and registered hikes will appear here when the profile API is connected.</p>
    </section>
  `,
  styles: `
    .eyebrow { margin: 0 0 0.75rem; color: #397455; font-size: 0.8rem; font-weight: 750; letter-spacing: 0.12em; text-transform: uppercase; }
    .profile-card { max-width: 58rem; border: 1px solid #e3e8e4; }
    mat-card-content { padding: 1.5rem !important; }
    h2 { margin: 0.5rem 0 1rem; color: #173a2c; font-size: 1.15rem; }
    .muted-copy { color: #617168; }
  `,
})
export class HikerProfilePage {
  private readonly snackBar = inject(MatSnackBar);
  protected readonly skillLevels = ['BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT'];

  protected showPendingNotice(): void {
    this.snackBar.open('Profile updates are not connected yet. Nothing was saved.', 'Dismiss', { duration: 5000 });
  }
}
