import { TitleCasePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthApiService, RegisterHikerRequest, SkillLevel } from '../../api/auth-api.service';
import { AuthService } from '../../auth';

@Component({
  selector: 'app-sign-in-page',
  imports: [FormsModule, MatButtonModule, MatCardModule, MatFormFieldModule, MatInputModule, RouterLink],
  template: `
    <section class="auth-layout">
      <mat-card class="auth-card">
        <mat-card-header>
          <mat-card-title>Welcome back</mat-card-title>
          <mat-card-subtitle>Sign in to manage your hikes and profile.</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          @if (errorMessage) {
            <p class="form-error" role="alert">{{ errorMessage }}</p>
          }
          <form (ngSubmit)="submit()">
            <mat-form-field appearance="outline">
              <mat-label>Email address</mat-label>
              <input matInput type="email" name="email" autocomplete="email" [(ngModel)]="email" required />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Password</mat-label>
              <input matInput type="password" name="password" autocomplete="current-password" [(ngModel)]="password" required />
            </mat-form-field>
            <button mat-flat-button color="primary" type="submit" [disabled]="submitting">
              {{ submitting ? 'Signing in…' : 'Sign in' }}
            </button>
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
    .form-error { padding: 0.75rem 1rem; border-radius: 0.5rem; background: #fff0ef; color: #9d2922; }
  `,
})
export class SignInPage {
  private readonly api = inject(AuthApiService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  protected email = '';
  protected password = '';
  protected errorMessage = '';
  protected submitting = false;

  protected submit(): void {
    this.submitting = true;
    this.errorMessage = '';
    this.api.login({ email: this.email, password: this.password }).subscribe({
      next: (session) => {
        try {
          this.auth.setSession(session);
        } catch {
          this.errorMessage = 'Sign-in succeeded, but this browser could not save the session. Check browser storage settings and try again.';
          this.submitting = false;
          return;
        }
        const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
        const destination = returnUrl?.startsWith('/') && !returnUrl.startsWith('//') ? returnUrl : '/hikes';
        void this.router.navigateByUrl(destination);
      },
      error: (error: unknown) => {
        this.errorMessage = authErrorMessage(error);
        this.submitting = false;
      },
    });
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
          @if (errorMessage) {
            <p class="form-error" role="alert">{{ errorMessage }}</p>
          }
          <form (ngSubmit)="submit()">
            <div class="form-grid">
              <mat-form-field appearance="outline">
                <mat-label>First name</mat-label>
                <input matInput name="firstName" autocomplete="given-name" [(ngModel)]="firstName" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Last name</mat-label>
                <input matInput name="lastName" autocomplete="family-name" [(ngModel)]="lastName" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Email address</mat-label>
                <input matInput type="email" name="email" autocomplete="email" [(ngModel)]="email" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Password</mat-label>
                <input matInput type="password" name="password" autocomplete="new-password" [(ngModel)]="password" required minlength="8" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Invitation code</mat-label>
                <input matInput name="invitationCode" [(ngModel)]="invitationCode" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Phone number</mat-label>
                <input matInput type="tel" name="phoneNumber" autocomplete="tel" [(ngModel)]="phoneNumber" required />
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
                <input matInput name="street" autocomplete="street-address" [(ngModel)]="homeAddress.street" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>City</mat-label>
                <input matInput name="city" autocomplete="address-level2" [(ngModel)]="homeAddress.city" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Province</mat-label>
                <input matInput name="province" autocomplete="address-level1" [(ngModel)]="homeAddress.province" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Postal code</mat-label>
                <input matInput name="postalCode" autocomplete="postal-code" [(ngModel)]="homeAddress.postalCode" required />
              </mat-form-field>
            </div>

            <h2 class="section-title">Emergency contact</h2>
            <div class="form-grid">
              <mat-form-field appearance="outline">
                <mat-label>Contact name</mat-label>
                <input matInput name="emergencyContactName" [(ngModel)]="emergencyContactName" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Contact phone</mat-label>
                <input matInput type="tel" name="emergencyContactPhone" [(ngModel)]="emergencyContactPhone" required />
              </mat-form-field>
            </div>

            @if (isMinor) {
              <mat-form-field appearance="outline" class="full-width">
                <mat-label>Legal guardian name and signature</mat-label>
                <input matInput name="legalGuardianName" [(ngModel)]="legalGuardianName" required />
              </mat-form-field>
              <mat-checkbox name="guardianConsent" [(ngModel)]="guardianConsent" required>
                I am the legal guardian and consent to this hiker's registration.
              </mat-checkbox>
            }

            <mat-checkbox name="waiverAccepted" [(ngModel)]="waiverAccepted" required>
              I have read and accept the liability waiver.
            </mat-checkbox>
            <div class="form-actions">
              <button mat-flat-button color="primary" type="submit" [disabled]="submitting">
                {{ submitting ? 'Creating account…' : 'Create account' }}
              </button>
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
    .form-error { padding: 0.75rem 1rem; border-radius: 0.5rem; background: #fff0ef; color: #9d2922; }
  `,
})
export class RegisterPage {
  private readonly api = inject(AuthApiService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly skillLevels: SkillLevel[] = ['BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT'];
  protected email = '';
  protected password = '';
  protected firstName = '';
  protected lastName = '';
  protected invitationCode = '';
  protected phoneNumber = '';
  protected homeAddress = { street: '', city: '', province: '', postalCode: '' };
  protected emergencyContactName = '';
  protected emergencyContactPhone = '';
  protected legalGuardianName = '';
  protected skillLevel: SkillLevel | '' = '';
  protected dateOfBirth = '';
  protected guardianConsent = false;
  protected waiverAccepted = false;
  protected errorMessage = '';
  protected submitting = false;

  protected get isMinor(): boolean {
    if (!this.dateOfBirth) return false;
    const dateOfBirth = new Date(`${this.dateOfBirth}T00:00:00`);
    const cutoff = new Date();
    cutoff.setFullYear(cutoff.getFullYear() - 18);
    return dateOfBirth > cutoff;
  }

  protected submit(): void {
    if (!this.skillLevel) return;
    this.submitting = true;
    this.errorMessage = '';
    const request: RegisterHikerRequest = {
      email: this.email,
      invitationCode: this.invitationCode,
      password: this.password,
      firstName: this.firstName,
      lastName: this.lastName,
      phoneNumber: this.phoneNumber,
      homeAddress: this.homeAddress,
      dateOfBirth: this.dateOfBirth,
      emergencyContactName: this.emergencyContactName,
      emergencyContactPhone: this.emergencyContactPhone,
      skillLevel: this.skillLevel,
      legalGuardianName: this.isMinor ? this.legalGuardianName : null,
    };
    this.api.register(request).subscribe({
      next: (session) => {
        try {
          this.auth.setSession(session);
        } catch {
          this.errorMessage = 'Registration succeeded, but this browser could not save the session. Sign in to continue.';
          this.submitting = false;
          return;
        }
        void this.router.navigateByUrl('/profile');
      },
      error: (error: unknown) => {
        this.errorMessage = authErrorMessage(error);
        this.submitting = false;
      },
    });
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
          <p>You have been signed out.</p>
          <a mat-flat-button color="primary" routerLink="/sign-in">Sign in again</a>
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
export class SignOutPage {
  constructor() {
    inject(AuthService).clear();
  }
}

function authErrorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const body: unknown = error.error;
    if (typeof body === 'object' && body !== null && 'message' in body && typeof body.message === 'string') {
      const fieldErrors =
        'fieldErrors' in body && Array.isArray(body.fieldErrors)
          ? body.fieldErrors
              .filter(
                (item): item is { field: string; message: string } =>
                  typeof item === 'object' &&
                  item !== null &&
                  'field' in item &&
                  typeof item.field === 'string' &&
                  'message' in item &&
                  typeof item.message === 'string',
              )
              .map((item) => `${item.field}: ${item.message}`)
          : [];
      return fieldErrors.length ? `${body.message} ${fieldErrors.join('; ')}` : body.message;
    }
    return error.status === 0
      ? 'Could not reach the server. Check that the backend is running and try again.'
      : `The request failed (${error.status}). Please try again.`;
  }
  return 'An unexpected error occurred. Please try again.';
}
