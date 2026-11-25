import { TitleCasePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-sign-in-page',
  imports: [FormsModule, MatButtonModule, MatCardModule, MatFormFieldModule, MatInputModule, MatSnackBarModule, RouterLink],
  template: `
    <section class="auth-layout">
      <mat-card class="auth-card">
        <mat-card-header>
          <mat-card-title>Welcome back</mat-card-title>
          <mat-card-subtitle>Sign in to manage your hikes and profile.</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          <p class="preview-notice">Authentication is not connected yet. Submitting will not send or store your credentials.</p>
          <form (ngSubmit)="showPendingNotice()">
            <mat-form-field appearance="outline">
              <mat-label>Email address</mat-label>
              <input matInput type="email" name="email" autocomplete="email" required />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Password</mat-label>
              <input matInput type="password" name="password" autocomplete="current-password" required />
            </mat-form-field>
            <button mat-flat-button color="primary" type="submit">Sign in</button>
          </form>
          <p class="secondary-link">New to PathFinder? <a routerLink="/register">Register as a hiker</a></p>
        </mat-card-content>
      </mat-card>
    </section>
  `,
  styles: `
    .auth-layout { display: grid; min-height: 60vh; place-items: center; }
    .auth-card { width: min(100%, 32rem); padding: 1.25rem; }
    mat-card-title { color: #173a2c; font-size: 1.7rem; }
    mat-card-content { padding-top: 1.25rem; }
    form { display: grid; gap: 0.25rem; }
    .secondary-link { margin: 1.25rem 0 0; color: #617168; }
  `,
})
export class SignInPage {
  private readonly snackBar = inject(MatSnackBar);

  protected showPendingNotice(): void {
    this.snackBar.open('Sign-in is not connected yet. Nothing was submitted.', 'Dismiss', { duration: 5000 });
  }
}

@Component({
  selector: 'app-register-page',
  imports: [
    FormsModule,
    MatButtonModule,
    MatCardModule,
    MatCheckboxModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatSnackBarModule,
    RouterLink,
    TitleCasePipe,
  ],
  template: `
    <section class="auth-layout">
      <mat-card class="register-card">
        <mat-card-header>
          <mat-card-title>Create your hiker account</mat-card-title>
          <mat-card-subtitle>Enter your invitation code and hiker details to get started.</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          <p class="preview-notice">Registration is not connected yet. Your information will not be sent or saved.</p>
          <form (ngSubmit)="showPendingNotice()">
            <div class="form-grid">
              <mat-form-field appearance="outline">
                <mat-label>First name</mat-label>
                <input matInput name="firstName" autocomplete="given-name" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Last name</mat-label>
                <input matInput name="lastName" autocomplete="family-name" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Email address</mat-label>
                <input matInput type="email" name="email" autocomplete="email" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Password</mat-label>
                <input matInput type="password" name="password" autocomplete="new-password" required minlength="8" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Invitation code</mat-label>
                <input matInput name="invitationCode" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Phone number</mat-label>
                <input matInput type="tel" name="phoneNumber" autocomplete="tel" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Date of birth</mat-label>
                <input matInput type="date" name="dateOfBirth" [(ngModel)]="dateOfBirth" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Skill level</mat-label>
                <mat-select name="skillLevel" [(ngModel)]="skillLevel" required>
                  @for (level of skillLevels; track level) {
                    <mat-option [value]="level">{{ level | titlecase }}</mat-option>
                  }
                </mat-select>
              </mat-form-field>
            </div>

            <h2 class="section-title">Home address</h2>
            <div class="form-grid">
              <mat-form-field appearance="outline">
                <mat-label>Street</mat-label>
                <input matInput name="street" autocomplete="street-address" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>City</mat-label>
                <input matInput name="city" autocomplete="address-level2" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Province</mat-label>
                <input matInput name="province" autocomplete="address-level1" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Postal code</mat-label>
                <input matInput name="postalCode" autocomplete="postal-code" required />
              </mat-form-field>
            </div>

            <h2 class="section-title">Emergency contact</h2>
            <div class="form-grid">
              <mat-form-field appearance="outline">
                <mat-label>Contact name</mat-label>
                <input matInput name="emergencyContactName" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Contact phone</mat-label>
                <input matInput type="tel" name="emergencyContactPhone" required />
              </mat-form-field>
            </div>

            @if (isMinor) {
              <mat-form-field appearance="outline" class="full-width">
                <mat-label>Legal guardian name and signature</mat-label>
                <input matInput name="legalGuardianName" required />
              </mat-form-field>
              <mat-checkbox name="guardianConsent" [(ngModel)]="guardianConsent" required>
                I am the legal guardian and consent to this hiker's registration.
              </mat-checkbox>
            }

            <mat-checkbox name="waiverAccepted" [(ngModel)]="waiverAccepted" required>
              I have read and accept the liability waiver.
            </mat-checkbox>
            <div class="form-actions">
              <button mat-flat-button color="primary" type="submit">Create account</button>
              <a mat-button routerLink="/sign-in">Already registered? Sign in</a>
            </div>
          </form>
        </mat-card-content>
      </mat-card>
    </section>
  `,
  styles: `
    .auth-layout { display: grid; place-items: start center; }
    .register-card { width: min(100%, 54rem); padding: 1.25rem; }
    mat-card-title { color: #173a2c; font-size: 1.7rem; }
    mat-card-content { padding-top: 1.25rem; }
    .full-width { width: 100%; }
  `,
})
export class RegisterPage {
  private readonly snackBar = inject(MatSnackBar);
  protected readonly skillLevels = ['BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT'];
  protected skillLevel = '';
  protected dateOfBirth = '';
  protected guardianConsent = false;
  protected waiverAccepted = false;

  protected get isMinor(): boolean {
    if (!this.dateOfBirth) return false;
    const dateOfBirth = new Date(`${this.dateOfBirth}T00:00:00`);
    const cutoff = new Date();
    cutoff.setFullYear(cutoff.getFullYear() - 18);
    return dateOfBirth > cutoff;
  }

  protected showPendingNotice(): void {
    this.snackBar.open('Registration is not connected yet. Nothing was submitted.', 'Dismiss', { duration: 5000 });
  }
}

@Component({
  selector: 'app-sign-out-page',
  imports: [MatButtonModule, MatCardModule, RouterLink],
  template: `
    <section class="auth-layout">
      <mat-card class="auth-card">
        <mat-card-header>
          <mat-card-title>Sign out</mat-card-title>
        </mat-card-header>
        <mat-card-content>
          <p class="preview-notice">JWT session handling is not connected yet, so no session has been changed.</p>
          <a mat-flat-button color="primary" routerLink="/hikes">Return to browse hikes</a>
        </mat-card-content>
      </mat-card>
    </section>
  `,
  styles: `
    .auth-layout { display: grid; min-height: 50vh; place-items: center; }
    .auth-card { width: min(100%, 32rem); padding: 1.25rem; }
    mat-card-title { color: #173a2c; font-size: 1.7rem; }
    mat-card-content { padding-top: 1.25rem; }
  `,
})
export class SignOutPage {}
